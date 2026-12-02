"""Report aggregate GIFit stats to the HTS product-stats JSON file.

Read-only against the Play Console stats exports (GCS bucket); only the local
report is rewritten. Run: py -3.11 scripts/product-stats.py [--dry-run].
That interpreter has the Google client libraries. Runs weekly via Windows Task
Scheduler task HTS GIFit product-stats.
"""

import argparse
import csv
from datetime import datetime, timedelta
import io
import json
import os
import sys

DASHBOARD = os.environ.get('HTS_DASHBOARD', r'C:\Users\Darrell\My Drive\Howarth Tech Solutions\_Company\dashboard')
OUT = os.path.join(os.path.dirname(DASHBOARD), 'status', 'product-stats', 'GIFit.json')
PACKAGE = 'com.gifit.app'
sys.path.insert(0, DASHBOARD)
import analytics_collector as ac

SOURCE = (
    'Play Console stats exports (GCS bucket, installs + ratings overview CSVs) for '
    'com.gifit.app. Free app with no accounts, ads or purchases, so no '
    'users/paying/mrr. Written by scripts/product-stats.py in the GIFit repo.'
)


def warn(source, error):
    print(f'Warning: {source}: {error}', file=sys.stderr)


def collect():
    metrics = {}
    try:
        creds = ac._credentials()
    except Exception as exc:
        warn('credentials unavailable; Play omitted', exc)
        return metrics

    bucket = None
    today = datetime.now().date()
    try:
        bucket = (ac._load_registry().get('GIFit', {}).get('play_bucket')
                  or ac._global_play_bucket())
        start = (today - timedelta(days=30)).isoformat()
        end = today.isoformat()
        play = ac.fetch_play(creds, bucket, PACKAGE, start, end)
        if play.get('active_installs') is not None:
            metrics['Android active installs'] = int(play['active_installs'])
        if 'installs' in play:
            metrics['Installs (last 30d)'] = int(play['installs'])
    except Exception as exc:
        warn('Play installs omitted', exc)

    try:
        from googleapiclient.discovery import build
        svc = build('storage', 'v1', credentials=creds, cache_discovery=False)
        previous_month = today.replace(day=1) - timedelta(days=1)
        for month in [today.strftime('%Y%m'), previous_month.strftime('%Y%m')]:
            obj = 'stats/ratings/ratings_com.gifit.app_' + month + '_overview.csv'
            try:
                data = svc.objects().get_media(bucket=bucket, object=obj).execute()
            except Exception as exc:
                if '404' in str(exc):
                    continue
                raise
            decoded = data.decode('utf-16', errors='replace')
            if 'Total Average Rating' not in decoded:
                decoded = data.decode('utf-8-sig')
            latest = None
            for row in csv.DictReader(io.StringIO(decoded)):
                try:
                    value = float(row['Total Average Rating'])
                except (KeyError, TypeError, ValueError):
                    continue
                if value > 0 and (latest is None or row['Date'] > latest[0]):
                    latest = (row['Date'], value)
            if latest is not None:
                metrics['Play rating (avg)'] = round(latest[1], 2)
                break
    except Exception as exc:
        warn('Play rating omitted', exc)
    return metrics


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--dry-run', action='store_true')
    args = parser.parse_args()
    report = {'updated': datetime.now().strftime('%Y-%m-%dT%H:%M'),
              'metrics': collect(), 'source': SOURCE}
    rendered = json.dumps(report, indent=2)
    if not args.dry_run:
        os.makedirs(os.path.dirname(OUT), exist_ok=True)
        with open(OUT + '.tmp', 'w', encoding='utf-8') as handle:
            handle.write(rendered)
        os.replace(OUT + '.tmp', OUT)
    print(rendered)


if __name__ == '__main__':
    main()
