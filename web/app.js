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
    const response = await fetch('/api/analyze', { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(input) });
    const data = await response.json();
    if (!response.ok) throw new Error(data.error || 'Analysis could not be completed.');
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
  } catch (error) { $('error').textContent = error.message || 'Cannot connect to the local engine. Start server.py and try again.'; $('error').hidden = false; }
  finally { button.disabled = false; button.querySelector('span').textContent = 'Analyze sequence'; }
});
$('copy').addEventListener('click', async () => { try { await navigator.clipboard.writeText($('reverse').textContent); $('copy').textContent = 'COPIED ✓'; setTimeout(() => { $('copy').textContent = 'COPY ↗'; }, 1800); } catch { $('copy').textContent = 'COPY UNAVAILABLE'; } });
