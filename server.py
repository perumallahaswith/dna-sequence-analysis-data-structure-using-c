"""Local-only HTTP interface for the original C DNA algorithms."""
import json
import os
from pathlib import Path
import re
import subprocess
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer

ROOT = Path(__file__).resolve().parent
BINARY = ROOT / ("dna_bridge.exe" if os.name == "nt" else "dna_bridge")
DNA = re.compile(r"^[ACGT]{1,255}$")


class Handler(SimpleHTTPRequestHandler):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, directory=str(ROOT / "web"), **kwargs)

    def send_json(self, status, data):
        body = json.dumps(data).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.send_header("Cache-Control", "no-store")
        self.end_headers()
        self.wfile.write(body)

    def do_POST(self):
        if self.path != "/api/analyze":
            return self.send_json(404, {"error": "Not found."})
        try:
            length = int(self.headers.get("Content-Length", "0"))
            if not 0 < length <= 4096:
                raise ValueError("Request is too large or empty.")
            data = json.loads(self.rfile.read(length))
            if not isinstance(data, dict):
                raise ValueError("Expected an analysis object.")
            values = [data.get(key, "") for key in ("sequence", "pattern", "compare")]
            if not all(isinstance(v, str) for v in values):
                raise ValueError("Sequences must be text.")
            sequence, pattern, compare = [re.sub(r"\s+", "", v).upper() for v in values]
            if not DNA.fullmatch(sequence):
                raise ValueError("Enter 1–255 DNA bases using only A, C, G and T.")
            if any(v and not DNA.fullmatch(v) for v in (pattern, compare)):
                raise ValueError("Pattern and comparison must contain only A, C, G and T (up to 255 bases).")
            k = data.get("k", 3)
            if isinstance(k, bool) or not isinstance(k, int) or not 1 <= k <= min(15, len(sequence)):
                raise ValueError("k-mer length must be between 1 and 15 and no longer than the sequence.")
            result = subprocess.run([str(BINARY)], input=f"{sequence}\n{pattern}\n{k}\n{compare}\n", text=True, capture_output=True, timeout=5, check=True)
            self.send_json(200, json.loads(result.stdout))
        except (ValueError, UnicodeDecodeError, json.JSONDecodeError) as exc:
            self.send_json(400, {"error": str(exc)})
        except (OSError, subprocess.SubprocessError):
            self.send_json(500, {"error": "The C analysis engine could not complete the request."})


if __name__ == "__main__":
    if not BINARY.exists() or BINARY.stat().st_mtime < max((ROOT / "dna_bridge.c").stat().st_mtime, (ROOT / "DS_PROJECT_3SEM.c").stat().st_mtime):
        try:
            subprocess.run(["gcc", "-std=c11", "-O2", "-o", str(BINARY), str(ROOT / "dna_bridge.c")], check=True)
        except (OSError, subprocess.CalledProcessError):
            raise SystemExit("Could not compile the C engine. Install GCC and make sure it is on PATH.")
    port = int(os.environ.get("DNA_STUDIO_PORT", "8765"))
    print(f"DNA Studio is running at http://127.0.0.1:{port}", flush=True)
    ThreadingHTTPServer(("127.0.0.1", port), Handler).serve_forever()
