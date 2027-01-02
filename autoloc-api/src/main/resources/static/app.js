'use strict';

const $ = id => document.getElementById(id);
const words = v => v ? v.charAt(0) + v.slice(1).toLowerCase().replaceAll('_', ' ') : '';
const money = v => v == null ? '' : `${Number(v).toFixed(2)} TND`;

// Field: [name, label, type, extra]. Types: text, email, date, number, bool, list of values, ref.
const agency = ['agenceId', 'Agency', 'ref', { of: 'agences' }];
const vehicle = ['vehiculeId', 'Vehicle', 'ref', { of: 'vehicules' }];
const phone = ['telephone', 'Phone', 'text', { pattern: '\\+?[0-9 ]{8,20}' }];

const PAGES = {
  vehicules: { title: 'Vehicles', id: 'idVehicule', name: v => `${v.marque} ${v.modele} (${v.immatriculation})`, fields: [
    ['immatriculation', 'Plate', 'text'], ['marque', 'Make', 'text'], ['modele', 'Model', 'text'],
    ['categorie', 'Category', ['CITADINE', 'BERLINE', 'SUV', 'UTILITAIRE']],
    ['tarifJournalier', 'Daily rate', 'number'],
    ['statut', 'Status', ['DISPONIBLE', 'LOUE', 'MAINTENANCE']], agency,
    ['equipementIds', 'Equipment', 'ref', { of: 'equipements', multiple: true, optional: true }]] },
  reservations: { title: 'Reservations', id: 'idReservation', name: r => `#${r.idReservation}, from ${r.dateDebut}`, fields: [
    ['clientId', 'Client', 'ref', { of: 'clients' }], vehicle,
    ['dateDebut', 'Start', 'date'], ['dateFin', 'End', 'date'],
    ['statut', 'Status', ['EN_ATTENTE', 'CONFIRMEE', 'ANNULEE', 'TERMINEE']]] },
  contrats: { title: 'Contracts', id: 'idContrat', fields: [
    ['reservationId', 'Reservation', 'ref', { of: 'reservations' }],
    ['dateSignature', 'Signed', 'date'], ['montantTotal', 'Total', 'number'], ['valide', 'Valid', 'bool']],
    // Payments are part of the contract: send them back unchanged on edit.
    keep: ['paiements'], extra: [['Paid', c => money(c.paiements.reduce((s, p) => s + Number(p.montant), 0))]] },
  clients: { title: 'Clients', id: 'idClient', name: c => `${c.prenom} ${c.nom}`, fields: [
    ['prenom', 'First name', 'text'], ['nom', 'Last name', 'text'], ['email', 'Email', 'email'], phone,
    ['numPermis', 'Licence no.', 'text'], ['dateInscription', 'Registered', 'date']] },
  maintenances: { title: 'Maintenance', id: 'idMaintenance', fields: [
    vehicle, ['dateDebut', 'Start', 'date'], ['dateFin', 'End', 'date'], ['description', 'Description', 'text']] },
  agences: { title: 'Agencies', id: 'idAgence', name: a => a.nom, fields: [
    ['nom', 'Name', 'text'], ['ville', 'City', 'text'], ['adresse', 'Address', 'text'], phone] },
  employes: { title: 'Staff', id: 'idEmploye', fields: [
    ['prenom', 'First name', 'text'], ['nom', 'Last name', 'text'], ['role', 'Role', ['AGENT', 'MANAGER']], agency] },
  equipements: { title: 'Equipment', id: 'idEquipement', name: e => e.libelle, fields: [['libelle', 'Label', 'text']] },
};

let current = 'overview';
let editing = null;
let refs = {};

async function api(path, options) {
  const res = await fetch(path, options && { ...options, headers: { 'Content-Type': 'application/json' } });
  if (res.ok) return res.status === 204 ? null : res.json();
  const body = await res.json().catch(() => ({}));
  const details = body.champs ? Object.entries(body.champs).map(([k, v]) => `${k}: ${v}`).join('; ') : '';
  throw new Error(details || body.message || `Request failed (${res.status})`);
}

function el(tag, props = {}, ...children) {
  const node = Object.assign(document.createElement(tag), props);
  node.append(...children);
  return node;
}

function table(headers, rows) {
  if (!rows.length) return el('div', { className: 'table empty' }, 'Nothing here yet.');
  return el('div', { className: 'table' }, el('table', {},
    el('thead', {}, el('tr', {}, ...headers.map(h => el('th', {}, h)))),
    el('tbody', {}, ...rows.map(cells => el('tr', {}, ...cells.map(c =>
      c instanceof Node ? c : el('td', {}, c == null ? '' : String(c))))))));
}

async function loadRefs(page) {
  const names = [...new Set(page.fields.filter(f => f[2] === 'ref').map(f => f[3].of))];
  refs = Object.fromEntries(await Promise.all(names.map(async n => [n, await api(n)])));
}

const refName = (of, id) => {
  const item = (refs[of] || []).find(x => x[PAGES[of].id] === id);
  return item ? PAGES[of].name(item) : '';
};

function display([name, , type, extra], row) {
  const v = row[name];
  if (type === 'ref') return extra.multiple ? v.map(i => refName(extra.of, i)).join(', ') : refName(extra.of, v);
  if (type === 'bool') return v ? 'Yes' : 'No';
  if (Array.isArray(type)) return words(v);
  if (type === 'number') return money(v);
  return v;
}

async function overview() {
  const [vehicles, reservations, clients, revenue] = await Promise.all(
    ['vehicules', 'reservations', 'clients', 'recherches/chiffre-affaires-agences'].map(p => api(p)));
  const stat = (label, value) => el('div', { className: 'stat' }, el('span', {}, label), el('strong', {}, String(value)));
  return [
    el('div', { className: 'stats' },
      stat('Vehicles', vehicles.length),
      stat('Available', vehicles.filter(v => v.statut === 'DISPONIBLE').length),
      stat('Reservations', reservations.length),
      stat('Clients', clients.length)),
    el('h2', {}, 'Revenue by agency'),
    table(['Agency', 'Revenue'], revenue.map(r => [r.agence, money(r.chiffreAffaires)])),
  ];
}

async function list(key) {
  const page = PAGES[key];
  const [rows] = await Promise.all([api(key), loadRefs(page)]);
  const extra = page.extra || [];
  return [table([...page.fields.map(f => f[1]), ...extra.map(e => e[0]), ''], rows.map(row => [
    ...page.fields.map(f => display(f, row)),
    ...extra.map(e => e[1](row)),
    el('td', { className: 'actions' },
      el('button', { className: 'link', onclick: () => openForm(row) }, 'Edit'),
      el('button', { className: 'link danger', onclick: () => remove(row) }, 'Delete')),
  ]))];
}

async function show(key = current) {
  // Never leave another page's rows clickable while the new ones load.
  if (key !== current) $('content').replaceChildren();
  current = key;
  $('notice').hidden = true;
  $('title').textContent = key === 'overview' ? 'Overview' : PAGES[key].title;
  $('add').hidden = key === 'overview';
  for (const b of $('menu').children) b.toggleAttribute('aria-current', b.dataset.key === key);
  try {
    const nodes = await (key === 'overview' ? overview() : list(key));
    if (current === key) $('content').replaceChildren(...nodes);
  } catch (e) { notice(e.message); }
}

function notice(text) {
  $('notice').textContent = text;
  $('notice').hidden = false;
}

function input([name, label, type, extra = {}], value) {
  let node;
  if (type === 'ref' || Array.isArray(type) || type === 'bool') {
    const options = type === 'ref' ? refs[extra.of].map(x => [x[PAGES[extra.of].id], PAGES[extra.of].name(x)])
      : type === 'bool' ? [['true', 'Yes'], ['false', 'No']] : type.map(v => [v, words(v)]);
    node = el('select', { name, multiple: !!extra.multiple, required: !extra.optional },
      ...options.map(([v, t]) => el('option', { value: v, textContent: t })));
    const chosen = [value].flat().map(String);
    if (value != null) for (const o of node.options) o.selected = chosen.includes(o.value);
  } else {
    node = el('input', { name, type, required: name !== 'description', value: value ?? '' });
    if (type === 'number') Object.assign(node, { step: '0.01', min: '0' });
    if (extra.pattern) node.pattern = extra.pattern;
  }
  return el('label', {}, label, node);
}

function openForm(row) {
  editing = row;
  const page = PAGES[current];
  $('formTitle').textContent = `${row ? 'Edit' : 'Add'}: ${page.title}`;
  $('formError').textContent = '';
  $('fields').replaceChildren(...page.fields.map(f => input(f, row?.[f[0]])));
  $('dialog').showModal();
}

$('form').onsubmit = async event => {
  event.preventDefault();
  const page = PAGES[current];
  const body = {};
  for (const [name, , type, extra = {}] of page.fields) {
    const node = $('form').elements[name];
    if (extra.multiple) body[name] = [...node.selectedOptions].map(o => Number(o.value));
    else if (type === 'ref' || type === 'number') body[name] = Number(node.value);
    else if (type === 'bool') body[name] = node.value === 'true';
    else body[name] = node.value;
  }
  for (const name of page.keep || []) body[name] = editing?.[name] ?? [];
  try {
    await api(editing ? `${current}/${editing[page.id]}` : current,
      { method: editing ? 'PUT' : 'POST', body: JSON.stringify(body) });
    $('dialog').close();
    show();
  } catch (e) { $('formError').textContent = e.message; }
};

async function remove(row) {
  if (!confirm('Delete this record?')) return;
  try {
    await api(`${current}/${row[PAGES[current].id]}`, { method: 'DELETE' });
    show();
  } catch (e) { notice(e.message); }
}

$('cancel').onclick = () => $('dialog').close();
$('add').onclick = async () => { await loadRefs(PAGES[current]); openForm(null); };
for (const [key, title] of [['overview', 'Overview'], ...Object.entries(PAGES).map(([k, p]) => [k, p.title])]) {
  const b = el('button', { textContent: title, onclick: () => show(key) });
  b.dataset.key = key;
  $('menu').append(b);
}

// Demo mode only: the card, the countdown and the heartbeat that keeps this visitor's data alive.
let deadline = 0;
async function heartbeat(first) {
  const res = await fetch('demo/session', { cache: 'no-store' }).catch(() => null);
  if (!res?.ok) return res?.status !== 404;
  const s = await res.json();
  deadline = Date.now() + s.secondsLeft * 1000;
  $('idle').textContent = s.idleMinutes;
  $('demo').hidden = false;
  if (s.fresh && !first) {
    $('dialog').close();
    await show();
    notice('Your demo data was reset. This is a fresh copy.');
  }
  return true;
}
setInterval(() => {
  if (!deadline) return;
  const left = Math.max(0, Math.round((deadline - Date.now()) / 1000));
  $('left').textContent = `${Math.floor(left / 60)}:${String(left % 60).padStart(2, '0')}`;
  if (!left) { deadline = 0; heartbeat(); }
}, 1000);
document.addEventListener('visibilitychange', () => { if (!document.hidden && deadline) heartbeat(); });

// The session must exist before the first data requests, or each would open its own.
heartbeat(true).then(demo => {
  if (demo) setInterval(heartbeat, 20000);
  show('overview');
});
