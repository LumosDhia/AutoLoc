'use strict';

const DAY = 86400000;
const dayNumber = iso => Math.round(Date.parse(iso) / DAY);
const shortDate = n => new Date(n * DAY).toLocaleDateString('en-GB', { day: 'numeric', month: 'short', timeZone: 'UTC' });

const section = (title, note, ...body) => el('section', {},
  el('h2', {}, title), note ? el('p', { className: 'note' }, note) : '', ...body);

function hero(agencies, vehicles) {
  const cities = [...new Set(agencies.map(a => a.ville))].join(', ');
  const label = (x, y, text, anchor = 'start') => svg('text', { x, y, 'text-anchor': anchor }, text);
  const drawing = car('SUV', 'car blueprint');
  drawing.setAttribute('viewBox', '-30 -22 300 140');
  drawing.append(
    svg('path', { d: 'M18 108 L224 108 M18 102 L18 114 M224 102 L224 114', class: 'dim' }),
    svg('path', { d: 'M24 66 L2 -6 L-22 -6 M100 15 L122 -8 L160 -8 M204 56 L226 20 L262 20', class: 'dim' }),
    label(-24, -11, 'plate'), label(124, -12, 'category'), label(262, 15, 'daily rate', 'end'),
    label(121, 106, 'one vehicle record', 'middle'));
  return el('div', { className: 'hero' },
    el('div', {},
      el('p', { className: 'kicker' }, 'Multi-agency vehicle rental'),
      el('h3', {}, 'Every car, every booking, every agency. One logbook.'),
      el('p', {}, `AutoLoc runs the counter of a car rental company with ${agencies.length} agencies (${cities}) and ${vehicles.length} vehicles. It records who books which car, signs the contract, takes the payment and keeps the workshop history.`),
      el('p', {}, 'Built as the Information Systems Architecture case study at ESPRIT, with Java and Spring Boot.'),
      el('p', { className: 'links' },
        el('a', { href: 'https://github.com/LumosDhia/AutoLoc', target: '_blank', rel: 'noopener' }, 'Source code'),
        el('a', { href: 'swagger-ui/index.html', target: '_blank' }, 'API reference'))),
    el('div', { className: 'plan' }, drawing));
}

function lineup(vehicles) {
  return section('The fleet', 'Available means not rented and not in the workshop.',
    el('div', { className: 'lineup' }, ...Object.keys(CARS).map(k => {
      const own = vehicles.filter(v => v.categorie === k);
      const free = own.filter(v => v.statut === 'DISPONIBLE').length;
      return el('figure', {}, car(k),
        el('figcaption', {}, el('strong', {}, words(k)),
          el('span', {}, `${free} of ${own.length} available`),
          el('span', {}, own.length ? `from ${Math.min(...own.map(v => v.tarifJournalier))} TND a day` : 'none yet')));
    })));
}

function journey() {
  const stops = [
    ['Client', 'registers with an email and a driving licence.'],
    ['Reservation', 'links the client to one vehicle for a start and an end date.'],
    ['Contract', 'is signed on that reservation, with the total amount.'],
    ['Payment', 'by card, cash or transfer, attached to the contract.'],
    ['Return', 'closes the rental each night and frees the car.'],
  ];
  return section('How a rental travels', null,
    el('ol', { className: 'road' }, ...stops.map(([name, text]) => el('li', {}, el('strong', {}, name), el('span', {}, text)))));
}

function calendar(vehicles, reservations, clients) {
  const today = Math.floor((Date.now() - new Date().getTimezoneOffset() * 60000) / DAY);
  const from = today - 7, days = 24;
  const pct = n => `${(n / days) * 100}%`;
  const rows = vehicles.map(v => {
    const bars = reservations.filter(r => r.vehiculeId === v.idVehicule)
      .map(r => ({ r, a: Math.max(0, dayNumber(r.dateDebut) - from), b: Math.min(days, dayNumber(r.dateFin) - from + 1) }))
      .filter(x => x.b > x.a)
      .map(({ r, a, b }) => {
        const c = clients.find(x => x.idClient === r.clientId);
        const who = c ? `${c.prenom} ${c.nom}` : 'no client';
        const bar = el('span', { className: `bar ${r.statut}`, tabIndex: 0,
          title: `${who}, ${shortDate(dayNumber(r.dateDebut))} to ${shortDate(dayNumber(r.dateFin))}, ${words(r.statut)}` }, c ? c.prenom : '');
        Object.assign(bar.style, { left: pct(a), width: pct(b - a) });
        return bar;
      });
    const line = el('i', { className: 'today' });
    line.style.left = pct(today - from + 0.5);
    return el('div', { className: 'lane' }, el('span', { className: 'plate' }, v.immatriculation),
      el('div', {}, line, ...bars));
  });
  const scale = el('div', { className: 'lane scale' }, el('span'),
    el('div', {}, ...[0, 7, 14, 21].map(n => {
      const s = el('span', {}, n === 7 ? `Today, ${shortDate(from + n)}` : shortDate(from + n));
      s.style.left = pct(n);
      return s;
    })));
  const key = el('p', { className: 'key' }, ...['CONFIRMEE', 'EN_ATTENTE', 'TERMINEE', 'ANNULEE']
    .map(s => el('span', {}, el('i', { className: s }), words(s))));
  return section('Bookings on the road', 'One lane per car, one week back and two ahead. Hover a booking for details.',
    el('div', { className: 'sheet calendar' }, ...rows, scale, key));
}

function charts(vehicles, revenue) {
  const max = Math.max(1, ...revenue.map(r => Number(r.chiffreAffaires)));
  const bars = revenue.map(r => {
    const fill = el('i');
    fill.style.width = `${(Number(r.chiffreAffaires) / max) * 100}%`;
    return el('div', { className: 'rev', title: `${r.agence}: ${money(r.chiffreAffaires)}` },
      el('span', {}, r.agence), el('div', {}, fill), el('b', {}, money(r.chiffreAffaires)));
  });
  const states = [['DISPONIBLE', 'Available'], ['LOUE', 'Rented'], ['MAINTENANCE', 'Workshop']]
    .map(([k, name]) => [k, name, vehicles.filter(v => v.statut === k).length]);
  const meter = el('div', { className: 'meter' }, ...states.filter(s => s[2]).map(([k, name, n]) => {
    const part = el('i', { className: k, title: `${name}: ${n}` });
    part.style.flexGrow = n;
    return part;
  }));
  return el('div', { className: 'pair' },
    section('Contract value by agency', null, el('div', { className: 'sheet' }, ...(bars.length ? bars : ['No contracts yet.']))),
    section('Where the cars are', null, el('div', { className: 'sheet' }, meter,
      el('ul', { className: 'legend' }, ...states.map(([k, name, n]) =>
        el('li', {}, el('i', { className: k }), `${name} `, el('b', {}, String(n))))))));
}

function dataModel() {
  const boxes = { Client: [20, 30], Reservation: [230, 30], Contract: [440, 30], Payment: [650, 30],
    Equipment: [20, 150], Vehicle: [230, 150], Maintenance: [440, 150], Agency: [230, 270], Employee: [440, 270] };
  const links = [
    ['M150 52 H230', '1', '*', 156, 214], ['M360 52 H440', '1', '0..1', 366, 414], ['M570 52 H650', '1', '*', 576, 636],
    ['M295 150 V74', '1', '*', 301, 301, 142, 88], ['M150 172 H230', '*', '*', 156, 220], ['M360 172 H440', '1', '*', 366, 428],
    ['M295 270 V194', '1', '*', 301, 301, 262, 208], ['M360 292 H440', '1', '*', 366, 428]];
  const root = svg('svg', { viewBox: '0 0 800 330', role: 'img', class: 'model',
    'aria-label': 'Data model: a client makes reservations, each for one vehicle. A reservation may have one contract, which has payments. An agency owns vehicles and employs staff. Vehicles have equipment and maintenance.' });
  for (const [d, a, b, x1, x2, y1, y2] of links) {
    const flat = y1 === undefined;
    const y = Number(d.split(' ')[1]) - 6;
    root.append(svg('path', { d }), svg('text', { x: x1, y: flat ? y : y1, class: 'card' }, a),
      svg('text', { x: x2, y: flat ? y : y2, class: 'card' }, b));
  }
  for (const [name, [x, y]] of Object.entries(boxes)) {
    root.append(svg('rect', { x, y, width: 130, height: 44, rx: 6 }),
      svg('text', { x: x + 65, y: y + 28, 'text-anchor': 'middle' }, name));
  }
  return section('The data model', '1 is one, * is many.', el('div', { className: 'sheet scroll' }, root));
}

function engine() {
  const layers = [
    ['Browser', 'This interface: plain HTML, CSS and JavaScript'],
    ['REST controllers', 'Validate input and return clear errors'],
    ['Services', 'Hold the business rules, inside transactions'],
    ['Repositories', 'Spring Data JPA and JPQL queries'],
    ['Database', 'MariaDB in development, a private in-memory copy in this demo'],
  ];
  return section('Under the hood', null, el('div', { className: 'pair' },
    el('ol', { className: 'layers' }, ...layers.map(([a, b]) => el('li', {}, el('strong', {}, a), el('span', {}, b)))),
    el('div', { className: 'sheet jobs' },
      el('h4', {}, 'Runs on its own'),
      el('p', {}, el('b', {}, '07:00 weekdays'), ' lists contracts ending within 48 hours.'),
      el('p', {}, el('b', {}, '01:00 daily'), ' closes finished rentals and releases the cars.'),
      el('h4', {}, 'Watches every call'),
      el('p', {}, 'Spring AOP aspects log requests, measure slow methods and record failures.'))));
}

async function overviewPage() {
  const [vehicles, reservations, clients, agencies, revenue] = await Promise.all(
    ['vehicules', 'reservations', 'clients', 'agences', 'recherches/chiffre-affaires-agences'].map(p => api(p)));
  return [hero(agencies, vehicles), lineup(vehicles), journey(), calendar(vehicles, reservations, clients),
    charts(vehicles, revenue), dataModel(), engine()];
}
