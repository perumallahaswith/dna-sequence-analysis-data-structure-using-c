import json
from pathlib import Path
import subprocess
import tempfile
import threading
import unittest
from urllib.error import HTTPError
from urllib.request import Request, urlopen

import server


class AnalysisTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.temp = tempfile.TemporaryDirectory()
        server.BINARY = Path(cls.temp.name) / "test_engine"
        subprocess.run(["gcc", "-std=c11", "-O2", "-o", str(server.BINARY), str(server.ROOT / "dna_bridge.c")], check=True)
        cls.http = server.ThreadingHTTPServer(("127.0.0.1", 0), server.Handler)
        cls.thread = threading.Thread(target=cls.http.serve_forever, daemon=True)
        cls.thread.start()
        cls.url = f"http://127.0.0.1:{cls.http.server_port}/api/analyze"

    @classmethod
    def tearDownClass(cls):
        cls.http.shutdown()
        cls.http.server_close()
        cls.thread.join()
        cls.temp.cleanup()

    def analyze(self, payload):
        req = Request(self.url, data=json.dumps(payload).encode(), headers={"Content-Type": "application/json"})
        try:
            with urlopen(req) as response:
                return response.status, json.load(response)
        except HTTPError as exc:
            return exc.code, json.load(exc)

    def test_kmp_overlap_composition_complement_and_comparison(self):
        status, result = self.analyze({"sequence": "aTaTa", "pattern": "ata", "compare": "ATATT", "k": 2})
        self.assertEqual(status, 200)
        self.assertEqual(result["counts"], {"A": 3, "C": 0, "G": 0, "T": 2})
        self.assertEqual(result["gc"], 0)
        self.assertEqual(result["reverse_complement"], "TATAT")
        self.assertEqual(result["matches"], [0, 2])
        self.assertEqual(result["comparison_cost"], 1)
        self.assertEqual({item["pattern"]: item["count"] for item in result["kmers"]}, {"AT": 2, "TA": 2})

    def test_invalid_inputs_are_rejected(self):
        for payload in ({"sequence": "ATGX", "k": 2}, {"sequence": "A" * 256, "k": 2}, {"sequence": "AC", "k": 3}, {"sequence": "AC", "k": 1, "pattern": "N"}, {"sequence": "AC", "k": True}):
            with self.subTest(payload=payload):
                status, result = self.analyze(payload)
                self.assertEqual(status, 400)
                self.assertIn("error", result)

    def test_empty_optional_fields_and_gc(self):
        status, result = self.analyze({"sequence": "ACGT", "k": 1})
        self.assertEqual(status, 200)
        self.assertEqual(result["gc"], 50)
        self.assertEqual(result["matches"], [])
        self.assertIsNone(result["comparison_cost"])


if __name__ == "__main__":
    unittest.main()
