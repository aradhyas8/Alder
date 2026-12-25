const $ = (q) => document.querySelector(q);
const still = matchMedia('(prefers-reduced-motion: reduce)').matches;
const EASE = 'cubic-bezier(.22, 1, .36, 1)';
const wait = (ms) => new Promise((ok) => setTimeout(ok, ms));
const clamp = (n, a = 0, b = 1) => Math.min(b, Math.max(a, n));

/* Film light: one layer, one colour at a time. An empty id turns it off. */
const light = $('#light');
function shine(id) {
  if (id && !light.querySelector(`[data-id="${id}"]`)) {
    const i = new Image();
    i.src = `assets/${id}-glow.webp`; i.alt = ''; i.dataset.id = id;
    light.append(i);
    i.offsetWidth;
  }
  for (const i of light.children) i.classList.toggle('on', i.dataset.id === id);
}
/* New text settles in instead of jumping */
function say(el, text) {
  if (el.textContent === text) return;
  el.textContent = text;
  if (!still) el.animate([{ opacity: 0, filter: 'blur(3px)', transform: 'translateY(3px)' }, {}], { duration: 260, easing: EASE });
}

/* A stack of real captures. show() puts one on top; the poster row slides if dir is given. */
function stack(box, ids, path, now, mode) {
  const rows = mode === 'rows', sweep = mode === 'sweep';
  let shown = box.querySelector('.frame');       // on screen; `now` can be ahead of it while a picture loads
  const frames = new Map([[now, { el: shown, ready: Promise.resolve() }]]);
  function frame(i) {
    if (!frames.has(i)) {
      const el = document.createElement('div'), src = `assets/${path}${ids[i]}.webp`;
      el.className = 'frame';
      el.innerHTML = `<img src="${src}" alt="">` + (rows ? `<img class="row" src="${src}" alt=""><img class="txt" src="${src}" alt="">` : '');
      frames.set(i, { el, ready: el.firstChild.decode().catch(() => {}) });
    }
    return frames.get(i);
  }
  return {
    now: () => now,
    load: (i) => i in ids && frame(i),
    async show(to, dir = 0) {
      if (!(to in ids) || to === now) return false;
      const next = frame(to);
      now = to;
      await next.ready;
      if (now !== to) return false;             // a later choice won
      const prev = shown;
      if (next.el === prev) return true;        // back to the picture that never left
      shown = next.el;
      prev.after(next.el);
      box.querySelectorAll('.frame').forEach((f) => { if (f !== next.el && f !== prev) f.remove(); });
      if (still) return true;
      const go = (el, a, b, duration, easing = EASE) => el.animate([a, b], { duration, easing });
      if (sweep) {
        next.el.classList.add('sweep');
        const a = go(next.el, { maskPosition: '100% 0', webkitMaskPosition: '100% 0' }, { maskPosition: '0 0', webkitMaskPosition: '0 0' }, 800, 'cubic-bezier(.45, 0, .2, 1)');
        a.onfinish = a.oncancel = () => next.el.classList.remove('sweep');
        return true;
      }
      // the title changes at once, the picture takes its time
      for (const i of rows ? next.el.children : [next.el]) go(i, { opacity: 0 }, { opacity: 1 }, i.className === 'txt' ? 180 : 560);
      if (rows && dir) {
        const x = (n) => ({ transform: `translateX(${n * 10.833}%)` });
        go(next.el.querySelector('.row'), x(dir), x(0), 620);
        go(prev.querySelector('.row'), x(0), x(-dir), 620);
      }
      return true;
    },
  };
}
const posters = (box, n) => Array.from({ length: n }, (_, k) => {
  const b = document.createElement('button');
  b.className = 'poster'; b.style.setProperty('--k', k);
  (box.querySelector('.pan') || box).append(b);
  return b;
});

/* Hero: a real Continue Watching row, in row order */
const films = ['Harry Potter:potter', 'Dune:dune', 'Iron Man:ironman', 'The Punisher:punisher', 'Arrow:arrow',
  'Georgie & Mandy:georgie', 'Avalancha:avalancha', 'Superstore:superstore', 'Deadpool & Wolverine:deadpool', '1899:1899']
  .map((s) => s.split(':'));
const tv = $('#tv'), pause = $('#pause'), last = films.length - 1;
const home = stack(tv, films.map((f) => f[1]), 'home/', 8, 'rows');
let way = -1, timer;
const row = posters(tv, 9);                     // the first poster is the current film
function label() {
  const n = home.now();
  row.forEach((b, k) => { b.hidden = !k || n + k > last; b.tabIndex = -1; if (films[n + k]) b.setAttribute('aria-label', films[n + k][0]); });
  say($('#film'), films[n][0]);
  $('#prev').disabled = n === 0; $('#next').disabled = n === last;
}
async function go(to) {
  const dir = Math.sign(to - home.now());
  if (await home.show(to, dir)) { label(); look(); home.load(to + dir); }
}
function auto() {                               // to one end of the row, then back
  if (document.hidden || scrollY > innerHeight) return;
  if (!films[home.now() + way]) way = -way;
  go(home.now() + way);
}
function stop() { clearInterval(timer); timer = 0; pause.setAttribute('aria-label', 'Play the slideshow'); pause.dataset.off = ''; }
function start() { timer = setInterval(auto, 4600); pause.setAttribute('aria-label', 'Pause the slideshow'); delete pause.dataset.off; }
const press = (to) => { stop(); go(to); };
$('#prev').onclick = () => press(home.now() - 1);
$('#next').onclick = () => press(home.now() + 1);
pause.onclick = () => (timer ? stop() : start());
row.forEach((b, k) => { b.onclick = () => press(home.now() + k); });
$('#stage').addEventListener('keydown', (e) => {
  const step = { ArrowRight: 1, ArrowLeft: -1 }[e.key];
  if (step) press(home.now() + step);
});
let from = null;                                // swipe on a phone
tv.addEventListener('touchstart', (e) => { from = e.touches[0].clientX; }, { passive: true });
tv.addEventListener('touchend', (e) => {
  const dx = e.changedTouches[0].clientX - from;
  if (Math.abs(dx) > 40) press(home.now() - Math.sign(dx));
});

/* Discover: point at a poster and the capture with that poster in focus takes over */
const wall = $('#wall'), titles = ['Avengers: Doomsday', 'Dune: Part Three', 'Spider-Man: Brand New Day', 'Ray Gunn', 'Proxies', 'Cliff Booth'];
const shelf = stack(wall, [0, 1, 2, 3, 4, 5], 'wall/', 3);
posters(wall, 6).forEach((b, i) => {
  const pick = async () => { if (await shelf.show(i)) look(); };
  b.setAttribute('aria-label', titles[i]);
  b.addEventListener('pointerenter', pick); b.addEventListener('focus', pick); b.addEventListener('click', pick);
});

/* Features: the open name shows on the TV beside the list. One name is always open. */
const names = [...document.querySelectorAll('.names details')], show = $('#show');
const tour = stack(show, names.map((d) => d.dataset.id), 'feat/', 0, 'sweep');
names.forEach((d, i) => {
  d.firstChild.addEventListener('click', (e) => { if (d.open) e.preventDefault(); });
  d.firstChild.addEventListener('pointerenter', () => tour.load(i));
  d.addEventListener('toggle', async () => { if (d.open && await tour.show(i)) look(); });
});

/* Alder picks a source: check every file, keep one, open it into the film */
const pick = $('#pick'), bench = $('#bench'), rows = [...bench.querySelectorAll('li')], mark = $('.mark'), scan = $('.scan');
const player = $('#player'), poster = player.querySelector('img'), film = player.querySelector('video'), state = $('#state'), breaker = $('#break');
const order = [3, 5, 6, 2], bad = rows.filter((r) => r.matches('.no')).length;
const kind = (i) => `${rows[i].children[0].textContent} ${rows[i].children[1].textContent.split(' ')[0]}`;
const clock = () => `0:${String(Math.floor(film.currentTime)).padStart(2, '0')}`;
let source = 0, opened = false, busy = false;

function choose(i) {
  rows.forEach((r, k) => r.classList.toggle('now', k === i));
  if (i >= 0) mark.style.transform = `translateY(${rows[i].offsetTop}px)`;
  mark.style.opacity = i < 0 ? 0 : 1;
}
async function play() {
  if (busy || player.classList.contains('playing')) return;
  busy = true;
  $('#go').classList.add('press');
  await Promise.all([wait(still ? 0 : 420), film.play().catch(() => {})]);
  $('#go').classList.remove('press');
  busy = false;
  if (!opened) return film.pause();
  player.classList.add('playing');
  breaker.disabled = false;
  say(state, `Playing ${kind(order[source])}`);
}
function close() {
  film.pause(); film.currentTime = 0;
  player.classList.remove('playing', 'cut');
  rows.forEach((r) => r.classList.remove('dead'));
  source = 0; breaker.disabled = true;
}
breaker.onclick = async () => {
  breaker.disabled = true; busy = true;
  film.pause(); player.classList.add('cut'); look();
  const at = clock();
  say(state, `Stopped at ${at}`);
  await wait(1100);
  if (!opened) { busy = false; return; }
  source = (source + 1) % order.length;
  rows.forEach((r) => r.classList.remove('dead'));
  if (source) order.slice(0, source).forEach((i) => rows[i].classList.add('dead'));
  choose(order[source]);
  await wait(900);
  busy = false;
  if (!opened) return;
  player.classList.remove('cut'); film.play().catch(() => {}); look();
  say(state, `${kind(order[source])} from ${at}`);
  breaker.disabled = false;
};
$('#go').onclick = play;
(function tick() {                              // progress bar
  if (player.classList.contains('playing')) {
    player.style.setProperty('--t', film.currentTime / (film.duration || 1));
    $('#time').textContent = clock();
  }
  requestAnimationFrame(tick);
})();

/* p runs from 0 to 1 through the pinned scene */
function scene(p) {
  const h = bench.clientHeight, s = clamp((p - .05) / .4), chosen = p > .5, y = s * (h + 40) - 20;
  let out = 0;
  for (const r of rows) {
    const past = r.offsetTop + r.offsetHeight / 2 < y;
    if (r.matches('.no')) { r.classList.toggle('out', past); out += past; }
  }
  scan.style.opacity = clamp(Math.min(s, 1 - s) * 12);
  scan.style.transform = `translateY(${y}px)`;
  bench.style.setProperty('--rest', clamp((p - .48) / .08));
  if (!opened) choose(chosen ? order[0] : -1);

  /* the chosen row opens into the screen */
  const k = clamp((p - .6) / .2), e = k < .5 ? 4 * k ** 3 : 1 - (-2 * k + 2) ** 3 / 2;
  const top = player.offsetTop - (getComputedStyle(player).translate === 'none' ? 0 : player.offsetHeight / 2), H = player.offsetHeight;
  const r = rows[order[0]], a = clamp(r.offsetTop - top, 0, H), b = clamp(H - (r.offsetTop + r.offsetHeight - top), 0, H);
  player.style.visibility = k > 0 ? 'visible' : 'hidden';
  player.style.clipPath = k < 1 ? `inset(${a * (1 - e)}px 0 ${b * (1 - e)}px 0 round ${8 + 8 * e}px)` : 'none';
  poster.style.transform = `scale(${1.12 - .12 * e})`;
  bench.classList.toggle('open', k > .1);

  const wasOpen = opened;
  opened = k === 1;
  if (opened && !wasOpen) { say(state, `Opening ${kind(order[0])}`); if (!still) wait(700).then(() => opened && play()); }
  if (!opened) {
    if (wasOpen) close();
    say(state, chosen ? `Best of ${rows.length - bad}: ${kind(order[0])}` : out ? `${out} can't play on this TV` : `${rows.length} files for one film`);
  }
}

/* Scroll. The scene follows with a little weight, so a mouse wheel does not make it jump. */
const get = $('#get'), more = $('#more');
const pinned = matchMedia('(prefers-reduced-motion: no-preference) and (min-height: 561px)');
let at = -1, want = 0, running = false;
function look() {
  const vh = innerHeight, p = pick.getBoundingClientRect(), mid = vh / 2;
  want = pinned.matches ? clamp(-p.top / (p.height - vh)) : 1;
  let id = p.top > mid ? `home/${films[home.now()][1]}` : at > .68 && !player.classList.contains('cut') ? 'title' : '';
  if (more.getBoundingClientRect().top < mid) id = `wall/${shelf.now()}`;
  const tv2 = show.getBoundingClientRect();
  if (tv2.top < mid) id = tv2.bottom > mid * .3 ? `feat/${names[tour.now()].dataset.id}` : '';
  shine(id);
  document.body.classList.toggle('lights-up', get.getBoundingClientRect().top < vh * .5);
  if (!running) { running = true; requestAnimationFrame(follow); }
}
function follow() {
  const d = want - at;
  at = Math.abs(d) < .0008 || still || at < 0 ? want : at + d * .16;
  scene(at);
  running = at !== want;
  if (running) requestAnimationFrame(follow); else look2();
}
let lit = '';
function look2() {                              // light once more when the scene has settled
  const now = at > .68 ? 'open' : 'shut';
  if (now !== lit) { lit = now; look(); }
}
addEventListener('scroll', look, { passive: true });
addEventListener('resize', () => { look(); scene(at); });

/* The main button opens into the code */
const grab = $('#grab'), opener = $('#open'), code = $('#code');
function size() { grab.style.setProperty('--w', `${(grab.matches('.open') ? code : opener).offsetWidth}px`); }
function reveal(on) {
  grab.classList.toggle('open', on); grab.classList.toggle('typed', on);
  code.inert = !on; opener.inert = on; opener.setAttribute('aria-expanded', on);
  [...$('#fine').children].forEach((s, k) => { s.inert = on ? !k : !!k; });
  size();
}
opener.onclick = (e) => { e.preventDefault(); reveal(true); code.querySelector('button').focus({ preventScroll: true }); };
addEventListener('keydown', (e) => { if (e.key === 'Escape' && grab.matches('.open')) { reveal(false); opener.focus(); } });
document.fonts.ready.then(size);

/* The big code types itself, and the quote lights up, when they come into view */
const once = new IntersectionObserver((seen) => seen.forEach((s) => { if (s.isIntersecting) { once.unobserve(s.target); s.target.classList.add('typed'); } }), { threshold: .8 });
once.observe($('#number')); once.observe($('.big'));

/* Copy the code */
document.querySelectorAll('[data-copy]').forEach((b) => b.addEventListener('click', async () => {
  const t = b.querySelector('[data-label]'), old = t.dataset.label ||= t.textContent, box = b.closest('.grab, .get');
  let ok = true;
  try { await navigator.clipboard.writeText('9638679'); } catch { ok = false; }
  say(t, ok ? 'Copied' : 'Not copied');
  if (ok) {
    b.dataset.done = '';
    if (!still) box.querySelectorAll('.digits i').forEach((d, k) => d.animate([{}, { transform: 'translateY(-.09em)', offset: .4 }, {}], { duration: 420, delay: k * 35, easing: EASE }));
  }
  await wait(1800);
  say(t, old); delete b.dataset.done;
}));

/* The film clip loads only when the scene is near */
new IntersectionObserver((seen, io) => { if (seen[0].isIntersecting) { io.disconnect(); film.preload = 'auto'; [2, 4].forEach(shelf.load); } }, { rootMargin: '100%' }).observe(pick);
label();
home.load(home.now() - 1);
look();
still ? stop() : start();
