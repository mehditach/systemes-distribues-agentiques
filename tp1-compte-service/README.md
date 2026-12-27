# TP1 : Micro-service de gestion de comptes bancaires

Spring Boot 3.5, Java 17, Spring Data JPA, H2, Lombok.

## Lancer

Ouvrir le dossier dans IntelliJ et exécuter `CompteServiceApplication`, ou :

```powershell
.\mvnw.cmd spring-boot:run
```

`JAVA_HOME` doit pointer vers un JDK 17 ou plus.

## Adresses (port 8081)

| Adresse | Rôle |
|---|---|
| `/api/comptes` | API REST (contrôleur, service, DTO) |
| `/data/comptes` | API générée par Spring Data REST |
| `/data/comptes?projection=resume` | Projection |
| `/data/comptes/search/parType?type=COMPTE_COURANT` | Recherche par type |
| `/swagger-ui/index.html` | Documentation Swagger |
| `/graphiql` | Interface de test GraphQL |
| `/h2-console` | Base H2 (URL JDBC : `jdbc:h2:mem:comptes-db`) |

## Exemples GraphQL

```graphql
query {
  comptes { id solde type devise }
}

mutation {
  ajouterCompte(compte: { solde: 5000, devise: "MAD", type: COMPTE_COURANT }) { id solde }
}
```

## Structure

`entities` et `repositories` (DAO), `dto` et `mappers`, `services` (métier), `web` (REST et GraphQL).

## Test

```powershell
.\mvnw.cmd test
```
