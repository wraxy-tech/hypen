"""Rozet sunucusu. Çalıştır: python3 server.py  (port 8080)"""
import json, time
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

active = {}

class H(BaseHTTPRequestHandler):
    timeout = 10

    def do_POST(self):
        try:
            n = int(self.headers.get("Content-Length", 0))
            if not 0 < n <= 30000:
                raise ValueError
            d = json.loads(self.rfile.read(n))
            now = time.time()
            for k, t in list(active.items()):
                if now - t > 90:
                    active.pop(k, None)
            if len(active) < 100000:
                active[str(d["uuid"])[:36]] = now
            out = json.dumps([u for u in d["seen"][:500] if u in active]).encode()
        except Exception:
            self.send_error(400)
            return
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(out)))
        self.end_headers()
        self.wfile.write(out)

ThreadingHTTPServer(("0.0.0.0", 8080), H).serve_forever()
