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
INSERT INTO contacts (name, email, phone_number, address) VALUES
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

Når der udgives en release på GitHub, bygger workflowet `.github/workflows/publish.yml` et image til API'et og et til frontend og pusher dem til GitHub Container Registry. Hvert image får to tags: release-versionen (fx `v1.0.0`) og `latest`.

| Image | Indhold |
|---|---|
| `ghcr.io/rwr92/contactbook-api` | Spring Boot API'et (JRE + jar) |
| `ghcr.io/rwr92/frontend` | Frontend serveret af nginx |

### Lav en release
1. Merge `dev` til `main` via pull request. CI skal være grøn.
2. Gå til **Releases → Draft a new release** på GitHub.
3. Opret et nyt tag på `main`, fx `v1.0.0`.
4. Klik **Generate release notes**, ret dem til, og klik **Publish release**.
5. `publish.yml` starter og pusher `contactbook-api:v1.0.0` og `frontend:v1.0.0`. Følg den under **Actions**.

Versioner følger `MAJOR.MINOR.PATCH`: ny funktionalitet hæver MINOR (`v1.1.0`), fejlrettelser hæver PATCH (`v1.1.1`).

### Hent et image
```
docker pull ghcr.io/rwr92/contactbook-api:v1.0.0
docker pull ghcr.io/rwr92/frontend:v1.0.0
```

Alle udgivne versioner kan ses under **Packages** på repoets forside.

## Deployment

Kører på enhver Linux-server med Docker. Intet bygges på serveren: den henter de images, CI har bygget for en release (se [Lav en release](#lav-en-release)).

### Krav til serveren
- Linux (amd64) med Docker Engine og Compose-plugin
- Mindst 2 GB RAM
- Port 80 og 443 åbne. Port 22 (SSH) kun for jer selv
- Et domænenavn, der peger på serverens offentlige IP (fx et DNS-label fra cloud-udbyderen)

### Opret serveren

Vælg én udbyder. Begge giver en Ubuntu-server, der opfylder kravene ovenfor.

#### Azure
1. **Create a resource → Virtual machine**
   - Image: Ubuntu Server 24.04 LTS
   - Size: B2s eller B1ms (2 GB RAM)
   - Authentication: SSH public key (ingen password)
   - Inbound ports: ingen her – de sættes i næste trin
2. **Networking → Network security group** på VM'en. Tilføj inbound-regler:
   - TCP 22: kun fra jeres egen IP
   - TCP 80 og 443: fra alle (Any)
3. **Public IP address → Configuration → DNS name label.** Skriv fx `kontaktbog-gruppe1`. Serveren får navnet `kontaktbog-gruppe1.<region>.cloudapp.azure.com`, som kan bruges som `DOMAIN` (Let's Encrypt udsteder certifikater til det).

Med *Azure for Students* betales serveren af studiekreditten.

#### Akamai Cloud (Linode)
1. **Create → Linode**
   - Region: en i Europa (fx Frankfurt eller Stockholm)
   - Image: Ubuntu 24.04 LTS
   - Plan: Shared CPU → Linode 2 GB (Nanode 1 GB er for lidt)
   - Tilføj jeres offentlige SSH-nøgle og et langt root-password
2. **Create → Firewall**, og tilknyt den til serveren:
   - Inbound default: Drop. Outbound default: Accept
   - TCP 22: kun fra jeres egen IP
   - TCP 80 og 443: fra alle
   - Brug ikke den færdige skabelon – den åbner SSH for alle
3. **Domæne:** Akamais automatiske navn (`x-x-x-x.ip.linodeusercontent.com`) kan ikke bruges pålideligt med Let's Encrypt. Brug DuckDNS (se nedenfor) eller jeres eget domæne.

### Fælles opsætning af serveren
Gælder uanset udbyder:
1. Log ind med SSH, opret en almindelig bruger med `sudo`, og kopiér jeres SSH-nøgle til den.
2. Log ind som den nye bruger **i et nyt vindue**, før I går videre, så I ikke låser jer ude.
3. Slå root-login og password-login fra i `/etc/ssh/sshd_config` (`PermitRootLogin no`, `PasswordAuthentication no`) og genstart SSH.
4. Installer Docker efter Dockers vejledning *Install Docker Engine on Ubuntu → apt repository*, og tilføj brugeren til gruppen `docker`.
5. Tjek med `docker compose version`.

### Domæne med DuckDNS (gratis)
Til udbydere uden et brugbart automatisk navn, eller hvis I vil have samme navn på tværs af servere.
1. Log ind på [duckdns.org](https://www.duckdns.org) med fx GitHub.
2. Opret et underdomæne, fx `kontaktbog-gruppe1`.
3. Indsæt serverens offentlige IPv4-adresse, og klik **update ip**.
4. Sæt `DOMAIN=kontaktbog-gruppe1.duckdns.org` i `.env`.

Tjek at navnet peger på serveren, før I starter Caddy: `ping kontaktbog-gruppe1.duckdns.org` skal svare fra serverens IP. Ellers kan Caddy ikke få et certifikat.

### Uden domæne (kun til test)
Sæt `DOMAIN=:80` i `.env`. Caddy lytter så kun på HTTP, og siden åbnes på `http://<serverens-ip>`.

- Ingen HTTPS: alt, også data i formularer, sendes ukrypteret
- Port 443 bruges ikke
- Brug det kun til en hurtig test af, at deployment virker – ikke til kunden

### Første deploy
Kopiér `compose.prod.yml`, `Caddyfile.prod` og `.env.example` til serveren, og lav `.env` med nye, stærke passwords, `DOMAIN` og `APP_VERSION`. Derefter:
```
docker compose -f compose.prod.yml pull
docker compose -f compose.prod.yml up -d
```
Caddy henter selv et HTTPS-certifikat til `DOMAIN`.

### Opdatér til en ny version
Ret `APP_VERSION` i `.env`, og kør de samme to kommandoer. Rollback: sæt `APP_VERSION` tilbage til den tidligere version.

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

**Caddy får ikke et HTTPS-certifikat (siden svarer ikke på https)**
Se Caddys log på serveren:
```
docker compose -f compose.prod.yml logs caddy
```
Tjek at `DOMAIN` i `.env` peger på serverens IP (`ping <domæne>`), og at port 80 og 443 er åbne i firewallen. Let's Encrypt skal kunne nå serveren på port 80 for at udstede certifikatet.

**`pull` fejler med `unauthorized` eller `not found` på serveren**
Tjek at `APP_VERSION` i `.env` findes som release (fx `v1.0.0`, med `v`), og at pakkerne på GHCR er Public.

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