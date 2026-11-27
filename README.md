# HelixLab — DNA Sequence Analysis

An interactive DNA sequence workspace powered by a C data structures project. Explore sequence composition, search for patterns, compare sequences, and discover recurring k-mers through a local web interface.

> An educational data structures project. It is not a clinical, diagnostic, or validated bioinformatics tool.

## Explore a sequence

- **Base composition:** count A, C, G and T and see the GC percentage.
- **Reverse complement:** generate and copy the reverse-complement sequence.
- **Pattern search:** find matching positions with the Knuth–Morris–Pratt (KMP) algorithm, including overlapping matches. Positions are zero-based.
- **Frequent k-mers:** use a hash table and max heap to display up to five of the most frequent subsequences.
- **Sequence comparison:** count positional differences using the original C similarity cost (unequal lengths count as differences). This is not a biological alignment.

The original C console application also includes trie-based prefix search and a Kruskal minimum spanning tree for a set of sequences. Those options remain in the console; they are not in the web interface.

## Architecture

```text
Browser interface (HTML / CSS / JavaScript)
        │  POST /api/analyze
        ▼
Python local HTTP server (validation and process management)
        │
        ▼
C bridge → original C data structures and algorithms
```

Each web request starts a local C process; entered sequences are not stored by the app. The web interface is served on loopback for local use. Google Fonts are loaded remotely when available, with local font fallbacks. Do not expose the development server to the internet.

## Run locally

Requirements: Python 3 and a GCC compiler available on your `PATH`. No Python packages or npm installation are required.

```bash
git clone https://github.com/perumallahaswith/dna-sequence-analysis-data-structure-using-c.git
cd dna-sequence-analysis-data-structure-using-c
python server.py
```

Open **http://127.0.0.1:8765**. On startup, the server compiles the C bridge when needed. Stop it with `Ctrl+C`. If port 8765 is in use, set `DNA_STUDIO_PORT` before launching.

The sequence and optional pattern/comparison accept A, C, G and T, case-insensitively, up to 255 bases each. Whitespace is removed. Choose a k-mer length from 1 to 15 that does not exceed the sequence length. Click **Load example** to try the interface.

### Original console application

```bash
gcc -std=c11 -o dna_console DS_PROJECT_3SEM.c
./dna_console
```

On Windows, run `dna_console.exe` instead. The original console accepts up to 20 sequences and provides additional data structures. It is intended for trusted, short inputs; prefer the web interface for validated input.

## Project structure

| Path | Purpose |
| --- | --- |
| `DS_PROJECT_3SEM.c` | Original console application and C algorithms |
| `dna_bridge.c` | JSON adapter reusing the C implementation |
| `server.py` | Local HTTP server and input validation |
| `web/` | Responsive DNA analysis interface |
| `tests/` | Integration checks for the web API and C bridge |

## Test

```bash
python -m unittest discover -s tests -v
```

## Author

Haswith Perumalla · Data Structures academic project
