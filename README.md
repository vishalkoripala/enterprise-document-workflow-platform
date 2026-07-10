# AI-Powered Enterprise Document Processing & Workflow Automation Platform

An enterprise-grade document pipeline that automates document uploads, text extraction, dynamic categorization, structured metadata extraction, reviewer assignments, and approval workflows. Integrated with Google Gemini AI for document intelligence and metrics visualization.

---

## Architectural Overview

The platform supports two runtime modes controlled by Spring Boot Profiles. This allows lightweight, zero-cloud dependency testing on localhost and scalable, serverless microservice execution on AWS:

```
┌─────────────────────────────────────────────────────────────────────────┐
│                          Spring Boot Backend                            │
│                                                                         │
│    ┌──────────────┐      ┌─────────────────┐      ┌────────────────┐    │
│    │  Controller  ├─────►│ DocumentService ├─────►│  Repositories  │    │
│    └──────────────┘      └─────────────────┘      └───────┬────────┘    │
└───────────────────────────────────────────────────────────┼─────────────┘
                                                            │
                     ┌──────────────────────────────────────┴──────────────┐
                     ▼                                                     ▼
        [Profile: local / default]                                  [Profile: aws]
     Local Development Environment                              AWS Cloud Production
     - MySQL Relational DB                                      - Amazon DynamoDB (NoSQL)
     - Local File System Storage                                - Amazon S3 Private Bucket
     - Local DB In-app Alerts                                   - Amazon SNS Topic Emails
```

### Why We Use 2 Databases (MySQL vs. DynamoDB)

* **MySQL (SQL) for Localhost**:
  - **Minimal Setup**: Developers do not need active cloud credentials or network connectivity to test application workflows.
  - **Relational Consistency**: Strict foreign keys and table integrity make it easy to manage JWT user mappings, document records, comments, and audit histories during rapid developer iterations.
* **Amazon DynamoDB (NoSQL) for AWS Cloud**:
  - **Zero Server Maintenance**: Bypasses the need to provision, patch, or pay for 24/7 relational RDS instances. DynamoDB scales down to zero when idle.
  - **Schema-Flexible AI Metadata**: Documents parsed by the Gemini API return schemas unique to their class (Invoices have amounts/due-dates, Resumes have experience scores/skill lists, Contracts have salary clauses). NoSQL stores these flexible records without requiring null fields or schema migrations.

---

## User Roles & Recruitment Workflow

The platform utilizes a Role-Based Access Control (RBAC) system tailored for enterprise recruitment (Applicant Tracking System - ATS).

### 1. Candidate (Role: EMPLOYEE)
* **Purpose**: External job applicants seeking employment.
* **Interactions**: 
  - Can publicly self-register an account on the platform.
  - Can browse active job listings.
  - Upload their resume (which is then analyzed by AI) and apply for positions.
  - Can track their application pipeline (Applied ➔ AI Analysis ➔ Recruiter Review ➔ HR Decision).

### 2. Recruiter (Role: REVIEWER)
* **Purpose**: Internal talent acquisition members responsible for initial candidate screening.
* **Interactions**:
  - Automatically assigned to incoming applications to balance workload.
  - Review the AI-generated resume summaries, missing skills, and overall candidate scores.
  - **Cannot self-register** (accounts must be provisioned by HR).
  - Can take actions on applications: *Approve, Reject, Request Interview, or Request More Info*.

### 3. HR Admin (Role: ADMIN)
* **Purpose**: Platform administrators and hiring managers who oversee the entire recruitment lifecycle.
* **Interactions**:
  - Full access to platform-wide Analytics, Hiring Funnels, and performance charts.
  - Manage the Job Board (Create, Edit, Close, Reopen jobs).
  - Make final decisions (Hire, Hold, Reject) on candidates vetted by Recruiters.
  - **Manage Staff (User Management)**: HR Admins are the only users authorized to provision new Recruiter or HR Admin accounts.

---

### How to Create a Recruiter or HR Admin Account

For security, internal staff cannot register themselves. To provision a new staff account:
1. Log in to the application using an existing **HR Admin** account (or use the default bootstrap admin if configuring for the first time).
2. From the navigation menu, open the **Admin Dashboard**.
3. Select the **User Management** tab.
4. Click the **Add User** button.
5. Fill out the staff member's Full Name, Email, and temporary Password.
6. Select the appropriate Role (**Recruiter** or **HR Admin**).
7. Save the user. The new staff member can now log in with their email and password.

---

## Technology Stack

* **Backend**: Spring Boot 3, Java 17, Spring Security JWT, Apache PDFbox (Text Extraction), Jackson, Maven.
* **AWS Integration**: AWS SDK v2 Bill of Materials (S3, SNS, CloudWatch, DynamoDB Enhanced Client).
* **Frontend**: React 19, Vite, Axios, Lucide React, Recharts (Metrics & Trends).

---

## Localhost Run Guide (SQL Mode)

To run the application locally on your machine using the default MySQL database:

# Don't forget to change the uploads path according to your system in application.properties file which is in src/main/ -> resources/application.properties

### 1. Database Setup
Ensure that **MySQL** is running locally on port `3306`.
* The database `enterprise_workflow` will be created automatically if it does not exist.
* Update credentials if needed in `backend/src/main/resources/application.properties`:
  ```properties
  spring.datasource.username=root
  spring.datasource.password=your_mysql_password
  ```

### 2. Gemini AI Configuration
Create a `.env` file in the `backend/` directory to store your Gemini credentials:
```env
GEMINI_API_KEY=AIzaSyYourGeminiApiKeyHere
GEMINI_MODEL=gemini-1.5-flash
```
*Note: If the key is omitted or left as default, the backend automatically falls back to an offline rule-based regex parser and logs an `AI_FALLBACK` audit log.*

### 3. Build & Start Backend
Navigate to the `backend/` directory and run:
```bash
# Compile and run the Spring Boot application (defaults to local profile)
..\apache-maven-3.9.6\bin\mvn spring-boot:run
```
The server will start on port **`8080`**.

### 4. Install & Start Frontend
Navigate to the `frontend/` directory and run:
```bash
# Install dependencies
npm install

# Start Vite developer server
npm run dev
```
The React frontend will start on port **`5173`**. Open `http://localhost:5173` in your browser.

---

## AWS Cloud Run Guide (NoSQL Mode)

To run the backend in production mode connected to AWS S3, DynamoDB, and SNS:

### 1. Configure AWS Credentials
Ensure your environment has access keys configured (via system variables or your server's IAM role):
```bash
export AWS_ACCESS_KEY_ID=your_access_key
export AWS_SECRET_ACCESS_KEY=your_secret_key
export AWS_REGION=us-east-1
```

### 2. Create AWS Resources
Configure the following services (refer to [AWS_MIGRATION_GUIDE.md](AWS_MIGRATION_GUIDE.md) for CLI setup commands):
* **S3**: Create a private bucket `enterprise-workflow-storage-uniqueid`.
* **DynamoDB**: Create the tables `Users`, `Documents`, `Metadata`, `Comments`, `AuditLogs`, and `Notifications`.
* **SNS**: Create a topic `enterprise-workflow-notifications` and subscribe email endpoints to it.

### 3. Start Backend with AWS Profile
Run the backend specifying the active profile:
```bash
..\apache-maven-3.9.6\bin\mvn spring-boot:run "-Dspring-boot.run.profiles=aws"
```
The application will disable JDBC/JPA, bypass MySQL connection checks, and direct all file reads/writes and metadata queries to AWS S3 and DynamoDB tables.
