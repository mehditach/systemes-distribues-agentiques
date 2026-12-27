# Projet : e-bank en micro-services avec agent IA

Spring Boot 3.5, Spring Cloud, Spring AI (MCP Streamable), Ollama, Angular 21.

| Module | Port |
|---|---|
| discovery-service | 8761 |
| config-service | 8888 |
| gateway-service | 9999 |
| customer-service | 8056 |
| ebank-service | 8057 |
| ebank-chatbot-service | 8058 |
| angular-front | 4200 |

```powershell
.\mvnw.cmd clean package
.\lancer.ps1
```

```powershell
cd angular-front; npm install; npx ng serve
```

Tokens des bots : variables d'environnement `TELEGRAM_BOT_TOKEN` et `DISCORD_BOT_TOKEN`.

Modèle IA : OpenAI si `EBANK_OPENAI_KEY` est enregistrée (`.\enregistrer-cle-openai.ps1`), sinon Ollama. Pour forcer : `.\lancer.ps1 -Modele ollama`.

Rapport : [rapport/Projet-Rapport-TACHTOUKT-Elmehdi.pdf](rapport/Projet-Rapport-TACHTOUKT-Elmehdi.pdf)
