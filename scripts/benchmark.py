"""Mesure de latence et de débit des trois endpoints sur un service démarré."""
import argparse
import concurrent.futures
import csv
import statistics
import time
import urllib.error
import urllib.request
from pathlib import Path


def request(url):
    start = time.perf_counter()
    try:
        with urllib.request.urlopen(url, timeout=10) as response:
            response.read()
            ok = response.status == 200
    except (urllib.error.URLError, TimeoutError):
        ok = False
    return (time.perf_counter() - start) * 1000, ok


def run(base, method, concurrency, total):
    url = f"{base}/api/clients/1/car/{method}"
    with concurrent.futures.ThreadPoolExecutor(max_workers=concurrency) as pool:
        for _ in range(min(20, total)):
            request(url)
        start = time.perf_counter()
        results = list(pool.map(request, [url] * total))
        elapsed = time.perf_counter() - start
    latencies = sorted(ms for ms, _ in results)
    return {
        "method": method, "concurrency": concurrency, "requests": total,
        "errors": sum(not ok for _, ok in results),
        "p50_ms": round(statistics.median(latencies), 3),
        "p95_ms": round(latencies[max(0, int(len(latencies) * .95) - 1)], 3),
        "throughput_rps": round(total / elapsed, 2),
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--base", default="http://localhost:8088")
    parser.add_argument("--requests", type=int, default=200)
    parser.add_argument("--concurrency", type=int, nargs="+", default=[10, 100, 500, 1000])
    parser.add_argument("--output", default="results/benchmark.csv")
    args = parser.parse_args()
    if args.requests < 1 or any(n < 1 for n in args.concurrency):
        parser.error("requests et concurrency doivent être positifs")
    rows = [run(args.base, method, n, args.requests)
            for n in args.concurrency for method in ("rest", "feign", "webclient")]
    output = Path(args.output)
    output.parent.mkdir(parents=True, exist_ok=True)
    with output.open("w", newline="", encoding="utf-8") as file:
        writer = csv.DictWriter(file, fieldnames=rows[0].keys())
        writer.writeheader()
        writer.writerows(rows)
    for row in rows:
        print(row)
    print(f"Résultats : {output}")


if __name__ == "__main__":
    main()
