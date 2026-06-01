# Clean up all Kubernetes resources

Write-Host "Cleaning up Kubernetes resources..." -ForegroundColor Yellow

# Delete all deployments
kubectl delete deployment --all

# Delete all services (except kubernetes default)
kubectl delete service -l '!component'

# Delete all ConfigMaps
kubectl delete configmap --all

# Delete all PVCs
kubectl delete pvc --all

# Delete all PVs (if any)
kubectl delete pv --all

Write-Host "Cleanup complete!" -ForegroundColor Green
Write-Host "You can now run deploy-minikube.ps1 for a fresh deployment"
