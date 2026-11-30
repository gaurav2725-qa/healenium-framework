# Healenium Selenium Framework

This project demonstrates Selenium locator healing through a local Healenium
proxy, Selenium Grid, and two versions of a sample login page.

## Requirements

- Java 17 and Maven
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

The current environment has Docker CLI but no running Docker Engine, so the
container-backed healing flow has not been executed here.
