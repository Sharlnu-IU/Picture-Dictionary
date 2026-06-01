Picture Dictionary (root repository)

Small microservices project: Java 21 + Spring Boot backend services, Angular 21 frontend, PostgreSQL and RabbitMQ. This README is a concise entrypoint — detailed deployment and run instructions live in `Infrastructure/README.md`.

Contents
- EdgeService/ — Spring Cloud Gateway (routes: /vocab/**, /media/**, /admin/**, /analytics/**)
- VocabService/ — vocabulary, topics, labels, translations (port 8081)
- MediaService/ — image and audio upload + serving (port 8082)
- AdminService/ — admin/login (port 8083)
- AnalyticsService/ — view/usage analytics (port 8084)
- ConfigService/ — Spring Cloud Config repo used by services
- UIService/ — Angular frontend (port 4200)
- Infrastructure/ — Minikube deployment scripts & manifests
- docker-compose.yaml — quick local Postgres + RabbitMQ
- init-databases.sql — creates the four per-service databases

Quick start (local dev)
Prereqs: Java 21, Node.js 20+, Docker, Docker Compose, Gradle wrapper, npm

1. Start Postgres and RabbitMQ for local dev:

```
docker compose up -d
```

2. Run services locally from source (recommended order):

```
cd ConfigService
.\gradlew.bat bootRun

cd ../EdgeService
.\gradlew.bat bootRun

cd ../VocabService
.\gradlew.bat bootRun

# run MediaService, AdminService, AnalyticsService similarly
```

3. Start the Angular UI (dev server):

```
cd UIService
npm install
npm start
# open http://localhost:4200
```

Notes: the UI expects `apiUrl` in `UIService/src/environments/environment.ts` to point at the EdgeService (default `http://localhost:8080`).

Full deployment (Minikube)
See `Infrastructure/README.md` — automated `deploy-minikube.ps1` handles building images and deploying Kubernetes manifests. Use `access-services.ps1` to open services after deployment.


See the `.gitignore` at the repo root for full patterns.

Helpful links
- Repo root `.gitignore`: [.gitignore](.gitignore)
- Infrastructure guide: [Infrastructure/README.md](Infrastructure/README.md)
- Gateway config (routes): [ConfigService/src/main/resources/config-repo/edge-service.yaml](ConfigService/src/main/resources/config-repo/edge-service.yaml)
- Frontend API client: [UIService/src/app/services/edge-api.service.ts](UIService/src/app/services/edge-api.service.ts)

Developer notes (from my perspective)
- This repository is a multi-service Java + Angular application. I treat each service as its own Gradle project and prefer running services locally during iterative development to avoid rebuilding Docker images every change.
- Default ports the services expect when running locally:
	- EdgeService (gateway): 8080
	- VocabService: 8081
	- MediaService: 8082
	- AdminService: 8083
	- AnalyticsService: 8084
	- UIService (Angular dev server): 4200

Development checklist (how I work locally)
1. Start the supporting infra (Postgres + RabbitMQ) with docker-compose:

```powershell
docker compose up -d
```

2. Start services in this order for a reliable local run:

```powershell
cd ConfigService
.\gradlew.bat bootRun

cd ../EdgeService
.\gradlew.bat bootRun

cd ../VocabService
.\gradlew.bat bootRun

# then MediaService, AdminService, AnalyticsService in their folders
```

3. Start the UI in development mode (hot reload):

```powershell
cd UIService
npm install
npm start
# open http://localhost:4200
```

Notes and troubleshooting tips
- If a backend can't find configuration, check that `ConfigService` is running (services fetch config from it). Logs for gateway routing are in the EdgeService logs.
- If images/audio don't load, `MediaService` writes to the local filesystem using `app.media.storage-path` configuration. In containerized runs, ensure a PVC or host mount is available.
- When running under Minikube, remember to set the Docker environment to Minikube's daemon before building images:

```powershell
minikube -p minikube docker-env --shell powershell | Invoke-Expression
```

- Use `minikube service <service> --url` to discover runtime URLs (NodePort URLs change between sessions).

Where to look in the codebase
- `VocabService/src/main/resources/schema.sql` and `data.sql` contain the database schema and seed data for the vocabulary domain.
- `MediaService/src/main/java/.../controller/ImageController.java` and `AudioController.java` implement file uploads and serving.
- `ConfigService/src/main/resources/config-repo/` holds the gateway route definitions used by `EdgeService`.
- `UIService/src/app/services/edge-api.service.ts` is the single Angular service that calls the gateway endpoints.