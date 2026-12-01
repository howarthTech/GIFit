# Local JVM tests

Run the existing Gradle/JUnit 4 setup from the repository root:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Requires JDK 17 or newer, Android SDK 36, and the Gradle/dependency downloads
(or a populated Gradle cache). No emulator is needed. Reports are written to
`C:/GITit_build/app/reports/tests/testDebugUnitTest/index.html`, per the existing
build configuration.

`GifEncodingTest` covers little-endian dimensions, palette padding, frame delay
and disposal, empty LZW output, and a varied 4096-pixel GIF decoded by an independent in-test LZW decoder.
Production code is unchanged; JUnit 4.13.2 was already configured.
