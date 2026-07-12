#!/bin/bash
# EC2 Setup Script (Run this ON the Ubuntu EC2 instance)

echo "Starting EC2 Setup for Workflow Platform..."

# 1. Update and install dependencies
sudo apt update && sudo apt upgrade -y
sudo apt install openjdk-17-jdk nginx -y

# 2. Setup backend service
echo "Setting up Backend Service..."
sudo cat <<EOF > /tmp/workflow.service
[Unit]
Description=Workflow Automation Platform API
After=syslog.target network.target

[Service]
User=ubuntu
WorkingDirectory=/home/ubuntu
ExecStart=/usr/bin/java -jar /home/ubuntu/workflow-0.0.1-SNAPSHOT.jar --spring.profiles.active=aws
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

# 3. Setup Nginx for Frontend
echo "Setting up Nginx for Frontend..."
sudo cat <<EOF > /tmp/workflow-nginx
server {
    listen 80;
    server_name _;

    root /home/ubuntu/frontend-dist;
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
sudo rm /etc/nginx/sites-enabled/default
sudo systemctl restart nginx

echo "Setup complete! Please ensure you transfer 'workflow-0.0.1-SNAPSHOT.jar', 'frontend-dist' directory, and a '.env' file to /home/ubuntu/"
echo "Then start the backend using: sudo systemctl start workflow"
