# Eksamens-3.semester-Kontaktbog

## Run it

Første gang: `cp .env.example .env` og udfyld passwords i `.env`.

### Start database, frontend og proxy

```
docker compose -f compose.dev.yml up -d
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