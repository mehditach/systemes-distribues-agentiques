// Prend les captures du rapport avec Edge sans fenêtre (services et Angular lancés).
// Usage : node --experimental-websocket rapport/captures.mjs
import { spawn } from 'node:child_process';
import { mkdirSync, mkdtempSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join } from 'node:path';

const EDGE = 'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe';
const OUT = new URL('./captures/', import.meta.url);
const NOM = 'Elmehdi TACHTOUKT';
mkdirSync(OUT, { recursive: true });

const edge = spawn(EDGE, ['--headless=new', '--remote-debugging-port=9333', '--no-first-run',
  `--user-data-dir=${mkdtempSync(join(tmpdir(), 'edge-'))}`, 'about:blank']);
const pause = (ms) => new Promise((r) => setTimeout(r, ms));
await pause(3000);
const page = (await (await fetch('http://127.0.0.1:9333/json')).json()).find((t) => t.type === 'page');
const ws = new WebSocket(page.webSocketDebuggerUrl);
await new Promise((r) => (ws.onopen = r));
let id = 0;
const attentes = new Map();
ws.onmessage = (m) => {
  const d = JSON.parse(m.data);
  attentes.get(d.id)?.(d.result);
};
const cdp = (method, params = {}) => new Promise((r) => {
  attentes.set(++id, r);
  ws.send(JSON.stringify({ id, method, params }));
});
const js = async (expression) =>
  (await cdp('Runtime.evaluate', { expression, awaitPromise: true, returnByValue: true })).result.value;
const jusqua = async (condition) => {
  for (let i = 0; i < 180; i++) {
    if (await js(condition)) return;
    await pause(1000);
  }
  throw new Error('Délai dépassé : ' + condition);
};

await cdp('Emulation.setDeviceMetricsOverride', { width: 1100, height: 800, deviceScaleFactor: 1, mobile: false });

async function ouvrir(url, condition) {
  await cdp('Page.navigate', { url });
  await pause(1500);
  await jusqua(condition);
  await pause(1000);
}
async function capturer(nom) {
  // Étiquette avec le nom sur les pages qui ne l'affichent pas déjà
  await js(`if (!document.body.innerText.includes('${NOM}')) {
    const e = document.createElement('div'); e.textContent = '${NOM}';
    e.style.cssText = 'position:fixed;right:12px;bottom:12px;background:#0d6efd;color:#fff;padding:6px 12px;border-radius:6px;font:bold 15px sans-serif;z-index:99999';
    document.body.appendChild(e); }`);
  const { data } = await cdp('Page.captureScreenshot', { format: 'png', captureBeyondViewport: true });
  writeFileSync(new URL(nom + '.png', OUT), Buffer.from(data, 'base64'));
  console.log('OK', nom);
}

await ouvrir('http://localhost:8761', `document.body.innerText.includes('EBANK-CHATBOT-SERVICE')`);
await capturer('1-eureka');
await ouvrir('http://localhost:8057/swagger-ui/index.html', `document.body.innerText.includes('/accounts')`);
await capturer('2-swagger');

await ouvrir('http://localhost:4200/accounts', `document.querySelectorAll('tbody tr').length > 0`);
await js(`document.querySelector('tbody button').click()`);
await jusqua(`document.body.innerText.includes('Virement de')`);
await capturer('3-angular-comptes');

await ouvrir('http://localhost:4200/customers', `document.body.innerText.includes('Yassine')`);
await capturer('4-angular-clients');

await ouvrir('http://localhost:4200/bot', `!!document.querySelector('form input')`);
const questions = [
  'Quelle est la liste des clients ?',
  'Quels sont les comptes du client 2 ? Réponds dans un tableau.',
  'Fais un virement de 300 MAD du compte CPT-003 vers le compte CPT-004',
  'Quelle est la capitale du Japon ?',
];
for (const q of questions) {
  await js(`document.querySelector('form input').value = ${JSON.stringify(q)};
            document.querySelector('form button').click()`);
  await pause(1000);
  await jusqua(`!document.querySelector('form button').disabled`);
  await pause(500);
}
console.log(await js(`document.querySelector('main').innerText`));
await capturer('5-angular-chatbot');

ws.close();
edge.kill();
process.exit(0);
