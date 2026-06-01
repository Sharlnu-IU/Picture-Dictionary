# Picture Dictionary - Infrastructure Deployment Guide

This folder contains all the infrastructure and deployment files needed to run the Picture Dictionary application on Kubernetes (Minikube).

## 📁 Folder Contents

### Deployment Scripts
- **`deploy-minikube.ps1`** - Automated deployment script that builds all services and deploys to Minikube
- **`access-services.ps1`** - Helper script to access services via port forwarding or minikube service
- **`cleanup-k8s.ps1`** - Cleanup script to remove all Kubernetes resources

### k8s/ Directory
Contains Kubernetes manifest files for infrastructure components:
- **`postgresql-deployment.yaml`** - PostgreSQL database deployment with PVC
- **`postgresql-service.yaml`** - PostgreSQL ClusterIP service
- **`postgresql-configmap.yaml`** - Database initialization script (creates 4 databases)
- **`rabbitmq-deployment.yaml`** - RabbitMQ message broker deployment
- **`rabbitmq-service.yaml`** - RabbitMQ service (AMQP + Management UI)
- **`media-pvc.yaml`** - PersistentVolumeClaim for media file storage (10GB)

---

## 🚀 Quick Start - Full Deployment

### Prerequisites
- **Minikube** installed and running
- **kubectl** configured
- **Docker** installed
- **Java 21** (for building backend services)
- **Node.js 20+** and npm (for building frontend)
- **PowerShell** (Windows)

### Step 1: Start Minikube
```powershell
minikube start
```

### Step 2: Run Automated Deployment
```powershell
.\deploy-minikube.ps1
```

This script will:
1. Set Docker environment to use Minikube's daemon
2. Build all 6 backend services (Gradle builds)
3. Build Docker images for all services
4. Build the Angular frontend
5. Deploy infrastructure (PostgreSQL, RabbitMQ, PVCs)
6. Deploy all microservices
7. Deploy the frontend (UIService)
8. Copy media files to persistent storage

**Deployment time:** ~10-15 minutes

### Step 3: Access the Application

Run the access script to get connection instructions:
```powershell
.\access-services.ps1
```

**Option 1 (Recommended): Port Forwarding**

The script will open two new PowerShell windows:
- EdgeService on `http://localhost:8080`
- UIService on `http://localhost:4200`

Open your browser to `http://localhost:4200`

**Option 2: Minikube Service**

Get service URLs:
```powershell
minikube service edgeservice --url  # Get backend URL
minikube service uiservice --url    # Get frontend URL
```

**Important:** Update `UIService/src/environments/environment.ts` with the EdgeService URL before using the app.

---

## 🛠️ Manual Deployment (Step-by-Step)

### 1. Set Docker Environment
```powershell
minikube -p minikube docker-env --shell powershell | Invoke-Expression
```

### 2. Build Backend Services
For each service (ConfigService, AdminService, VocabService, MediaService, EdgeService, AnalyticsService):
```powershell
cd <ServiceDirectory>
.\gradlew.bat clean build -x test
docker build -t <servicename>:latest .
cd ..
```

### 3. Build Frontend
```powershell
cd UIService
npm install
npm run build
docker build -t uiservice:latest .
cd ..
```

### 4. Deploy Infrastructure
```powershell
kubectl apply -f k8s/postgresql-configmap.yaml
kubectl apply -f k8s/postgresql-deployment.yaml
kubectl apply -f k8s/postgresql-service.yaml
kubectl apply -f k8s/rabbitmq-deployment.yaml
kubectl apply -f k8s/rabbitmq-service.yaml
kubectl apply -f k8s/media-pvc.yaml
```

Wait for PostgreSQL to be ready:
```powershell
kubectl wait --for=condition=ready pod -l app=postgresql --timeout=120s
```

### 5. Deploy ConfigService First
```powershell
kubectl apply -f ConfigService/k8s/
kubectl wait --for=condition=ready pod -l app=configservice --timeout=120s
```

### 6. Deploy Backend Services
```powershell
kubectl apply -f AdminService/k8s/
kubectl apply -f VocabService/k8s/
kubectl apply -f MediaService/k8s/
kubectl apply -f AnalyticsService/k8s/
kubectl apply -f EdgeService/k8s/
```

### 7. Deploy Frontend
```powershell
kubectl apply -f UIService/k8s/
```

### 8. Wait for All Pods to be Ready
```powershell
kubectl get pods -w
```

All pods should show `1/1 READY` and `Running` status.

---

## 📊 Verify Deployment

### Check All Pods
```powershell
kubectl get pods
```

Expected output (all Running):
```
NAME                                    READY   STATUS    RESTARTS   AGE
adminservice-deployment-xxx             1/1     Running   0          2m
analyticsservice-deployment-xxx         1/1     Running   0          2m
configservice-deployment-xxx            1/1     Running   0          5m
edgeservice-deployment-xxx              1/1     Running   0          2m
mediaservice-deployment-xxx             1/1     Running   0          2m
postgresql-xxx                          1/1     Running   0          6m
rabbitmq-xxx                            1/1     Running   0          6m
uiservice-deployment-xxx                1/1     Running   0          1m
vocabservice-deployment-xxx             1/1     Running   0          2m
```

### Check All Services
```powershell
kubectl get services
```

Expected output:
```
NAME              TYPE        CLUSTER-IP      EXTERNAL-IP   PORT(S)
adminservice      ClusterIP   10.x.x.x        <none>        8083/TCP
analyticsservice  ClusterIP   10.x.x.x        <none>        8084/TCP
configservice     ClusterIP   10.x.x.x        <none>        8888/TCP
edgeservice       NodePort    10.x.x.x        <none>        8080:xxxxx/TCP
mediaservice      ClusterIP   10.x.x.x        <none>        8082/TCP
postgresql        ClusterIP   10.x.x.x        <none>        5432/TCP
rabbitmq          ClusterIP   10.x.x.x        <none>        5672/TCP, 15672/TCP
uiservice         NodePort    10.x.x.x        <none>        80:xxxxx/TCP
vocabservice      ClusterIP   10.x.x.x        <none>        8081/TCP
```

### Check Logs
```powershell
# Check specific service logs
kubectl logs -l app=vocabservice --tail=50

# Check EdgeService logs
kubectl logs -l app=edgeservice --tail=50

# Check PostgreSQL logs
kubectl logs -l app=postgresql --tail=50
```

---

## 🔧 Troubleshooting

### Pod Not Starting
```powershell
# Describe pod to see errors
kubectl describe pod <pod-name>

# Check events
kubectl get events --sort-by=.metadata.creationTimestamp
```

### Database Connection Issues
```powershell
# Check PostgreSQL is running
kubectl get pods -l app=postgresql

# Check if databases were created
kubectl exec -it $(kubectl get pod -l app=postgresql -o jsonpath='{.items[0].metadata.name}') -- psql -U postgres -c '\l'

# Should show: admindb, vocabdb, mediadb, analyticsdb
```

### RabbitMQ Issues
```powershell
# Check RabbitMQ is running
kubectl get pods -l app=rabbitmq

# Access RabbitMQ Management UI (port forward)
kubectl port-forward svc/rabbitmq 15672:15672

# Open http://localhost:15672 (admin/admin)
```

### Service Can't Connect to ConfigService
```powershell
# Ensure ConfigService is running first
kubectl get pods -l app=configservice

# Check ConfigService logs
kubectl logs -l app=configservice
```

### Image Pull Errors
Ensure you're using Minikube's Docker daemon:
```powershell
minikube -p minikube docker-env --shell powershell | Invoke-Expression
```

Then rebuild the failing service image.

### Port Already in Use (Port Forwarding)
```powershell
# Find process using port 8080 or 4200
netstat -ano | findstr :8080
netstat -ano | findstr :4200

# Kill the process
taskkill /PID <process-id> /F
```

---

## 🧹 Cleanup

### Remove All Deployments (Keep Infrastructure)
```powershell
kubectl delete deployment adminservice-deployment
kubectl delete deployment vocabservice-deployment
kubectl delete deployment mediaservice-deployment
kubectl delete deployment analyticsservice-deployment
kubectl delete deployment edgeservice-deployment
kubectl delete deployment uiservice-deployment
kubectl delete deployment configservice-deployment
```

### Full Cleanup (Everything)
```powershell
.\cleanup-k8s.ps1
```

This removes:
- All deployments
- All services
- All ConfigMaps
- All PersistentVolumeClaims
- All data (databases, media files)

### Stop Minikube
```powershell
minikube stop
```

### Delete Minikube Cluster
```powershell
minikube delete
```

---

## 📋 Database Initialization

The `postgresql-configmap.yaml` contains the initialization script that creates:
1. **admindb** - Admin credentials and authentication
2. **vocabdb** - Categories, topics, vocabulary, translations, labels
3. **mediadb** - Image and audio file metadata
4. **analyticsdb** - View count tracking for categories and topics

Each service connects to its respective database on startup.

---

## 🔐 Default Credentials

**PostgreSQL:**
- Username: `postgres`
- Password: `postgres`

**RabbitMQ:**
- Username: `admin`
- Password: `admin`
- Management UI: Port 15672

**Admin User (Application):**
- Username: `admin`
- Password: (hashed with BCrypt in `AdminService/src/main/resources/data.sql`)


---

## ⚠️ Important Notes

1. **Minikube URLs Change:** Every time you restart Minikube, NodePort URLs change. Always run `minikube service <service-name> --url` to get the current URL.

2. **Frontend Configuration:** If using minikube service (not port forwarding), you must update `UIService/src/environments/environment.ts` with the EdgeService URL before deployment.

3. **Build Order Matters:** ConfigService must be deployed and ready before other services, as they depend on it for configuration.

5. **Image Pull Policy:** All deployments use `imagePullPolicy: Never` because images are built locally in Minikube's Docker daemon.

---

## 🆘 Getting Help

If you encounter issues:
1. Check pod status: `kubectl get pods`
2. Check pod logs: `kubectl logs <pod-name>`
3. Describe pod: `kubectl describe pod <pod-name>`
4. Check events: `kubectl get events --sort-by=.metadata.creationTimestamp`
5. Review service logs for specific errors

For persistent issues, try:
```powershell
.\cleanup-k8s.ps1
.\deploy-minikube.ps1
```

---