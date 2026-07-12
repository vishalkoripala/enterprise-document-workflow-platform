# AWS Migration Guide: Enterprise Document Processing & Workflow Automation

This guide provides a comprehensive, step-by-step technical plan to migrate the **AI-Powered Enterprise Document Processing & Workflow Automation Platform** from a local development environment to AWS.

---

## Migration Architecture Overview

The migration transitions the architecture from a single-machine localhost setup to a resilient, scalable, and cloud-native AWS infrastructure:

```mermaid
graph TD
    subgraph Localhost Stack (Before)
        ClientLocal[Vite Frontend] -->|HTTP/REST| APILocal[Spring Boot Backend]
        APILocal -->|JPA/JDBC| DBLocal[(Local MySQL)]
        APILocal -->|Local FS| FSLocal[uploads/ Folder]
        APILocal -->|JPA/In-memory| NotifLocal[Local Notifications]
    end

    subgraph AWS Cloud Stack (After)
        ClientAWS[Vite Frontend on S3/CloudFront] -->|HTTPS| ALB[Application Load Balancer]
        ALB -->|Forward| EC2[EC2 Instance: Ubuntu + Spring Boot]
        EC2 -->|AWS SDK v2| S3[Amazon S3 Bucket: Document Storage]
        EC2 -->|AWS SDK v2| DynamoDB[(Amazon DynamoDB: NoSQL Metadata)]
        EC2 -->|AWS SDK v2| SNS[Amazon SNS Topic: Email Alerts]
        S3 -->|Upload Event| Lambda[AWS Lambda Trigger]
        Lambda -->|Write Metadata| DynamoDB
        Lambda -->|Publish Alert| SNS
        EC2 -->|CloudWatch Logs Agent| CloudWatch[Amazon CloudWatch Monitoring]
    end
```

---

## Phase 1: EC2 Deployment

### 1. Create an AWS Account
* Go to [aws.amazon.com](https://aws.amazon.com) and click **Create an AWS Account**.
* Enter credentials, verify your identity via credit card and phone validation, and select the **Basic Support (Free)** plan.

### 2. Launch an EC2 Instance
* Open the **EC2 Dashboard** and click **Launch Instance**.
* **Name**: `enterprise-document-service`
* **Instance Type**: Select `t3.medium` (recommended for compiling/running Java 17 Spring Boot + MySQL if run together) or `t2.micro` (Free Tier, but resource-constrained).

### 3. Choose Ubuntu AMI
* Under **Application and OS Images (Amazon Machine Image)**, select **Ubuntu**.
* Choose **Ubuntu Server 24.04 LTS (HVM), SSD Volume Type** (64-bit x86 architecture).
* Generate or select a key pair (`.pem` format) named `document-app-key.pem` and save it securely.

### 4. Configure Security Groups
Create a new Security Group named `document-app-sg` with the following inbound rules:

| Type | Protocol | Port Range | Source | Description |
| :--- | :--- | :--- | :--- | :--- |
| SSH | TCP | 22 | `My IP` | Secure command-line access |
| HTTP | TCP | 80 | `0.0.0.0/0` | Public web traffic |
| Custom TCP | TCP | 8080 | `0.0.0.0/0` | Direct backend API access (temporary) |
| MySQL/Aurora | TCP | 3306 | `My IP` or `EC2 Private IP` | Remote database maintenance |

### 5. Install Java 17 on EC2
Connect to your EC2 instance via SSH:
```bash
chmod 400 document-app-key.pem
ssh -i "document-app-key.pem" ubuntu@<your-ec2-public-ip>
```
Once connected, run:
```bash
sudo apt update && sudo apt upgrade -y
sudo apt install openjdk-17-jdk -y
java -version  # Verify installation
```

### 6. Install MySQL on EC2
```bash
sudo apt install mysql-server -y
sudo systemctl start mysql
sudo systemctl enable mysql

# Run secure installation utility
sudo mysql_secure_installation
```
Log in to MySQL and set up the schema:
```sql
sudo mysql -u root

-- Database configuration
CREATE DATABASE enterprise_workflow;
CREATE USER 'dbuser'@'localhost' IDENTIFIED BY 'Password@123';
GRANT ALL PRIVILEGES ON enterprise_workflow.* TO 'dbuser'@'localhost';
FLUSH PRIVILEGES;
EXIT;
```

### 7. Transfer Spring Boot JAR
Build the project locally:
```bash
mvn clean package -DskipTests
```
Transfer the generated `.jar` file from your local machine to the EC2 instance using SCP:
```bash
scp -i "document-app-key.pem" target/workflow-0.0.1-SNAPSHOT.jar ubuntu@<your-ec2-public-ip>:/home/ubuntu/
```

### 8. Configure Environment Variables
Create a deployment script or systemd service file on EC2. Let's create a systemd configuration:
```bash
sudo nano /etc/systemd/system/workflow.service
```
Insert the following configuration:
```ini
[Unit]
Description=Workflow Automation Platform API
After=syslog.target network.target mysql.service

[Service]
User=ubuntu
WorkingDirectory=/home/ubuntu
ExecStart=/usr/bin/java -jar workflow-0.0.1-SNAPSHOT.jar
SuccessExitStatus=143

# Environment Variables
Environment=SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/enterprise_workflow?useSSL=false
Environment=SPRING_DATASOURCE_USERNAME=dbuser
Environment=SPRING_DATASOURCE_PASSWORD=Password@123
Environment=GEMINI_API_KEY=your_actual_gemini_api_key_here
Environment=GEMINI_MODEL=gemini-3.1-flash-lite
Environment=JWT_SECRET=404E635266556A586E3272357538782F413F4428472B4B6250645367566B5970
Environment=APP_UPLOAD_DIR=/home/ubuntu/uploads

Restart=on-failure
RestartSec=10

[Install]
WantedBy=multi-user.target
```

### 9. Run the Spring Boot Application
Enable and start the service:
```bash
sudo mkdir -p /home/ubuntu/uploads
sudo chown -R ubuntu:ubuntu /home/ubuntu/uploads

sudo systemctl daemon-reload
sudo systemctl start workflow
sudo systemctl enable workflow
```

### 10. Access Application via Public IP
* Verify the application is listening: `sudo systemctl status workflow` or check the logs: `journalctl -u workflow.service -f`.
* Access your API health endpoint in your browser: `http://<your-ec2-public-ip>:8080/api/auth/me` or direct requests from your React frontend (update frontend Axios base URL to `http://<your-ec2-public-ip>:8080`).

---

## Phase 2: Replace Local File Storage with S3

### 1. Create S3 Bucket
1. Open the **Amazon S3** console.
2. Click **Create bucket**.
3. Name: `enterprise-workflow-storage-uniqueid`.
4. Region: Choose your primary region (e.g. `us-east-1`).
5. Keep **Block all public access** turned ON. S3 assets will be served securely using Pre-signed URLs or via CloudFront with Origin Access Control (OAC).

### 2. Configure IAM Policy and User
Go to **IAM Dashboard** > **Policies** > **Create Policy**. Choose the JSON tab and paste:
```json
{
    "Version": "2012-10-17",
    "Statement": [
        {
            "Sid": "S3StorageAccess",
            "Effect": "Allow",
            "Action": [
                "s3:PutObject",
                "s3:GetObject",
                "s3:DeleteObject"
            ],
            "Resource": "arn:aws:s3:::enterprise-workflow-storage-uniqueid/*"
        }
    ]
}
```
* Name the policy: `EnterpriseWorkflowS3Policy`.
* Create an IAM User named `workflow-s3-service-user`, attach `EnterpriseWorkflowS3Policy` directly to this user.

### 3. Create IAM Access Keys
* In the newly created IAM user details, go to the **Security credentials** tab.
* Click **Create access key** > select **Application running outside AWS** (or local testing).
* Save the **Access Key ID** and **Secret Access Key** securely.

### 4. Add AWS SDK S3 Dependency
Add the AWS SDK v2 Bill of Materials (BOM) and S3 dependency to `backend/pom.xml`:
```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>software.amazon.awssdk</groupId>
            <artifactId>bom</artifactId>
            <version>2.25.15</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>

<dependencies>
    <!-- AWS SDK S3 -->
    <dependency>
        <groupId>software.amazon.awssdk</groupId>
        <artifactId>s3</artifactId>
    </dependency>
</dependencies>
```

### 5. Configure S3 Client
Create a configuration class `AwsConfig.java`:
```java
package com.enterprise.workflow.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;

@Configuration
public class AwsConfig {

    @Value("${aws.access-key}")
    private String accessKey;

    @Value("${aws.secret-key}")
    private String secretKey;

    @Value("${aws.region}")
    private String region;

    @Bean
    public S3Client s3Client() {
        return S3Client.builder()
                .region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)
                ))
                .build();
    }
}
```

### 6. Create StorageService Interface and S3 Implementation
First, define a generic storage interface:
```java
package com.enterprise.workflow.service;

import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

public interface StorageService {
    String storeFile(MultipartFile file, String uniqueName) throws IOException;
    byte[] loadFile(String filePath) throws IOException;
    void deleteFile(String filePath);
}
```

Now, create `S3StorageService.java`:
```java
package com.enterprise.workflow.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.IOException;

@Service
public class S3StorageService implements StorageService {

    private final S3Client s3Client;

    @Value("${aws.s3.bucket}")
    private String bucketName;

    public S3StorageService(S3Client s3Client) {
        this.s3Client = s3Client;
    }

    @Override
    public String storeFile(MultipartFile file, String uniqueName) throws IOException {
        PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                .bucket(bucketName)
                .key(uniqueName)
                .contentType(file.getContentType())
                .build();

        s3Client.putObject(putObjectRequest, 
                RequestBody.fromInputStream(file.getInputStream(), file.getSize()));

        // Return the S3 key
        return uniqueName;
    }

    @Override
    public byte[] loadFile(String key) throws IOException {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();

        ResponseBytes<GetObjectResponse> objectBytes = s3Client.getObjectAsBytes(getObjectRequest);
        return objectBytes.asByteArray();
    }

    @Override
    public void deleteFile(String key) {
        DeleteObjectRequest deleteObjectRequest = DeleteObjectRequest.builder()
                .bucket(bucketName)
                .key(key)
                .build();
        s3Client.deleteObject(deleteObjectRequest);
    }
}
```

### 7. Replace Local Storage inside DocumentService.java
Inject the `StorageService` interface into `DocumentService.java` and modify `uploadDocument`:
```java
// Inject StorageService (Spring automatically binds the S3StorageService implementation)
private final StorageService storageService;

@Transactional
public DocumentResponse uploadDocument(MultipartFile file, User employee) throws IOException {
    String uniqueName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
    
    // Upload directly to S3
    String s3Key = storageService.storeFile(file, uniqueName);

    Document doc = new Document();
    doc.setTitle(file.getOriginalFilename());
    doc.setFilePath(s3Key);  // Store S3 Key/URI in the database instead of local path
    doc.setFileType(getFileExtension(file.getOriginalFilename()));
    doc.setFileSize(file.getSize());
    doc.setStatus(DocumentStatus.UPLOADED);
    doc.setUploadedBy(employee);
    doc = documentRepository.save(doc);
    
    // Audit logs & Simulated Pipeline
    auditLogRepository.save(new AuditLog(doc, "UPLOADED", "Document successfully uploaded to AWS S3 key: " + s3Key, employee));
    triggerAiProcessingPipeline(doc.getId());

    return getDocumentDetails(doc.getId(), employee);
}
```

### 8. Generate Pre-signed URLs for Secure File Access
Since the S3 bucket blocks public access, modify the file download endpoint to serve secure, temporary Pre-signed URLs using `S3Presigner`:
Add `S3Presigner` configuration in `AwsConfig.java`:
```java
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

@Bean
public S3Presigner s3Presigner() {
    return S3Presigner.builder()
            .region(Region.of(region))
            .credentialsProvider(StaticCredentialsProvider.create(
                    AwsBasicCredentials.create(accessKey, secretKey)
            ))
            .build();
}
```
Create URL generator helper in `S3StorageService`:
```java
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import java.time.Duration;

public String generatePresignedUrl(String key) {
    GetObjectRequest getObjectRequest = GetObjectRequest.builder()
            .bucket(bucketName)
            .key(key)
            .build();

    GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
            .signatureDuration(Duration.ofMinutes(15)) // URL valid for 15 minutes
            .getObjectRequest(getObjectRequest)
            .build();

    PresignedGetObjectRequest presignedRequest = s3Presigner.presignGetObject(presignRequest);
    return presignedRequest.url().toString();
}
```

---

### Phase 3: NoSQL Database Setup with DynamoDB

The codebase is already fully equipped with DynamoDB mappings and repositories that activate dynamically when the `aws` profile is enabled. To support this in production, you must configure the following tables in AWS:

### 1. Create DynamoDB Tables
Create six separate DynamoDB tables matching your application's NoSQL models in the AWS DynamoDB Console or via the AWS CLI:

| Table Name | Partition Key (HASH) | Sort Key (RANGE) | Billing Mode | Global Secondary Indexes (GSIs) |
| :--- | :--- | :--- | :--- | :--- |
| **Users** | `Username` (String) | None | On-Demand | `Role-index` (Partition: `Role`) |
| **Documents** | `Id` (Number) | None | On-Demand | None |
| **Metadata** | `Id` (Number) | None | On-Demand | None |
| **Comments** | `Id` (Number) | None | On-Demand | None |
| **AuditLogs** | `Id` (Number) | None | On-Demand | None |
| **Notifications** | `UserId` (String) | `NotificationId` (String) | On-Demand | None |

### 2. Design Partition Keys and Sort Keys
- **Users**: Partition Key is `Username` (String). Since usernames are unique, they are used directly for partition routing. The `Role-index` GSI allows querying the list of users by their role (e.g. for `REVIEWER` workload checks).
- **Documents**, **Metadata**, **Comments**, and **AuditLogs**: These tables utilize a single Partition Key `Id` (Number). The application dynamically generates unique 63-bit positive numeric keys using UUID bit masks (`UUID.randomUUID().getMostSignificantBits() & Long.MAX_VALUE`), preserving full API interface and controller compatibility.
- **Notifications**: Composite Key. Partition key `UserId` allows fetching alerts for a specific user, while sort key `NotificationId` is structured as `NOTIF#<timestamp>#<uuid>` to guarantee unique, chronologically sortable streams.

### 3. Activating DynamoDB at Runtime
To launch the application using DynamoDB instead of MySQL, compile the JAR and run it with the `aws` Spring Profile active. Under this profile, all JPA autoconfigurations are disabled and database calls are routed to the AWS repositories:
```bash
java -jar target/workflow-0.0.1-SNAPSHOT.jar --spring.profiles.active=aws --server.port=8080
```

---

## Phase 4: Serverless Email Automation (SNS + Lambda)

Instead of relying on rigid SNS email subscriptions, the application uses an event-driven architecture where SNS triggers a Python AWS Lambda function. This Lambda function parses the event and sends a direct, unbranded transactional email to candidates using a standard SMTP server (e.g., Gmail).

### 1. Create the SNS Topic
1. Go to the **Amazon SNS Console**.
2. Select **Topics** > **Create Topic**.
3. **Type**: Select **Standard**.
4. **Name**: `enterprise-workflow-notifications`.
5. Copy the generated **Topic ARN**.

### 2. Configure Environment Variables
Add the topic ARN to your backend `.env` file:
```env
AWS_SNS_TOPIC_ARN=arn:aws:sns:REGION:ACCOUNT_ID:enterprise-workflow-notifications
```

### 3. Create the AWS Lambda Email Processor
1. Go to the **AWS Lambda Console** and click **Create Function**.
2. **Name**: `EmailProcessor`
3. **Runtime**: Select **Python 3.12**
4. Click **Create function**.
5. In the Code source editor, paste the following Python script (requires zero external dependencies):

```python
import smtplib
import os
import re
from email.message import EmailMessage

def lambda_handler(event, context):
    try:
        sns_message = event['Records'][0]['Sns']['Message']
        
        email_match = re.search(r'Alert for User:\s*(.*?)\n', sns_message)
        title_match = re.search(r'Subject:\s*(.*?)\n', sns_message)
        details_match = re.search(r'Details:\s*([\s\S]*?)Generated automatically', sns_message)
        
        if not (email_match and title_match and details_match):
            return {'statusCode': 400, 'body': 'Invalid message format'}
            
        candidate_email = email_match.group(1).strip()
        subject = title_match.group(1).strip()
        email_body = details_match.group(1).strip()
        
        smtp_email = os.environ['SMTP_EMAIL']
        smtp_password = os.environ['SMTP_PASSWORD']
        
        msg = EmailMessage()
        msg.set_content(email_body)
        msg['Subject'] = subject
        msg['From'] = f"Enterprise Workflow <{smtp_email}>"
        msg['To'] = candidate_email
        
        with smtplib.SMTP_SSL('smtp.gmail.com', 465) as smtp:
            smtp.login(smtp_email, smtp_password)
            smtp.send_message(msg)
            
        return {'statusCode': 200, 'body': 'Email sent successfully!'}
        
    except Exception as e:
        return {'statusCode': 500, 'body': 'Failed to send email.'}
```
6. Click **Deploy**.

### 4. Configure Lambda Environment Variables
Go to the **Configuration** tab in your Lambda function, select **Environment variables**, and add:
*   `SMTP_EMAIL`: Your Gmail address (e.g., `youremail@gmail.com`)
*   `SMTP_PASSWORD`: A 16-character App Password generated from your Google Account settings.

### 5. Connect SNS to Lambda
1. Go back to your SNS Topic in the AWS Console (or go to **Subscriptions** > **Create subscription**).
2. **Topic ARN**: If it's not already filled in, select or paste the Topic ARN you created in Step 1.
3. **Protocol**: Choose **AWS Lambda**.
4. **Endpoint**: Select your `EmailProcessor` function from the dropdown.
5. Click **Create subscription**.

Now, whenever HR approves an application, your Java backend publishes to SNS, and this Lambda function instantly emails the candidate!

---

## Phase 6: CloudWatch Monitoring

### 1. Application Logs Aggregation
Configure the **CloudWatch Logs Agent** on your Ubuntu EC2 instance to push logs:
```bash
wget https://s3.amazonaws.com/amazoncloudwatch-agent/ubuntu/amd64/latest/amazon-cloudwatch-agent.deb
sudo dpkg -i -E ./amazon-cloudwatch-agent.deb
```
Configure `/opt/aws/amazon-cloudwatch-agent/bin/config.json` to stream application console output:
```json
{
  "agent": {
    "metrics_collection_interval": 60,
    "run_as_user": "cwagent"
  },
  "logs": {
    "logs_collected": {
      "files": {
        "collect_list": [
          {
            "file_path": "/home/ubuntu/logs/workflow.log",
            "log_group_name": "Workflow-App-Logs",
            "log_stream_name": "production-api"
          }
        ]
      }
    }
  }
}
```

### 2. CloudWatch Alarms for Error Monitoring
Configure a metric filter inside the `Workflow-App-Logs` log group matching `"ERROR"` patterns. Connect it to an Alarm to notify administrators via SNS if errors exceed threshold tolerances.

---

## Final Verification Checklist

- [x] **Spring Profile Active**: Running with environment configuration `--spring.profiles.active=aws` or `-Dspring.profiles.active=aws`.
- [x] **JPA Autoconfigurations Excluded**: Check application console logs on startup to ensure MySQL Connection Pool (HikariCP) and JPA hibernate diagnostics are not instantiated.
- [ ] **S3 Access Restriction**: S3 Bucket blocks all public read/write traffic. Access succeeds via application Pre-signed URLs.
- [ ] **DynamoDB Tables Created**: Create the `Users`, `Documents`, `Metadata`, `Comments`, `AuditLogs`, and `Notifications` tables in the target region with correct partition keys.
- [ ] **SNS Confirmation Complete**: Recipients verified subscription status from confirmation emails.
- [ ] **Port Redirection Validated**: DocumentController downloads return `HTTP 302 Found` location redirects pointing to S3 pre-signed URLs.
