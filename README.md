# HelixLab — DNA Sequence Analysis

An interactive DNA sequence workspace powered by a C data structures project. Explore sequence composition, search for patterns, compare sequences, and discover recurring k-mers through a local web interface.

**[Open the live DNA Studio](https://perumallahaswith.github.io/dna-sequence-analysis-data-structure-using-c/)** — no installation needed.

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
        │
        ▼
C compiled to WebAssembly → original data structures and algorithms
```

The published application runs the analysis in your browser. Entered sequences are not sent to an analysis server or stored by the app. Google Fonts are loaded remotely when available, with local font fallbacks.

## Run locally

To build the browser version locally, install the [Emscripten SDK](https://emscripten.org/docs/getting_started/downloads.html) and activate it in your terminal. Python 3 provides a simple local web server.

```bash
git clone https://github.com/perumallahaswith/dna-sequence-analysis-data-structure-using-c.git
cd dna-sequence-analysis-data-structure-using-c
emcc web/wasm_adapter.c --no-entry -O2 -sMODULARIZE=1 -sEXPORT_NAME=createDnaModule -sEXPORTED_FUNCTIONS=_analyze,_malloc,_free -sEXPORTED_RUNTIME_METHODS=ccall -sALLOW_MEMORY_GROWTH=1 -o web/dna_module.js
python -m http.server 8765 --directory web
```

Open **http://127.0.0.1:8765**. Stop the server with `Ctrl+C`. Opening the HTML directly as a file is not supported; the browser must load the WebAssembly file over HTTP.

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
| `web/wasm_adapter.c` | WebAssembly adapter reusing the original C implementation |
| `web/` | Responsive browser interface |
| `.github/workflows/pages.yml` | Builds and tests WebAssembly and deploys GitHub Pages |
| `dna_bridge.c`, `server.py` | Optional original local HTTP and C bridge implementation |
| `tests/` | WebAssembly and local API integration checks |

## Test

```bash
node tests/test_wasm.cjs
```

Build the WebAssembly module first using the command above. To test the optional Python/C server as well, install GCC and run `python -m unittest discover -s tests -v`.

## Author

Haswith Perumalla · Data Structures academic project
