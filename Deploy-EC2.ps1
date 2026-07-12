param (
    [Parameter(Mandatory=$true)]
    [string]$Ec2User,
    
    [Parameter(Mandatory=$true)]
    [string]$Ec2Ip,
    
    [Parameter(Mandatory=$true)]
    [string]$PemKeyPath
)

Write-Host "Starting EC2 Deployment Prep..." -ForegroundColor Cyan

# 1. Build Backend
Write-Host "Building Spring Boot Backend..." -ForegroundColor Yellow
Set-Location -Path "backend"
..\apache-maven-3.9.6\bin\mvn clean package -DskipTests
if ($LASTEXITCODE -ne 0) {
    Write-Error "Backend build failed."
    exit 1
}
Set-Location -Path ".."

# 2. Build Frontend
Write-Host "Building React Frontend..." -ForegroundColor Yellow
Set-Location -Path "frontend"
npm install
npm run build
if ($LASTEXITCODE -ne 0) {
    Write-Error "Frontend build failed."
    exit 1
}
Set-Location -Path ".."

# 3. Transfer Files
Write-Host "Transferring files to EC2..." -ForegroundColor Yellow
$scpArgs = @("-i", $PemKeyPath, "backend\target\workflow-0.0.1-SNAPSHOT.jar", "$Ec2User@${Ec2Ip}:/home/ubuntu/")
scp @scpArgs

$scpArgs2 = @("-i", $PemKeyPath, "-r", "frontend\dist", "$Ec2User@${Ec2Ip}:/home/ubuntu/frontend-dist")
scp @scpArgs2

$scpArgs3 = @("-i", $PemKeyPath, "ec2-setup.sh", "$Ec2User@${Ec2Ip}:/home/ubuntu/")
scp @scpArgs3

Write-Host "Transfer complete! Next steps:" -ForegroundColor Green
Write-Host "1. SSH into your EC2 instance:"
Write-Host "   ssh -i $PemKeyPath $Ec2User@$Ec2Ip"
Write-Host "2. Create a .env file with your AWS and Gemini credentials:"
Write-Host "   nano /home/ubuntu/.env"
Write-Host "3. Run the setup script:"
Write-Host "   chmod +x ec2-setup.sh"
Write-Host "   ./ec2-setup.sh"
