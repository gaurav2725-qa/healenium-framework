# Healenium Selenium Framework

This project demonstrates Selenium locator healing through a local Healenium
proxy, Selenium Grid, and two versions of a sample login page.

## Description and workflow

**Description:** A Selenium demonstration of Healenium locator healing through a local proxy, Selenium Grid,
PostgreSQL-backed service, and two versions of a sample login page.

**Workflow:**
1. Serve `login.html`, start the Compose services, and run the baseline test to
   register the original locators.
2. Select `login_v2.html`, whose element IDs have changed, and run the same Selenium test
   again.
3. The proxy attempts to recover the changed locators; inspect the test result and Healenium
   logs to verify healing.

**Run and validate:** Use `mvn clean test` for the baseline. For the changed page, set
   `$env:HEALENIUM_PAGE_URL` to `http://host.docker.internal:9000/login_v2.html` and run `mvn test`.

## Requirements

- Java 25 and Maven
- Docker Desktop with the Docker Engine running
- Python 3 for the local static web server

## Start the sample page and services

In the project directory, create a local `.env` file and set a unique local
PostgreSQL password. Keep `.env` private; it is ignored by Git.

```powershell
Copy-Item .env.example .env
notepad .env
```

In one terminal, serve the sample pages to the Selenium browser container:

```powershell
python -m http.server 9000 --bind 0.0.0.0 --directory site
```

In another terminal, start Healenium and Selenium Grid:

```powershell
docker compose --env-file .env up -d
docker compose ps
```

Wait until the Selenium Grid and Healenium services are ready before running
the tests.

The GitHub Actions integration workflow starts a fresh PostgreSQL-backed
service stack with a temporary CI-only password. It does not use or alter your
local PostgreSQL data or credentials.

## Run the baseline and healing demonstration

First run against the original page to register the original locators:

```powershell
mvn clean test
```

Then run the same locators against the page whose element IDs have changed.
Healenium should recover the username, password, and login button locators:

```powershell
$env:HEALENIUM_PAGE_URL = "http://host.docker.internal:9000/login_v2.html"
mvn test
Remove-Item Env:HEALENIUM_PAGE_URL
```

The test defaults to `login.html`. `HEALENIUM_PAGE_URL` selects another served
page without editing source code.

## Stop services

```powershell
docker compose down
```

## Verified local runtime

The local runtime was exercised with Docker Desktop, PostgreSQL 15.5,
Healenium backend 3.5.1, the Healenium proxy, Selenium Grid, and its Chrome
node. The baseline run against `login.html` passed (1 test). The follow-up run
against `login_v2.html` also passed (1 test). Proxy logs confirmed all three
changed username, password, and login-button locators healed; the database
recorded three selector and three healing entries. These historical runs used
the commands above and Java 17; GitHub Actions validates the current Java 25
target against a fresh CI database.

The Compose PostgreSQL service initialized the `healenium` schema from
`db/sql/init.sql`. Only the Chrome node and the two local sample pages were
tested; Edge and Firefox were not validated.
