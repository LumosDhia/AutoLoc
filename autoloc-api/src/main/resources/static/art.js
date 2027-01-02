'use strict';

// Side profiles drawn for this project, one per vehicle category. Front is on the right, viewBox 240 x 100.
const CARS = {
  CITADINE: {
    body: 'M34 78 L31 60 Q32 50 46 47 L70 25 Q76 20 88 20 L140 20 Q155 21 167 34 L183 48 Q210 53 213 64 L213 78 L198 78 A20 20 0 0 0 158 78 L86 78 A20 20 0 0 0 46 78 Z',
    glass: 'M58 46 L76 28 Q79 26 86 26 L108 26 L108 46 Z M116 26 L139 26 Q150 27 160 37 L168 46 L116 46 Z',
    wheels: [66, 178] },
  BERLINE: {
    body: 'M12 78 L12 60 Q14 52 28 50 L56 47 L86 27 Q93 22 108 22 L140 22 Q154 23 164 32 L184 48 Q226 52 229 64 L229 78 L207 78 A20 20 0 0 0 167 78 L79 78 A20 20 0 0 0 39 78 Z',
    glass: 'M70 46 L91 31 Q96 28 106 28 L118 28 L118 46 Z M126 28 L140 28 Q150 29 158 35 L172 46 L126 46 Z',
    wheels: [59, 187] },
  SUV: {
    body: 'M18 78 L18 32 Q20 18 36 17 L144 17 Q157 18 166 28 L183 45 Q221 49 224 62 L224 78 L206 78 A22 22 0 0 0 162 78 L84 78 A22 22 0 0 0 40 78 Z',
    glass: 'M30 44 L30 30 Q31 24 39 24 L72 24 L72 44 Z M80 24 L114 24 L114 44 L80 44 Z M122 24 L143 24 Q152 25 159 33 L170 44 L122 44 Z',
    rack: 'M44 12 L136 12 M54 12 L54 17 M124 12 L124 17', wheels: [62, 184] },
  UTILITAIRE: {
    body: 'M14 78 L14 19 Q14 12 23 12 L148 12 Q163 13 172 25 L192 45 Q224 51 227 64 L227 78 L207 78 A20 20 0 0 0 167 78 L79 78 A20 20 0 0 0 39 78 Z',
    glass: 'M142 20 L150 20 Q158 21 164 28 L180 45 L142 45 Z',
    rack: 'M132 13 L132 76 M26 40 L120 40', wheels: [59, 187] },
};

function svg(tag, attrs = {}, ...children) {
  const node = document.createElementNS('http://www.w3.org/2000/svg', tag);
  for (const [k, v] of Object.entries(attrs)) node.setAttribute(k, v);
  node.append(...children);
  return node;
}

function car(category, cls = 'car') {
  const c = CARS[category];
  const wheel = x => svg('g', {},
    svg('circle', { cx: x, cy: 78, r: 16, class: 'tyre' }),
    svg('circle', { cx: x, cy: 78, r: 8, class: 'rim' }),
    svg('circle', { cx: x, cy: 78, r: 2.5, class: 'hub' }));
  return svg('svg', { viewBox: '0 0 240 100', class: cls, 'aria-hidden': 'true' },
    svg('path', { d: c.body, class: 'body' }),
    svg('path', { d: c.glass, class: 'glass' }),
    svg('path', { d: c.rack || '', class: 'detail' }),
    svg('line', { x1: 4, y1: 94.5, x2: 236, y2: 94.5, class: 'ground' }),
    ...c.wheels.map(wheel));
}
