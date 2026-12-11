# Eksamens-3.semester-Kontaktbog

**Teknologier:** Spring Boot 4 (REST API, Spring Data JPA) med MySQL, en frontend i HTML, CSS og JavaScript,
Docker Compose og GitHub Actions til CI og publicering af images.

## Run it

Første gang: `cp .env.example .env` og udfyld passwords i `.env`.

### Start database, frontend og proxy

```
docker compose -f compose.dev.yml up -d
```

Kør denne SQL efter at have forbundet til databasen gennem din IDE's database-funktion:
```sql
INSERT INTO contact (name, email, phone_number, address) VALUES
    ('Anna Jensen', 'anna@eksempel.dk', '20112233', 'Nørregade 12, 8000 Aarhus C'),
    ('Bo Nielsen', 'bo@eksempel.dk', '31445566', NULL),
    ('Camilla Holm', 'camilla@eksempel.dk', NULL, NULL);
```

### Start backend

Kør `ContactBookApplication` i IDE.

### Åbn

http://localhost:8088

Ændringer i `frontend/src` ses med det samme efter genindlæsning.

### Tests

```
cd contactbook-api
./mvnw verify
```

### Stop

```
docker compose -f compose.dev.yml stop
```

## Docker-images (GHCR)

Når der merges til `main`, bygger workflowet `.github/workflows/publish.yml` et image til API'et og et til frontend
og pusher dem til GitHub Container Registry. Hvert image får to tags: `latest` og commit-SHA'en.

| Image | Indhold |
|---|---|
| `ghcr.io/rwr92/contactbook-api` | Spring Boot API'et (JRE + jar) |
| `ghcr.io/rwr92/frontend` | Frontend serveret af nginx |

Hent dem med:

```
docker pull ghcr.io/rwr92/contactbook-api:latest
docker pull ghcr.io/rwr92/frontend:latest
```

Workflowet kan også startes manuelt under Actions → Publish Docker images → Run workflow.

## Fejlfinding

**Port er optaget (`port is already allocated`)**
Et andet projekt bruger samme porte. Find det med `docker ps`, og stop det. Kør derefter:
```
docker compose -f compose.dev.yml down
docker compose -f compose.dev.yml up -d
```

**Backend kan ikke forbinde til databasen (`Access denied`, `Connection refused`)**
Tjek at `db` kører med `docker compose -f compose.dev.yml ps`, og at login i `.env` er korrekt. Har du ændret `.env` efter første start, så nulstil databasen med `down -v` og `up -d`.

**Siden viser en fejl om API'et (HTTP 502)**

Spring Boot kører ikke. Start `ContactBookApplication` i IntelliJ.

**JavaScript-fejl i browseren**
Åbn F12 → Console og Network. En forkert import-sti giver en fejl om "MIME type".

**Ændringer vises ikke**
Tryk Ctrl+Shift+R. Java-ændringer kræver genstart af Spring Boot.

**CI fejler uden kodeændringer**
Kør jobbet igen under Actions → Re-run failed jobs.

## Profilbilleder i programmet
En kontakt kan have ét profilbillede (JPG eller PNG, højst 2 MB).

Billeder gemmes på disken og databasen gemmer kun filnavnet (`Contact.photoFileName`).
Løsningen er bygget ud fra Springs guide [Uploading Files](https://spring.io/guides/gs/uploading-files).

- Filen får et navn ud fra kontaktens id og tidspunktet, fx `5-1733829.jpg`.
  Brugerens eget filnavn bruges aldrig.
- Et nyt billede erstatter det gamle, og det gamle slettes fra disken.
- Når en kontakt slettes, slettes billedfilen også.

### Hvor billeder gemmes
`storage.location` i `application.properties` definerer lokationen hvor filerne gemmes. Som standard bruges 'uploads' mappen.

| Kørsel | Placering |
|---|---|
| Spring Boot (`compose.dev.yml`) | `uploads/` i den mappe, appen startes fra |
| Alt i Docker (`compose.full.yml`) | Docker-volumet `uploads`, monteret på `/app/uploads` |
| Tests | `target/test-uploads` |

### Start forfra

Slet mappen `uploads/` lokalt.

Gennem Docker: `docker compose -f compose.full.yml down -v`. location

Dette sletter også databasen.