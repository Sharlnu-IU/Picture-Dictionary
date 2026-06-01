# Access Services Script for Docker Driver on Windows
# This script helps you access the services properly

Write-Host "========================================"
Write-Host "Picture Dictionary - Service Access"
Write-Host "========================================"
Write-Host ""

Write-Host "You have 2 options to access your services:" -ForegroundColor Cyan
Write-Host ""

Write-Host "OPTION 1: Use Port Forwarding (Recommended)" -ForegroundColor Green
Write-Host "==========================================="
Write-Host "Run these commands in SEPARATE PowerShell terminals:"
Write-Host ""
Write-Host "Terminal 1 - EdgeService (Backend):" -ForegroundColor Yellow
Write-Host "  kubectl port-forward service/edgeservice 8080:8080" -ForegroundColor White
Write-Host "  Then access at: http://localhost:8080" -ForegroundColor Cyan
Write-Host ""
Write-Host "Terminal 2 - UIService (Frontend):" -ForegroundColor Yellow
Write-Host "  kubectl port-forward service/uiservice 4200:80" -ForegroundColor White
Write-Host "  Then access at: http://localhost:4200" -ForegroundColor Cyan
Write-Host ""
Write-Host "After starting both port-forwards:" -ForegroundColor Green
Write-Host "1. Update UIService/src/environments/environment.ts:" -ForegroundColor White
Write-Host "   apiUrl: 'http://localhost:8080'" -ForegroundColor White
Write-Host "2. Run: .\redeploy-ui.ps1" -ForegroundColor White
Write-Host "3. Access app at: http://localhost:4200" -ForegroundColor Cyan
Write-Host ""

Write-Host "OPTION 2: Use Minikube Service (Requires Terminal Open)" -ForegroundColor Yellow
Write-Host "======================================================="
Write-Host "Run these commands in SEPARATE PowerShell terminals:"
Write-Host ""
Write-Host "Terminal 1:" -ForegroundColor Yellow
Write-Host "  minikube service edgeservice" -ForegroundColor White
Write-Host ""
Write-Host "Terminal 2:" -ForegroundColor Yellow
Write-Host "  minikube service uiservice" -ForegroundColor White
Write-Host ""
Write-Host "This will show URLs like http://127.0.0.1:XXXXX" -ForegroundColor White
Write-Host "Keep both terminals open while using the app!" -ForegroundColor Red
Write-Host ""

Write-Host "========================================"
Write-Host "Current Service Status:" -ForegroundColor Cyan
Write-Host "========================================"
kubectl get services

Write-Host ""
Write-Host "Which option would you like instructions for?" -ForegroundColor Green
Write-Host "[1] Port Forwarding (Recommended - Easiest)"
Write-Host "[2] Minikube Service"
Write-Host "[3] Show both"
Write-Host ""

$choice = Read-Host "Enter choice (1, 2, or 3)"

if ($choice -eq "1" -or $choice -eq "3") {
    Write-Host ""
    Write-Host "========================================"
    Write-Host "Starting Port Forwarding..." -ForegroundColor Green
    Write-Host "========================================"
    Write-Host ""
    Write-Host "Opening EdgeService on localhost:8080 in new window..."
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "Write-Host 'EdgeService Port Forward - Keep this window open!' -ForegroundColor Green; kubectl port-forward service/edgeservice 8080:8080"
    
    Start-Sleep -Seconds 2
    
    Write-Host "Opening UIService on localhost:4200 in new window..."
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "Write-Host 'UIService Port Forward - Keep this window open!' -ForegroundColor Green; kubectl port-forward service/uiservice 4200:80"
    
    Write-Host ""
    Write-Host "✓ Port forwards started in new windows!" -ForegroundColor Green
    Write-Host ""
    Write-Host "Next steps:" -ForegroundColor Yellow
    Write-Host "1. Update environment.ts with: apiUrl: 'http://localhost:8080'"
    Write-Host "2. Run: .\redeploy-ui.ps1"
    Write-Host "3. Open: http://localhost:4200"
}

if ($choice -eq "2" -or $choice -eq "3") {
    Write-Host ""
    Write-Host "========================================"
    Write-Host "Starting Minikube Services..." -ForegroundColor Yellow
    Write-Host "========================================"
    Write-Host ""
    Write-Host "Opening EdgeService in new window..."
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "Write-Host 'EdgeService - Keep this window open!' -ForegroundColor Yellow; minikube service edgeservice"
    
    Start-Sleep -Seconds 2
    
    Write-Host "Opening UIService in new window..."
    Start-Process powershell -ArgumentList "-NoExit", "-Command", "Write-Host 'UIService - Keep this window open!' -ForegroundColor Yellow; minikube service uiservice"
    
    Write-Host ""
    Write-Host "✓ Services started in new windows!" -ForegroundColor Green
    Write-Host "Check those windows for the URLs (http://127.0.0.1:XXXXX)"
}

Write-Host ""
Write-Host "========================================"
