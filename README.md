# Carport Fog

Semesterprojekt på Datamatiker 2. semester, EK Lyngby, efterår 2026.

Vi har bygget et website til Johannes Fog, hvor en kunde kan bestille en carport efter egne mål.
Systemet beregner selv styklisten og prisen, og en sælger sender et tilbud.
Når kunden har oprettet en konto og betalt, kan kunden se sin stykliste.

## Gruppen

| Navn | GitHub | Email |
|---|---|---|
| Rosa Nielsen | [@nastanazari1382](https://github.com/nastanazari1382) | cph-nn249@stud.ek.dk |
| Rebecca Støjko Andersen | [@rean0002](https://github.com/rean0002) | rean0002@stud.ek.dk |

## Links

- Deployet website: https://carport.rebuilds.dk
- Demovideo: https://youtu.be/Qyw8NGtgmj8
- Kanban board: https://github.com/users/nastanazari1382/projects/5/views/1

### Demo-login

| Rolle | Email | Kodeord |
|---|---|---|
| Sælger | saelger@fog.dk | fog123 |
| Kunde | demo.kunde3@example.com | 12345678 |

## Det kan systemet

**Kunden kan**
- vælge bredde (240–600 cm) og længde (240–780 cm) og se en oversigt
- sende en forespørgsel med navn, email og telefon uden at logge ind
- få et ordrenummer på kvitteringen
- finde sit tilbud under "Mit tilbud" med ordrenummer og email
- acceptere og betale (simuleret) eller afvise tilbuddet
- oprette en konto ved betaling og se sine ordrer og styklisten under "Mine ordrer"

**Sælgeren kan**
- logge ind og se alle forespørgsler med de nyeste øverst
- åbne en forespørgsel og se kundens oplysninger, styklisten, indkøbspris, foreslået salgspris og dækningsgrad
- rette salgsprisen og sende tilbuddet til kunden

**Det har vi ikke nået**
- tegning af carporten (US-2)
- at sælgeren eller kunden kan rette målene (US-10 og US-11)
- redskabsrum (US-12)

## Teknologier

| Teknologi | Version |
|---|---|
| Java | 21 |
| Javalin | 6.3.0 |
| Thymeleaf | 3.1.2 |
| PostgreSQL | 16 |
| PostgreSQL JDBC-driver | 42.7.4 |
| HikariCP | 5.1.0 |
| jBCrypt | 0.4 |
| JUnit | 5.10.2 |
| Maven (maven-shade-plugin) | 3.6.0 |
| Docker, Docker Compose og Caddy | på serveren |

## Projektets opbygning

```
src/main/java
├── controllers   tager imod requests og vælger, hvilken side der vises
├── services      forretningslogik, fx CarportCalculator, PriceCalculator og validering
├── persistence   mappers og ConnectionPool – det eneste lag, der taler med databasen
├── entities      objekter som Order, Customer og OrderLine
├── exceptions    DatabaseException, OrderException og CarportException
└── Main          starter Javalin og opretter ConnectionPool

src/main/resources
├── templates     Thymeleaf-sider (HTML)
└── public        CSS og billeder

src/test/java     unit tests og integrationstests af mapperne

docs
├── database      create.sql og data.sql
└── diagrams      domænemodel, aktivitetsdiagrammer og klassediagrammer
```

## Dokumentation

| Hvad | Hvor |
|---|---|
| Domænemodel | `docs/diagrams/domainmodels` |
| Aktivitetsdiagrammer (AS-IS og TO-BE) | `docs/diagrams/activitydiagrams` |
| Klassediagrammer | `docs/diagrams/classdiagrams` |
| Database (tabeller og testdata) | `docs/database/create.sql` og `docs/database/data.sql` |
| User stories og Kanban | [GitHub Projects](https://github.com/users/nastanazari1382/projects/5/views/1) |

## Kør projektet lokalt

1. Start en PostgreSQL 16-database, fx i Docker:
   ```
   docker run --name carport-db -e POSTGRES_PASSWORD=postgres -p 5432:5432 -d postgres:16
   ```
2. Opret en database i pgAdmin med det navn, der står i `Main.java`.
3. Åbn Query Tool, og kør først `docs/database/create.sql` og derefter `docs/database/data.sql` (F5). Scriptene opretter tabellerne og materialerne med priser.
4. Tjek brugernavn og kode til databasen i `Main.java` (standard: `postgres` / `postgres`).
5. Kør `Main`, og åbn http://localhost:7070

## Deploy

Systemet kører i Docker på en droplet hos DigitalOcean. Caddy giver HTTPS. På serveren bliver login til databasen læst fra miljøvariablerne `DEPLOYED`, `JDBC_USER`, `JDBC_PASSWORD`, `JDBC_CONNECTION_STRING` og `JDBC_DB`, så kodeordet ikke står i koden.

Sådan deployer vi en ny version:
1. Hent den nyeste kode: `git checkout main` og `git pull`
2. Byg jar-filen med `mvn clean package` (Docker skal køre). Den ligger i `target/app.jar`
3. Kopiér den til serveren: `scp target/app.jar root@<server-ip>:/home/jetty/deployment/carport/app.jar`
4. Log ind på serveren med `ssh root@<server-ip>`
5. Genstart appen: `cd /home/jetty/deployment && docker compose up -d --build carport`

## Arbejdsgang

- Vi har arbejdet efter Kanban i GitHub Projects med user stories, estimater (S/M/L) og acceptkriterier.
- Hver user story har fået sin egen branch med en sub-branch til frontend og en til backend, fx `feature/US-1-vaelg-maal`.
- Dokumentation er lavet på egne `docs/...`-branches.
- Vi pusher aldrig direkte til `main`. Alt kommer ind via en pull request, som det andet gruppemedlem har godkendt.
- Vi har holdt et dagligt tjek-ind møde på max 15 minutter.
