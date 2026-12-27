# TP2 : architecture micro-services (factures, clients, produits)

| Service | Port | Rôle |
|---|---|---|
| discovery-service | 8761 | Annuaire Eureka |
| config-service | 9999 | Configuration centralisée (dossier `config-repo`) |
| customer-service | 8081 | Clients (Spring Data REST) |
| inventory-service | 8082 | Produits (Spring Data REST) |
| billing-service | 8083 | Factures, avec OpenFeign |
| gateway-service | 8888 | Spring Cloud Gateway |

## Lancer (PowerShell, dans ce dossier)

```powershell
.\mvnw.cmd clean package
.\lancer.ps1
.\arreter.ps1
```

## Routage

- Dynamique (par défaut) : `http://localhost:8888/customer-service/api/customers`
- Statique : `.\lancer.ps1 -ProfilGateway statique`, puis `http://localhost:8888/api/customers`
- Facture complète : `http://localhost:8888/billing-service/api/bills/1`
