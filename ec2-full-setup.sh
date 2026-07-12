#!/bin/bash
# FULL EC2 Setup & Build Script (Run this ON the Ubuntu EC2 instance)

echo "Starting FULL EC2 Setup & Build..."

# 1. Install Dependencies
echo "Installing Java, Maven, Node.js, NPM, and Nginx..."
sudo apt update
sudo apt install openjdk-17-jdk maven nodejs npm nginx -y

# 2. Build Backend
echo "Building Spring Boot Backend..."
cd backend
mvn clean package -DskipTests
cd ..

# 3. Build Frontend
echo "Building React Frontend..."
cd frontend
npm install
npm run build
cd ..

# 4. Setup backend service
echo "Setting up Backend Systemd Service..."
sudo cat <<EOF > /tmp/workflow.service
[Unit]
Description=Workflow Automation Platform API
After=syslog.target network.target

[Service]
User=ubuntu
WorkingDirectory=/home/ubuntu/enterprise-document-workflow-platform/backend
ExecStart=/usr/bin/java -jar target/workflow-0.0.1-SNAPSHOT.jar --spring.profiles.active=aws
SuccessExitStatus=143

# Environment variables will be loaded from a .env file (you need to create this)
EnvironmentFile=/home/ubuntu/.env

Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
EOF

sudo mv /tmp/workflow.service /etc/systemd/system/workflow.service
sudo systemctl daemon-reload
sudo systemctl enable workflow

# 5. Setup Nginx for Frontend
echo "Setting up Nginx for Frontend..."
sudo cat <<EOF > /tmp/workflow-nginx
server {
    listen 80;
    server_name _;

    root /home/ubuntu/enterprise-document-workflow-platform/frontend/dist;
    index index.html;

    # Serve React App
    location / {
        try_files \$uri /index.html;
    }

    # Proxy API requests to Spring Boot
    location /api/ {
        proxy_pass http://localhost:8080/api/;
        proxy_set_header Host \$host;
        proxy_set_header X-Real-IP \$remote_addr;
    }
}
EOF

sudo mv /tmp/workflow-nginx /etc/nginx/sites-available/workflow
sudo ln -s /etc/nginx/sites-available/workflow /etc/nginx/sites-enabled/
sudo rm -f /etc/nginx/sites-enabled/default
sudo systemctl restart nginx

echo "========================================================="
echo "Setup complete! Please ensure you create your .env file:"
echo "nano /home/ubuntu/.env"
echo "Then start the backend using: sudo systemctl start workflow"
echo "========================================================="
