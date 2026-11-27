const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const createDnaModule = require('../web/dna_module.js');

(async () => {
  const wasmBinary = fs.readFileSync(path.join(__dirname, '../web/dna_module.wasm'));
  const module = await createDnaModule({ wasmBinary });
  const analyze = (sequence, pattern, k, compare) => JSON.parse(module.ccall('analyze', 'string', ['string','string','number','string'], [sequence, pattern, k, compare]));
  const result = analyze('ATATA', 'ATA', 2, 'ATATT');
  assert.deepEqual(result.counts, { A: 3, C: 0, G: 0, T: 2 });
  assert.deepEqual(result.matches, [0, 2]);
  assert.equal(result.reverse_complement, 'TATAT');
  assert.equal(result.comparison_cost, 1);
  assert.deepEqual(Object.fromEntries(result.kmers.map(x => [x.pattern, x.count])), { AT: 2, TA: 2 });
  assert.equal(analyze('ACGT', '', 1, '').gc, 50);
  assert.equal(analyze('A'.repeat(255), 'A', 1, '').matches.length, 255);
  assert.ok(analyze('ACGT', '', 5, '').error);
  assert.equal(analyze('ACGT', '', 1, '').comparison_cost, null);
  console.log('WebAssembly analysis tests passed');
})().catch(error => { console.error(error); process.exitCode = 1; });
