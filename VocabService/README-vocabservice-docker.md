# How to Run VocabService Locally with Docker

## 1. Start PostgreSQL for VocabService
```
docker run -d --name vocab-postgres \
  -e POSTGRES_DB=vocabdb \
  -e POSTGRES_USER=vocabuser \
  -e POSTGRES_PASSWORD=vocabpassword \
  -p 5433:5432 \
  postgres:latest
```

## 2. Build the VocabService Docker Image
```
./gradlew build -x test
docker build -t vocabservice:latest .
```

## 3. Run the VocabService Container
```
docker run -d --name vocabservice \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5433/vocabdb \
  -e SPRING_DATASOURCE_USERNAME=vocabuser \
  -e SPRING_DATASOURCE_PASSWORD=vocabpassword \
  -p 8081:8081 \
  vocabservice:latest
```

## 4. Test VocabService Endpoints
- Service base URL: `http://localhost:8081/api/`

### Categories/Topics Endpoints
- `GET /api/topics` — Get all topics
- `GET /api/topics/{id}` — Get topic by ID
- `GET /api/topics/category/{categoryId}` — Get all topics in a specific category

### Example Requests
- Get all topics:
  ```sh
  curl http://localhost:8081/api/topics
  ```
- Get topic by ID (e.g., 1):
  ```sh
  curl http://localhost:8081/api/topics/1
  ```
- Get topics by category (e.g., categoryId=2):
  ```sh
  curl http://localhost:8081/api/topics/category/2
  ```

---
You do NOT need MediaService running to use these endpoints.
