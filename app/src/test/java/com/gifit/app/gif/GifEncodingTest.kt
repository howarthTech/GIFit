package com.gifit.app.gif

import java.io.ByteArrayOutputStream
import org.junit.Assert.*
import org.junit.Test

class GifEncodingTest {
    @Test
    fun logicalScreenDescriptorUsesLittleEndianDimensions() {
        val out = ByteArrayOutputStream()
        GifWriter.writeLogicalScreenDescriptor(out, 480, 360)
        assertArrayEquals(byteArrayOf(0xE0.toByte(), 1, 0x68, 1, 0xF7.toByte(), 0, 0), out.toByteArray())
    }

    @Test
    fun colorTablePadsMissingEntriesWithBlack() {
        val out = ByteArrayOutputStream()
        GifWriter.writeColorTable(out, byteArrayOf(12, 34, 56), size = 2)
        assertArrayEquals(byteArrayOf(12, 34, 56, 0, 0, 0), out.toByteArray())
    }

    @Test
    fun graphicControlExtensionStoresDelayAndDisposal() {
        val out = ByteArrayOutputStream()
        GifWriter.writeGraphicControlExtension(out, delayCs = 300, dispose = 2)
        assertArrayEquals(byteArrayOf(0x21, 0xF9.toByte(), 4, 8, 0x2C, 1, 0, 0), out.toByteArray())
    }

    @Test
    fun emptyLzwStreamContainsClearAndEndCodes() {
        val out = ByteArrayOutputStream()
        LzwEncoder(intArrayOf(), colorDepth = 1).encode(out)
        // Minimum code size 2; one data byte containing 3-bit clear=4 and end=5.
        assertArrayEquals(byteArrayOf(2, 1, 0x2C, 0), out.toByteArray())
    }

    @Test
    fun encodedPixelsRoundTripThroughIndependentGifDecoder() {
        // Enough varied pixels to exercise code-width growth and GIF sub-blocks.
        val width = 64
        val height = 64
        val pixels = IntArray(width * height) { i -> (i * 17 + i / 13) % 256 }
        val palette = ByteArray(256 * 3) { (it / 3).toByte() }
        val out = ByteArrayOutputStream()
        GifWriter.writeHeader(out)
        GifWriter.writeLogicalScreenDescriptor(out, width, height)
        GifWriter.writeColorTable(out, palette)
        GifWriter.writeImageDescriptor(out, width, height)
        LzwEncoder(pixels, colorDepth = 8).encode(out)
        GifWriter.writeTrailer(out)

        val gif = out.toByteArray()
        var offset = 6 + 7 + 256 * 3
        assertEquals(0x2C, gif[offset].toInt() and 0xFF)
        offset += 10
        val minCodeSize = gif[offset++].toInt() and 0xFF
        val compressed = ByteArrayOutputStream()
        while (true) {
            val blockSize = gif[offset++].toInt() and 0xFF
            if (blockSize == 0) break
            compressed.write(gif, offset, blockSize)
            offset += blockSize
        }

        assertArrayEquals(pixels, decodeGifLzw(compressed.toByteArray(), minCodeSize))
        assertEquals(0x3B, gif[offset].toInt() and 0xFF)
    }

    private fun decodeGifLzw(data: ByteArray, minCodeSize: Int): IntArray {
        val clearCode = 1 shl minCodeSize
        val endCode = clearCode + 1
        val dictionary = arrayOfNulls<IntArray>(4096)
        for (code in 0 until clearCode) dictionary[code] = intArrayOf(code)
        var nextCode = endCode + 1
        var codeWidth = minCodeSize + 1
        var bitOffset = 0
        var previous: IntArray? = null
        val decoded = ArrayList<Int>()

        while (true) {
            require(bitOffset + codeWidth <= data.size * 8) { "Missing LZW end code" }
            var code = 0
            // GIF codes are packed least-significant bit first.
            for (bit in 0 until codeWidth) {
                val position = bitOffset++
                code = code or (((data[position / 8].toInt() ushr (position % 8)) and 1) shl bit)
            }
            if (code == clearCode) {
                for (index in endCode + 1 until dictionary.size) dictionary[index] = null
                nextCode = endCode + 1
                codeWidth = minCodeSize + 1
                previous = null
                continue
            }
            if (code == endCode) return decoded.toIntArray()

            val entry = if (code < nextCode) {
                requireNotNull(dictionary[code]) { "Invalid LZW code: $code" }
            } else {
                // KwKwK: the encoder references the entry we are about to add.
                require(code == nextCode && previous != null) { "Invalid LZW code: $code" }
                previous + previous[0]
            }
            for (pixel in entry) decoded.add(pixel)
            if (previous != null && nextCode < dictionary.size) {
                dictionary[nextCode++] = previous + entry[0]
                if (nextCode == (1 shl codeWidth) && codeWidth < 12) codeWidth++
            }
            previous = entry
        }
    }
}
