// Client MCP minimal (Streamable HTTP) : teste les outils des services, sans le chatbot ni le modèle.
// Usage : node rapport/test-mcp.mjs
async function connecter(url) {
  let session, id = 0;
  const envoyer = async (method, params, notification = false) => {
    const r = await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', Accept: 'application/json, text/event-stream',
        ...(session && { 'Mcp-Session-Id': session }) },
      body: JSON.stringify({ jsonrpc: '2.0', method, params, ...(!notification && { id: ++id }) }),
    });
    session ??= r.headers.get('Mcp-Session-Id');
    if (!r.ok) throw new Error(`HTTP ${r.status}`);
    if (notification) return;
    // La réponse arrive en JSON ou en flux SSE
    const texte = await r.text();
    const json = texte.trimStart().startsWith('{') ? texte
      : texte.split('\n').filter((l) => l.startsWith('data:')).map((l) => l.slice(5)).find((l) => JSON.parse(l).id === id);
    const message = JSON.parse(json);
    if (message.error) throw new Error(message.error.message);
    return message.result;
  };
  const { serverInfo } = await envoyer('initialize',
    { protocolVersion: '2025-03-26', capabilities: {}, clientInfo: { name: 'test-mcp', version: '1.0' } });
  await envoyer('notifications/initialized', {}, true);
  const { tools } = await envoyer('tools/list', {});
  console.log(`\n=== ${serverInfo.name} (${url}) : ${tools.length} outils ===`);
  for (const t of tools) console.log(`  ${t.name} : ${t.description}`);
  return async (name, args) => {
    const r = await envoyer('tools/call', { name, arguments: args });
    console.log(`\n> ${name}(${JSON.stringify(args)})${r.isError ? '  [erreur]' : ''}\n  ${r.content.map((c) => c.text).join('\n  ')}`);
  };
}

const clients = await connecter('http://localhost:8056/mcp');
await clients('getAllCustomers', {});
await clients('findCustomerById', { id: 2 });

const comptes = await connecter('http://localhost:8057/mcp');
await comptes('getAccountsOfCustomer', { customerId: 2 });
await comptes('getBankAccountById', { accountId: 'CPT-003' });
await comptes('debit', { accountId: 'CPT-003', amount: 999999 });
