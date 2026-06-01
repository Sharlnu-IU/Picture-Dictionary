# How to Run MediaService Locally with Docker

## 1. Start PostgreSQL for MediaService
```
docker run -d --name media-postgres \
  -e POSTGRES_DB=mediadb \
  -e POSTGRES_USER=mediauser \
  -e POSTGRES_PASSWORD=mediapassword \
  -p 5434:5432 \
  postgres:latest
```

## 2. Build the MediaService Docker Image
```
./gradlew build -x test
docker build -t mediaservice:latest .
```

## 3. Run the MediaService Container
```
docker run -d --name mediaservice \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5434/mediadb \
  -e SPRING_DATASOURCE_USERNAME=mediauser \
  -e SPRING_DATASOURCE_PASSWORD=mediapassword \
  -p 8082:8082 \
  mediaservice:latest
```

## 4. Test MediaService Endpoints
- Service base URL: `http://localhost:8082/api/`

### Example Requests
- Get all media (replace with actual endpoint):
  ```sh
  curl http://localhost:8082/api/media
  ```
- Get media by ID (replace with actual endpoint):
  ```sh
  curl http://localhost:8082/api/media/1
  ```

---
You do NOT need VocabService running to use these endpoints.
