import { createRequire } from 'node:module';
import { mkdirSync, readFileSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const { chromium } = createRequire(import.meta.url)('playwright');
const here = dirname(fileURLToPath(import.meta.url));
const repo = resolve(here, '..', '..');
const fontDir = join(repo, 'shared/src/commonMain/composeResources/font');
const out = join(here, 'out', 'creative');
const guides = process.argv.includes('--guides');

const assets = {
  header: { width: 3840, height: 1646, safe: { x: 1097, y: 493, width: 1646, height: 661 } },
  'search-results': { width: 3840, height: 2560, safe: { x: 836, y: 765, width: 2168, height: 1030 } },
};

const font = (file, weight) =>
  `@font-face{font-family:'Jakarta';font-weight:${weight};src:url('data:font/ttf;base64,${readFileSync(join(fontDir, file)).toString('base64')}')}`;
const fonts = [font('plus_jakarta_sans_bold.ttf', 700), font('plus_jakarta_sans_extrabold.ttf', 800)].join('\n');

const star = (fill) =>
  `<svg viewBox="0 0 24 24"><path d="M12 2.6l2.75 6.2 6.75.6-5.1 4.45 1.5 6.6L12 16.98 6.1 20.45l1.5-6.6L2.5 9.4l6.75-.6z" fill="${fill}" stroke="${fill}" stroke-width="1.2" stroke-linejoin="round"/></svg>`;
const arrow =
  '<svg viewBox="0 0 24 24"><path d="M4.5 11.2l13.4 2.2M13.6 7.4l4.7 6.1-6.2 3.9" fill="none" stroke="#3b1a8f" stroke-width="2.8" stroke-linecap="round" stroke-linejoin="round"/></svg>';

function random(seed) {
  let state = seed >>> 0;
  return () => {
    state = (Math.imul(state, 1664525) + 1013904223) >>> 0;
    return state / 4294967296;
  };
}

function field({ seed, columns, rows, tile, gap, mask }) {
  const next = random(seed);
  const glyphs = ['1', '2', '3', '4', '5', '6', '7', '8', '9', 'A', 'E', 'R', 'S', 'T', 'star'];
  const step = tile + gap;
  const cells = [];
  for (let r = 0; r < rows; r++) {
    for (let c = 0; c < columns; c++) {
      const roll = next();
      const glyph = glyphs[Math.floor(next() * glyphs.length)];
      const content = roll < 0.45 ? '' : glyph === 'star' ? star('rgba(229,231,235,.55)') : glyph;
      const hi = roll > 0.965 ? ' hi' : '';
      cells.push(`<div class="ft${hi}" style="left:${c * step}px;top:${r * step}px;width:${tile}px;height:${tile}px;font-size:${Math.round(tile * 0.42)}px">${content}</div>`);
    }
  }
  return `<div class="field" style="width:${columns * step}px;height:${rows * step}px;-webkit-mask-image:${mask};mask-image:${mask}">${cells.join('')}</div>`;
}

function iconRow() {
  const tiles = [
    '<div class="kt">7</div>',
    `<div class="kt">${star('#6a2fe0')}</div>`,
    '<div class="kt">A</div>',
    `<div class="kt amber">${arrow}</div>`,
  ];
  return `<div class="glow"></div><div class="row">${tiles.join('')}</div>`;
}

function board(kind) {
  const sudoku = [
    ['1', '', '3', ''],
    ['', '4', '', '2'],
    ['2', '', 'hi:4', ''],
    ['', '3', '', '1'],
  ];
  const words = [
    ['S', 'E', 'A', 'W'],
    ['hi:C', 'hi:A', 'hi:L', 'hi:M'],
    ['R', 'O', 'K', 'E'],
    ['G', 'R', 'I', 'D'],
  ];
  const stars = [
    ['dot', 'star', 'dot', ''],
    ['', 'dot', '', 'star'],
    ['star', 'dot', '', 'dot'],
    ['dot', '', 'star', ''],
  ];
  const grid = { sudoku, words, stars }[kind];
  const cells = grid
    .flat()
    .map((value) => {
      if (value === 'star') return `<div class="bt amber">${star('#3b1a8f')}</div>`;
      if (value === 'dot') return '<div class="bt"><span class="dot"></span></div>';
      if (value.startsWith('hi:')) return `<div class="bt hi">${value.slice(3)}</div>`;
      return `<div class="bt${value === '' ? '' : ' given'}">${value}</div>`;
    })
    .join('');
  return `<div class="board">${cells}</div>`;
}

function page(name) {
  const a = assets[name];
  const header = name === 'header';
  const centerX = a.safe.x + a.safe.width / 2;
  const centerY = a.safe.y + a.safe.height / 2;
  const fieldHtml = header
    ? field({
        seed: 7,
        columns: 22,
        rows: 12,
        tile: 230,
        gap: 46,
        mask: 'radial-gradient(ellipse 34% 52% at 50% 50%, rgba(0,0,0,0) 0%, rgba(0,0,0,0) 45%, rgba(0,0,0,.9) 100%)',
      })
    : field({
        seed: 11,
        columns: 20,
        rows: 16,
        tile: 250,
        gap: 50,
        mask: 'radial-gradient(ellipse 42% 40% at 50% 50%, rgba(0,0,0,0) 0%, rgba(0,0,0,0) 50%, rgba(0,0,0,.85) 100%)',
      });
  const art = header ? iconRow() : `<div class="glow wide"></div><div class="boards">${board('sudoku')}${board('words')}${board('stars')}</div>`;
  const guide = guides
    ? `<div style="position:absolute;left:${a.safe.x}px;top:${a.safe.y}px;width:${a.safe.width}px;height:${a.safe.height}px;outline:6px dashed #22d3ee"></div>`
    : '';
  return `<!DOCTYPE html><html><head><style>
    ${fonts}
    *{box-sizing:border-box;margin:0;padding:0}
    body{width:${a.width}px;height:${a.height}px;overflow:hidden;position:relative;font-family:'Jakarta';color:#fff;
      background:radial-gradient(ellipse 60% 70% at 50% 50%, #3b1a84 0%, rgba(59,26,132,0) 70%),
        radial-gradient(ellipse 50% 60% at 100% 0%, #4a23a0 0%, rgba(74,35,160,0) 70%),
        radial-gradient(ellipse 50% 60% at 0% 100%, #2e1566 0%, rgba(46,21,102,0) 70%),
        linear-gradient(180deg,#22104f 0%,#150b33 60%,#0f0a22 100%)}
    body::before{content:'';position:absolute;inset:0;
      background-image:linear-gradient(rgba(255,255,255,.03) 2px,transparent 2px),linear-gradient(90deg,rgba(255,255,255,.03) 2px,transparent 2px);
      background-size:160px 160px;background-position:${centerX % 160}px ${centerY % 160}px}
    .field{position:absolute;left:${centerX}px;top:${centerY}px;transform:translate(-50%,-50%) perspective(4000px) rotateX(18deg) rotateZ(-12deg)}
    .ft{position:absolute;border-radius:22%;background:rgba(255,255,255,.05);border:3px solid rgba(255,255,255,.07);
      display:flex;align-items:center;justify-content:center;font-weight:700;color:rgba(229,231,235,.6)}
    .ft svg{width:44%;height:44%}
    .ft.hi{background:#6d28d9;border-color:#7c3aed;color:#fff;box-shadow:0 0 120px rgba(124,58,237,.55)}
    .glow{position:absolute;left:${centerX}px;top:${centerY}px;width:2000px;height:1000px;transform:translate(-50%,-50%);
      background:radial-gradient(ellipse 50% 50% at 50% 50%, rgba(124,58,237,.55) 0%, rgba(124,58,237,0) 70%)}
    .glow.wide{width:3000px;height:1500px}
    .row{position:absolute;left:${centerX}px;top:${centerY}px;transform:translate(-50%,-50%);display:flex;gap:72px}
    .kt{width:340px;height:340px;border-radius:30%;background:linear-gradient(180deg,#ffffff 0%,#e7e0f8 100%);
      display:flex;align-items:center;justify-content:center;font-weight:800;font-size:190px;color:#6a2fe0;
      box-shadow:0 18px 0 rgba(48,16,120,.55),0 50px 110px rgba(8,2,30,.6)}
    .kt svg{width:58%;height:58%}
    .kt.amber{background:linear-gradient(180deg,#ffd987 0%,#ffa63d 100%);transform:rotate(9deg) translate(10px,14px)}
    .kt.amber svg{width:66%;height:66%}
    .boards{position:absolute;left:${centerX}px;top:${centerY}px;transform:translate(-50%,-50%);display:flex;gap:130px}
    .board{display:grid;grid-template-columns:repeat(4,116px);gap:18px;padding:44px;border-radius:64px;
      background:rgba(14,9,32,.82);border:4px solid rgba(255,255,255,.09);box-shadow:0 50px 140px rgba(5,0,20,.65)}
    .bt{width:116px;height:116px;border-radius:28%;background:rgba(255,255,255,.07);display:flex;align-items:center;justify-content:center;
      font-weight:800;font-size:66px;color:#f5f3ff}
    .bt.given{background:rgba(255,255,255,.12)}
    .bt.hi{background:#7c3aed;box-shadow:0 0 70px rgba(124,58,237,.7)}
    .bt.amber{background:linear-gradient(180deg,#ffd987 0%,#ffa63d 100%)}
    .bt svg{width:62%;height:62%}
    .dot{width:22px;height:22px;border-radius:50%;background:rgba(229,231,235,.35)}
  </style></head><body>
    ${fieldHtml}
    ${art}
    ${guide}
  </body></html>`;
}

const browser = await chromium.launch();
mkdirSync(out, { recursive: true });
for (const [name, a] of Object.entries(assets)) {
  const tab = await browser.newPage({ viewport: { width: a.width, height: a.height }, deviceScaleFactor: 1 });
  await tab.setContent(page(name), { waitUntil: 'load' });
  await tab.evaluate(() => document.fonts.ready);
  const file = join(out, `${name}${guides ? '-guides' : ''}.png`);
  await tab.screenshot({ path: file });
  console.log(file);
  await tab.close();
}
await browser.close();
