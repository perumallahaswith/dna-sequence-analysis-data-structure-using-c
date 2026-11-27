const $ = (id) => document.getElementById(id);
const seq = $('sequence');
const helix = $('helix');
for (let i = 0; i < 13; i++) {
  const rung = document.createElement('div');
  rung.className = 'rung';
  rung.style.setProperty('--i', i);
  rung.innerHTML = '<i></i><b></b><i></i>';
  helix.appendChild(rung);
}
const clean = (value) => value.replace(/\s/g, '').toUpperCase();
const engineReady = typeof createDnaModule === 'function' ? createDnaModule().catch(() => null) : Promise.resolve(null);
seq.addEventListener('input', () => { $('count').textContent = clean(seq.value).length; });
$('example').addEventListener('click', () => {
  seq.value = 'ATGCGTACGATCGATCGTAGCTAGCTAGCTAGGCTAACGATCG';
  $('pattern').value = 'ATCG'; $('compare').value = 'ATGCGTACGATCGATCGTAGCTAGCTAGCTAGGCTAACGATCA'; $('k').value = '3';
  seq.dispatchEvent(new Event('input')); $('error').hidden = true;
});
$('analyze-form').addEventListener('submit', async (event) => {
  event.preventDefault();
  const button = event.currentTarget.querySelector('button[type=submit]');
  $('error').hidden = true; button.disabled = true; button.querySelector('span').textContent = 'Analyzing...';
  const input = { sequence: clean(seq.value), pattern: clean($('pattern').value), compare: clean($('compare').value), k: Number($('k').value) };
  try {
    if (!/^[ACGT]{1,255}$/.test(input.sequence)) throw new Error('Enter 1–255 DNA bases using only A, C, G and T.');
    if ([input.pattern, input.compare].some(value => value && !/^[ACGT]{1,255}$/.test(value))) throw new Error('Pattern and comparison must contain only A, C, G and T (up to 255 bases).');
    if (!Number.isInteger(input.k) || input.k < 1 || input.k > Math.min(15, input.sequence.length)) throw new Error('k-mer length must be between 1 and 15 and no longer than the sequence.');
    const engine = await engineReady;
    if (!engine) throw new Error('The analysis engine could not be loaded. Refresh the page and try again.');
    const data = JSON.parse(engine.ccall('analyze', 'string', ['string', 'string', 'number', 'string'], [input.sequence, input.pattern, input.k, input.compare]));
    if (data.error) throw new Error(data.error);
    $('length').innerHTML = `${data.length} <em>bases</em>`; $('gc').textContent = `${data.gc.toFixed(1)}%`;
    $('composition').replaceChildren(); $('legend').replaceChildren();
    for (const base of ['A','C','G','T']) {
      const bar = document.createElement('span'); bar.className = `bar bar-${base.toLowerCase()}`; bar.style.width = `${data.counts[base] / data.length * 100}%`; $('composition').append(bar);
      const item = document.createElement('span'); item.innerHTML = `<i class="dot dot-${base.toLowerCase()}"></i>${base} <b>${data.counts[base]}</b>`; $('legend').append(item);
    }
    $('reverse').textContent = data.reverse_complement;
    $('matches').textContent = input.pattern ? (data.matches.length ? `${data.matches.length} found · ${data.matches.join(', ')}` : 'No matches found') : 'Add a pattern to search';
    $('comparison').textContent = data.comparison_cost === null ? 'Add a second sequence' : `${data.comparison_cost} differing positions`;
    $('kmers').replaceChildren(); data.kmers.forEach((item) => { const el = document.createElement('span'); el.className = 'kmer'; el.textContent = `${item.pattern}  × ${item.count}`; $('kmers').append(el); });
    $('empty').hidden = true; $('results').hidden = false;
  } catch (error) { $('error').textContent = error.message || 'Analysis failed. Please try again.'; $('error').hidden = false; }
  finally { button.disabled = false; button.querySelector('span').textContent = 'Analyze sequence'; }
});
$('copy').addEventListener('click', async () => { try { await navigator.clipboard.writeText($('reverse').textContent); $('copy').textContent = 'COPIED ✓'; setTimeout(() => { $('copy').textContent = 'COPY ↗'; }, 1800); } catch { $('copy').textContent = 'COPY UNAVAILABLE'; } });
