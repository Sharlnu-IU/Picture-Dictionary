# Build and Deploy to Minikube Script (PowerShell)
# This script automates the entire deployment process

$ErrorActionPreference = "Stop"

Write-Host "========================================"
Write-Host "Picture Dictionary - Minikube Deployment"
Write-Host "========================================"

# Check if minikube is running
try {
    minikube status | Out-Null
} catch {
    Write-Host "Error: Minikube is not running. Please start it with 'minikube start'" -ForegroundColor Red
    exit 1
}

# Set docker environment to use minikube's docker daemon
Write-Host ""
Write-Host "Setting Docker environment to Minikube..."
& minikube -p minikube docker-env --shell powershell | Invoke-Expression

# Build all backend services
Write-Host ""
Write-Host "========================================"
Write-Host "Building Backend Services..."
Write-Host "========================================"

$services = @("ConfigService", "AdminService", "VocabService", "MediaService", "EdgeService", "AnalyticsService")

foreach ($service in $services) {
    Write-Host ""
    Write-Host "Building $service..." -ForegroundColor Green
    Set-Location $service
    .\gradlew.bat clean build -x test
    
    $serviceLower = $service.ToLower()
    Write-Host "Building Docker image: ${serviceLower}:latest" -ForegroundColor Green
    docker build -t "${serviceLower}:latest" .
    Set-Location ..
}

# Build Frontend
Write-Host ""
Write-Host "========================================"
Write-Host "Building Frontend (UIService)..."
Write-Host "========================================"

Set-Location UIService

Write-Host "Note: You'll need to update the frontend environment after initial deployment" -ForegroundColor Yellow
Write-Host "Building with localhost configuration initially..."

npm install
npm run build

Write-Host "Building Docker image: uiservice:latest" -ForegroundColor Green
docker build -t uiservice:latest .
Set-Location ..

# Apply Kubernetes configurations
Write-Host ""
Write-Host "========================================"
Write-Host "Deploying to Kubernetes..."
Write-Host "========================================"

Write-Host ""
Write-Host "1. Creating shared infrastructure (PostgreSQL, RabbitMQ)..." -ForegroundColor Cyan
kubectl apply -f Infrastructure/k8s/postgresql-configmap.yaml
kubectl apply -f Infrastructure/k8s/postgresql-deployment.yaml
kubectl apply -f Infrastructure/k8s/postgresql-service.yaml
kubectl apply -f Infrastructure/k8s/rabbitmq-deployment.yaml
kubectl apply -f Infrastructure/k8s/rabbitmq-service.yaml
kubectl apply -f Infrastructure/k8s/media-pvc.yaml

Write-Host ""
Write-Host "Waiting for ConfigService to be ready..." -ForegroundColor Cyan
kubectl apply -f ConfigService/k8s/
kubectl wait --for=condition=ready pod -l app=configservice --timeout=120s

Write-Host ""
Write-Host "Waiting for PostgreSQL to be ready..." -ForegroundColor Cyan
kubectl wait --for=condition=ready pod -l app=postgresql --timeout=120s

Write-Host ""
Write-Host "Waiting for RabbitMQ to be ready..." -ForegroundColor Cyan
kubectl wait --for=condition=ready pod -l app=rabbitmq --timeout=120s

Write-Host ""
Write-Host "2. Deploying microservices..." -ForegroundColor Cyan
kubectl apply -f AdminService/k8s/
kubectl apply -f VocabService/k8s/
kubectl apply -f MediaService/k8s/
kubectl apply -f AnalyticsService/k8s/
kubectl apply -f EdgeService/k8s/

Write-Host ""
Write-Host "Waiting for services to be ready..." -ForegroundColor Cyan
Start-Sleep -Seconds 10

Write-Host ""
Write-Host "3. Deploying frontend..." -ForegroundColor Cyan
kubectl apply -f UIService/k8s/

Write-Host ""
Write-Host "4. Waiting for MediaService to be ready..." -ForegroundColor Cyan
kubectl rollout status deployment/mediaservice-deployment --timeout=180s
kubectl wait --for=condition=ready pod -l app=mediaservice --timeout=180s

Write-Host ""
Write-Host "5. Copying media files to persistent storage..." -ForegroundColor Cyan
$mediaPod = $null
for ($i = 0; $i -lt 3 -and [string]::IsNullOrEmpty($mediaPod); $i++) {
    $mediaPod = kubectl get pods -l app=mediaservice -o jsonpath="{.items[0].metadata.name}" 2>$null
    if (-not [string]::IsNullOrEmpty($mediaPod)) { break }
    Start-Sleep -Seconds 5
}

if ([string]::IsNullOrEmpty($mediaPod)) {
    Write-Host "Warning: MediaService pod not found; skipping media copy" -ForegroundColor Yellow
} else {
    kubectl wait --for=condition=ready pod $mediaPod --timeout=60s | Out-Null
    kubectl exec $mediaPod -- mkdir -p /app/media/images /app/media/audios/ar /app/media/audios/fa /app/media/audios/arabic /app/media/audios/persian

    function Copy-Folder($source, $dest) {
        $maxAttempts = 3
        for ($i = 1; $i -le $maxAttempts; $i++) {
            try {
                kubectl cp $source $dest | Out-Null
                return $true
            } catch {
                if ($i -eq $maxAttempts) {
                    Write-Host "  Warning: failed to copy $source after $maxAttempts attempts" -ForegroundColor Yellow
                    return $false
                }
                Start-Sleep -Seconds 2
            }
        }
    }

    $copiedImages   = Copy-Folder "MediaService/media/images/." "${mediaPod}:/app/media/images/"
    $copiedArabic   = Copy-Folder "MediaService/media/audios/arabic/." "${mediaPod}:/app/media/audios/arabic/"
    $copiedPersian  = Copy-Folder "MediaService/media/audios/persian/." "${mediaPod}:/app/media/audios/persian/"
    $copiedAr       = Copy-Folder "MediaService/media/audios/ar/." "${mediaPod}:/app/media/audios/ar/"
    $copiedFa       = Copy-Folder "MediaService/media/audios/fa/." "${mediaPod}:/app/media/audios/fa/"

    if ($copiedImages)  { Write-Host "  Copied 4 image files" -ForegroundColor Green } else { Write-Host "  Images copy incomplete" -ForegroundColor Yellow }
    if ($copiedArabic)  { Write-Host "  Copied arabic audio files" -ForegroundColor Green } else { Write-Host "  Arabic audio copy incomplete" -ForegroundColor Yellow }
    if ($copiedPersian) { Write-Host "  Copied persian audio files" -ForegroundColor Green } else { Write-Host "  Persian audio copy incomplete" -ForegroundColor Yellow }
    if ($copiedAr)      { Write-Host "  Copied ar audio files" -ForegroundColor Green } else { Write-Host "  ar audio copy incomplete" -ForegroundColor Yellow }
    if ($copiedFa)      { Write-Host "  Copied fa audio files" -ForegroundColor Green } else { Write-Host "  fa audio copy incomplete" -ForegroundColor Yellow }
}

Write-Host ""
Write-Host "========================================"
Write-Host "Deployment Complete!" -ForegroundColor Green
Write-Host "========================================"

Write-Host ""
Write-Host "⚠️  IMPORTANT: Docker Driver on Windows - Service Access" -ForegroundColor Yellow
Write-Host "========================================"
Write-Host "The services are deployed, but you need to access them properly." -ForegroundColor Yellow
Write-Host ""
Write-Host "RECOMMENDED: Use the access-services.ps1 helper script:" -ForegroundColor Green
Write-Host "  .\access-services.ps1" -ForegroundColor White
Write-Host ""
Write-Host "This will set up port forwarding so you can access:" -ForegroundColor Cyan
Write-Host "  - EdgeService at http://localhost:8080" -ForegroundColor White
Write-Host "  - UIService at http://localhost:4200" -ForegroundColor White
Write-Host ""
Write-Host "Alternative: Run these commands in SEPARATE terminals:" -ForegroundColor Yellow
Write-Host "  Terminal 1: minikube service edgeservice" -ForegroundColor White
Write-Host "  Terminal 2: minikube service uiservice" -ForegroundColor White
Write-Host ""
Write-Host "========================================"
Write-Host "NEXT STEPS:" -ForegroundColor Yellow
Write-Host "========================================"
Write-Host "1. Run the access script to expose services:"
Write-Host "   .\access-services.ps1" -ForegroundColor Cyan
Write-Host ""
Write-Host "2. Choose Option 1 (Port Forwarding - Recommended)"
Write-Host ""
Write-Host "3. Update UIService/src/environments/environment.ts:"
Write-Host "   apiUrl: 'http://localhost:8080'" -ForegroundColor White
Write-Host ""
Write-Host "4. Rebuild and redeploy UIService:"
Write-Host "   .\redeploy-ui.ps1" -ForegroundColor Cyan
Write-Host ""
Write-Host "5. Access your application at http://localhost:4200"
Write-Host ""
Write-Host "Useful commands:" -ForegroundColor Cyan
Write-Host "  View all pods: kubectl get pods"
Write-Host "  View all services: kubectl get services"
Write-Host "  View logs: kubectl logs <pod-name>"
Write-Host "  Check deployment status: .\check-status.ps1"
Write-Host "========================================"
