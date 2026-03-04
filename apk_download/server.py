#!/usr/bin/env python3
import html
import mimetypes
import os
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

BASE_DIR = Path(__file__).resolve().parent.parent
APK_FILE = BASE_DIR / "app" / "build" / "outputs" / "apk" / "debug" / "app-debug.apk"


def file_size_mb(path: Path) -> str:
    try:
        size = path.stat().st_size
    except OSError:
        return "inconnue"
    return f"{size / (1024 * 1024):.2f} Mo"


class ApkHandler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def _send_bytes(self, status: int, body: bytes, content_type: str = "text/plain; charset=utf-8") -> None:
        self.send_response(status)
        self.send_header("Content-Type", content_type)
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Access-Control-Allow-Origin", "*")
        self.end_headers()
        self.wfile.write(body)

    def _send_apk(self) -> None:
        if not APK_FILE.exists():
            self._send_bytes(404, b"APK non trouve. Construisez d'abord l'application.")
            return

        data = APK_FILE.read_bytes()
        mime_type, _ = mimetypes.guess_type(str(APK_FILE))
        content_type = mime_type or "application/vnd.android.package-archive"

        self.send_response(200)
        self.send_header("Content-Type", content_type)
        self.send_header("Content-Length", str(len(data)))
        self.send_header("Content-Disposition", 'attachment; filename="crea-app-debug.apk"')
        self.send_header("Cache-Control", "no-store")
        self.send_header("Access-Control-Allow-Origin", "*")
        self.end_headers()
        self.wfile.write(data)

    def do_GET(self) -> None:  # noqa: N802
        if self.path in ("/download", "/crea-app-debug.apk"):
            self._send_apk()
            return

        if self.path == "/health":
            self._send_bytes(200, b"ok")
            return

        apk_exists = APK_FILE.exists()
        status = "disponible" if apk_exists else "non disponible"
        size_text = file_size_mb(APK_FILE) if apk_exists else "n/a"
        file_text = html.escape(str(APK_FILE))
        body = f"""<!doctype html>
<html lang="fr">
  <head>
    <meta charset="utf-8" />
    <meta name="viewport" content="width=device-width, initial-scale=1" />
    <title>Téléchargement APK Crea</title>
    <style>
      body {{ font-family: Arial, sans-serif; margin: 2rem; background: #f5f7fa; color: #1f2937; }}
      .card {{ max-width: 680px; background: #fff; border: 1px solid #d1d5db; border-radius: 12px; padding: 1rem 1.2rem; }}
      .btn {{ display: inline-block; margin-top: .8rem; padding: .7rem 1rem; background: #0f766e; color: #fff; text-decoration: none; border-radius: 8px; font-weight: 600; }}
      .meta {{ color: #4b5563; font-size: .95rem; }}
      code {{ background: #f3f4f6; padding: .1rem .3rem; border-radius: 4px; }}
    </style>
  </head>
  <body>
    <div class="card">
      <h1>APK Crea</h1>
      <p class="meta">Statut: <strong>{status}</strong></p>
      <p class="meta">Taille: <strong>{size_text}</strong></p>
      <p class="meta">Fichier source: <code>{file_text}</code></p>
      <a class="btn" href="/download">Télécharger l'APK</a>
    </div>
  </body>
</html>
""".encode("utf-8")
        self._send_bytes(200, body, "text/html; charset=utf-8")

    def do_HEAD(self) -> None:  # noqa: N802
        if self.path in ("/download", "/crea-app-debug.apk"):
            if not APK_FILE.exists():
                self.send_response(404)
                self.send_header("Content-Length", "0")
                self.end_headers()
                return
            mime_type, _ = mimetypes.guess_type(str(APK_FILE))
            content_type = mime_type or "application/vnd.android.package-archive"
            self.send_response(200)
            self.send_header("Content-Type", content_type)
            self.send_header("Content-Length", str(APK_FILE.stat().st_size))
            self.send_header("Content-Disposition", 'attachment; filename="crea-app-debug.apk"')
            self.send_header("Cache-Control", "no-store")
            self.send_header("Access-Control-Allow-Origin", "*")
            self.end_headers()
            return

        self.send_response(200)
        self.send_header("Content-Length", "0")
        self.end_headers()

    def log_message(self, format: str, *args) -> None:  # noqa: A003
        print(f"[{self.log_date_time_string()}] {self.address_string()} {format % args}")


def run() -> None:
    host = os.environ.get("HOST", "0.0.0.0")
    port = int(os.environ.get("PORT", "7860"))
    server = ThreadingHTTPServer((host, port), ApkHandler)
    print(f"APK server listening on http://{host}:{port}")
    print(f"APK file: {APK_FILE}")
    try:
        server.serve_forever()
    except KeyboardInterrupt:
        pass
    finally:
        server.server_close()


if __name__ == "__main__":
    run()
