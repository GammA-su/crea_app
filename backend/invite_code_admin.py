#!/usr/bin/env python3
import argparse
import json
import os
import sys
import urllib.error
import urllib.request


def short_preview(text: str, limit: int = 280) -> str:
    one_line = " ".join(text.split())
    if len(one_line) <= limit:
        return one_line
    return one_line[: limit - 3] + "..."


def parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(
        description="Generate invite codes from a running crea_app backend."
    )
    parser.add_argument(
        "--backend-url",
        default="http://localhost:7778",
        help="Backend base URL, ex: https://my-domain.com",
    )
    parser.add_argument("--count", type=int, default=1, help="Number of codes to generate.")
    parser.add_argument(
        "--max-uses", type=int, default=1, help="Number of uses allowed per generated code."
    )
    parser.add_argument(
        "--expires-in-days",
        type=int,
        default=None,
        help="Optional expiration in days (omit for no expiration).",
    )
    parser.add_argument("--note", default="", help="Optional note stored with each code.")
    parser.add_argument(
        "--admin-secret",
        default=os.environ.get("INVITE_ADMIN_SECRET", ""),
        help="Optional admin secret. Defaults to INVITE_ADMIN_SECRET env var.",
    )
    parser.add_argument(
        "--json",
        action="store_true",
        help="Print full JSON response instead of code-per-line output.",
    )
    parser.add_argument(
        "--timeout",
        type=float,
        default=20.0,
        help="Request timeout in seconds.",
    )
    return parser.parse_args()


def build_url(base_url: str) -> str:
    clean_base = base_url.strip().rstrip("/")
    if not clean_base:
        raise ValueError("backend URL is required.")
    return f"{clean_base}/api/invite-codes/generate"


def main() -> int:
    args = parse_args()
    try:
        url = build_url(args.backend_url)
    except ValueError as exc:
        print(f"error: {exc}", file=sys.stderr)
        return 2

    payload = {
        "count": args.count,
        "max_uses": args.max_uses,
        "note": args.note,
    }
    if args.expires_in_days is not None:
        payload["expires_in_days"] = args.expires_in_days

    headers = {"Content-Type": "application/json"}
    if args.admin_secret:
        headers["X-Admin-Secret"] = args.admin_secret

    request = urllib.request.Request(
        url,
        method="POST",
        headers=headers,
        data=json.dumps(payload).encode("utf-8"),
    )

    try:
        with urllib.request.urlopen(request, timeout=args.timeout) as response:
            raw_body = response.read().decode("utf-8")
            content_type = response.headers.get("Content-Type", "")
            try:
                body = json.loads(raw_body)
            except json.JSONDecodeError:
                print(
                    "error: backend response is not valid JSON "
                    f"(HTTP {response.status}, Content-Type: {content_type or 'unknown'}).",
                    file=sys.stderr,
                )
                print(
                    "hint: use --backend-url pointing to the crea_app backend host "
                    "(or proxy /api/* to it), not a static frontend host.",
                    file=sys.stderr,
                )
                preview = short_preview(raw_body)
                if preview:
                    print(f"response preview: {preview}", file=sys.stderr)
                return 1
    except urllib.error.HTTPError as exc:
        raw_error = exc.read().decode("utf-8", errors="replace")
        content_type = exc.headers.get("Content-Type", "") if exc.headers else ""
        try:
            payload_error = json.loads(raw_error)
            message = payload_error.get("error") or raw_error
        except json.JSONDecodeError:
            message = short_preview(raw_error) or "non-JSON error response"
        print(
            f"error: HTTP {exc.code} - {message}"
            + (f" (Content-Type: {content_type})" if content_type else ""),
            file=sys.stderr,
        )
        return 1
    except urllib.error.URLError as exc:
        print(f"error: unable to reach backend - {exc.reason}", file=sys.stderr)
        return 1
    except json.JSONDecodeError:
        print("error: backend response is not valid JSON.", file=sys.stderr)
        return 1

    if args.json:
        print(json.dumps(body, ensure_ascii=False, indent=2))
        return 0

    codes = body.get("codes")
    if not isinstance(codes, list):
        print("error: backend response does not include a codes list.", file=sys.stderr)
        return 1

    for code in codes:
        print(str(code))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
