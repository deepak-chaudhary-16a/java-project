// Ask before actions that cannot be undone.
document.querySelectorAll('form[data-confirm]').forEach(f =>
  f.addEventListener('submit', e => { if (!confirm(f.dataset.confirm)) e.preventDefault(); }));
document.querySelector('[data-print]')?.addEventListener('click', () => print());

const paper = document.getElementById('paper');
if (paper) {
  const questions = [...paper.querySelectorAll('.question')];
  const dots = [...paper.querySelectorAll('[data-go]')];
  const status = document.getElementById('status');
  const clock = document.getElementById('clock');
  const csrf = paper.elements.csrf.value;
  const id = paper.dataset.id;
  const end = performance.now() + Number(paper.dataset.left);
  let current = 0, sending = false, leaving = false, queue = Promise.resolve();
  // Reloading or closing the page is not counted as a tab switch.
  addEventListener('pagehide', () => { leaving = true; });

  const warn = text => { status.textContent = text; status.hidden = !text; };
  const post = (url, data) => fetch(url, { method: 'POST', body: new URLSearchParams({ csrf, id, ...data }), keepalive: true });
  const chosen = q => q.querySelector('input:checked');

  function paint() {
    questions.forEach((q, i) => {
      q.hidden = i !== current;
      dots[i].className = [q.dataset.marked === '1' ? 'review' : chosen(q) ? 'done' : '', i === current ? 'here' : ''].join(' ');
      q.querySelector('.mark').textContent = q.dataset.marked === '1' ? 'Remove review mark' : 'Mark for review';
    });
    document.getElementById('prev').disabled = current === 0;
    document.getElementById('next').disabled = current === questions.length - 1;
  }

  // Saves go one after another so an older choice never overwrites a newer one.
  function save(q) {
    const data = { questionId: q.dataset.qid, selected: chosen(q)?.value ?? '', marked: q.dataset.marked };
    queue = queue.then(() => post('/student/save', data))
      .then(r => warn(r.ok ? '' : 'This answer was not saved. Reload the page to check.'))
      .catch(() => warn('No connection. Answers are not being saved.'));
  }

  questions.forEach(q => {
    q.addEventListener('change', () => { save(q); paint(); });
    q.querySelector('.clear').addEventListener('click', () => {
      if (chosen(q)) chosen(q).checked = false;
      save(q); paint();
    });
    q.querySelector('.mark').addEventListener('click', () => {
      q.dataset.marked = q.dataset.marked === '1' ? '0' : '1';
      save(q); paint();
    });
  });
  dots.forEach((d, i) => d.addEventListener('click', () => { current = i; paint(); }));
  document.getElementById('prev').addEventListener('click', () => { current--; paint(); });
  document.getElementById('next').addEventListener('click', () => { current++; paint(); });

  paper.addEventListener('submit', e => {
    const left = questions.filter(q => !chosen(q)).length;
    if (!sending && !confirm((left ? left + ' question(s) not answered. ' : '') + 'Submit the exam?')) e.preventDefault();
    else sending = true;
  });

  function tick() {
    const s = Math.max(0, Math.ceil((end - performance.now()) / 1000));
    clock.textContent = String(Math.floor(s / 60)).padStart(2, '0') + ':' + String(s % 60).padStart(2, '0');
    clock.classList.toggle('low', s <= 60);
    if (s === 0 && !sending) { sending = true; paper.submit(); }
  }
  setInterval(tick, 500);

  document.addEventListener('visibilitychange', () => {
    if (document.hidden && !sending && !leaving) post('/student/tab', {});
    else if (!document.hidden && !sending) warn('You left the exam tab. Your teacher can see how many times this happens.');
  });
  paint();
  tick();
}
