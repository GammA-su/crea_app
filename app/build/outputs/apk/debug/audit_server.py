from http.server import BaseHTTPRequestHandler, HTTPServer
import json
from datetime import datetime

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
            with open("audit_entries.jsonl", "a", encoding="utf-8") as f:
                f.write(json.dumps({
                    "received_at": datetime.utcnow().isoformat() + "Z",
                    "data": data
                }, ensure_ascii=False) + "\n")

            self.send_response(200)
            self.send_header("Content-Type", "application/json")
            self.end_headers()
            self.wfile.write(b'{"ok":true}')
        except Exception as e:
            self.send_response(400)
            self.end_headers()
            self.wfile.write(f"Bad request: {e}".encode())

HTTPServer(("0.0.0.0", 5555), Handler).serve_forever()
