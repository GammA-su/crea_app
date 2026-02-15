from http.server import BaseHTTPRequestHandler, HTTPServer
import json
from datetime import datetime
from pathlib import Path
from uuid import uuid4

BASE_DIR = Path(__file__).resolve().parent
ENTRIES_DIR = BASE_DIR / "audit_entries"


def save_entry_file(data):
    ENTRIES_DIR.mkdir(parents=True, exist_ok=True)
    timestamp = datetime.utcnow().strftime("%Y%m%dT%H%M%SZ")
    file_name = f"{timestamp}_{uuid4().hex[:8]}.json"
    output_file = ENTRIES_DIR / file_name
    payload = {
        "received_at": datetime.utcnow().isoformat() + "Z",
        "data": data
    }
    output_file.write_text(
        json.dumps(payload, ensure_ascii=False, indent=2),
        encoding="utf-8"
    )
    return output_file

class Handler(BaseHTTPRequestHandler):
    def do_POST(self):
        if self.path != "/audit":
            self.send_response(404)
            self.end_headers()
            self.wfile.write(b"Not Found")
            return

        length = int(self.headers.get("Content-Length", "0"))
        raw = self.rfile.read(length)

        try:
            data = json.loads(raw.decode("utf-8"))
            output_file = save_entry_file(data)

            self.send_response(200)
            self.send_header("Content-Type", "application/json")
            self.end_headers()
            self.wfile.write(json.dumps({
                "ok": True,
                "saved_file": str(output_file)
            }).encode("utf-8"))
        except Exception as e:
            self.send_response(400)
            self.end_headers()
            self.wfile.write(f"Bad request: {e}".encode())

HTTPServer(("0.0.0.0", 5555), Handler).serve_forever()
