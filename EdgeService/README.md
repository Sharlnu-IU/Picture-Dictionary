# EdgeService Minikube Setup Guide

This guide explains how to run EdgeService and all backend services together in Minikube for local development and frontend integration.

## Prerequisites
- Docker
- Minikube
- kubectl
- Java 21 (for building services)

## Steps

### 1. Start Minikube
```sh
minikube start
```

### 2. Build Docker Images for All Services
For each service (EdgeService, VocabService, MediaService, AdminService, etc.):
```sh
cd <ServiceDirectory>
./gradlew build
minikube image build -t <service-name>:latest .
```
Or use Docker:
```sh
eval $(minikube docker-env)
docker build -t <service-name>:latest .
```

### 3. Deploy Services to Minikube
Apply Kubernetes manifests for each service:
```sh
kubectl apply -f k8s/
```
Do this for each service directory.

### 4. Check Pod Status
```sh
kubectl get pods
```
All pods should be `Running` and `Ready`.

### 5. Expose EdgeService for Local Access
```sh
minikube service edgeservice --url
```
Leave this terminal open. Note the URL (e.g., `http://127.0.0.1:54722`).

### 6. Test API Endpoints
Use curl or Postman:
```sh
curl <MINIKUBE_EDGE_URL>/vocab/api/topics
```

### 7. Frontend Integration
- Point the frontend (UIService) to the EdgeService URL from step 5.
- All API requests should use the EdgeService routes (e.g., `/vocab/...`, `/media/...`).

**Tip:** The frontend team should keep the EdgeService API base URL in a single config file or environment variable. This makes it easy to update the URL before each session or demo, since the port may change every time you run `minikube service edgeservice --url`.

**Postman Usage:**
- Use the provided Postman collection for API testing.
- Go to the Global Variables section in Postman and update the `EDGE_BASE_URL` variable to match the current EdgeService URL (from step 5).
- All requests in the collection will use this variable, so you only need to update it once per session.

### 8. Troubleshooting
- If NodePort is not accessible, always use `minikube service edgeservice --url` for a local proxy URL.
- On macOS (and some setups), direct NodePort access (e.g., `localhost:31328`) may not work. Use the URL from `minikube service edgeservice --url` or run:
  ```sh
  minikube tunnel
  ```
  This command creates a network tunnel so NodePort and LoadBalancer services are accessible from your host. Leave the tunnel terminal open while testing.
- If pods are not running, check logs:
  ```sh
  kubectl logs <pod-name>
  ```
- If you change code/config, rebuild the image and redeploy the service.
- Always update the Postman `EDGE_BASE_URL` global variable to match the current EdgeService URL before testing.

---

For more details, see individual service README files.
