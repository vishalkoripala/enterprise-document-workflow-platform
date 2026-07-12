# Enterprise Document Workflow Platform: Complete Documentation

## 1. Executive Summary & What is it?
The **AI-Powered Enterprise Document Processing & Workflow Automation Platform** is an enterprise-grade document pipeline tailored for recruitment, functioning as a smart Applicant Tracking System (ATS). It automates the entire recruitment lifecycle, from document uploads and text extraction to dynamic categorization, structured metadata extraction, reviewer assignments, and approval workflows. The platform is deeply integrated with Google Gemini AI for document intelligence and uses data visualization for metrics.

## 2. Why we built it?
Traditional recruitment and document review processes are highly manual, time-consuming, and prone to human error. Handling large volumes of resumes involves tedious tasks like extracting skills, scoring experience, and routing documents to the right reviewers. 

We built this platform to:
- **Automate manual tasks** by using AI to instantly parse and summarize resumes.
- **Streamline the screening process** by automatically assigning candidates to recruiters and scoring them based on extracted metadata.
- **Provide actionable insights** for HR Admins through comprehensive analytics and hiring funnel charts.
- **Ensure architectural flexibility** by designing a dual-profile system that allows lightweight, zero-cloud dependency testing on local machines (MySQL) while supporting scalable, serverless microservice execution on the cloud (AWS DynamoDB/S3).

## 3. What is the use of it? (User Roles & RBAC)
The platform enforces strict Role-Based Access Control (RBAC) using JWT, serving as a central hub for managing recruitment pipelines across three key user groups:

- **Candidates (Role: EMPLOYEE)**: Can browse active job listings, self-register, upload their resumes, apply for positions, and track their application pipeline (Applied ➔ AI Analysis ➔ Recruiter Review ➔ HR Decision).
- **Recruiters (Role: REVIEWER)**: Get automatically assigned incoming applications to balance workload. They leverage AI-generated resume summaries, skill gap analyses, and candidate scores to quickly screen and take initial actions (Approve, Reject, Request Interview, etc.). *Note: Recruiters cannot self-register; they are provisioned by HR.*
- **HR Admins (Role: ADMIN)**: Oversee the entire lifecycle. They manage job boards, manage staff accounts, view platform-wide analytics, and make the final hiring decisions on vetted candidates.

---

## 4. The STAR Pattern (Situation, Task, Action, Result)

### **Situation**
Enterprise HR and recruitment teams face overwhelming challenges managing high volumes of job applications. Manually parsing resumes, routing them to the correct recruiters, evaluating candidate skills against job requirements, and tracking approval workflows causes significant bottlenecks, leading to slow hiring cycles and lost talent.

### **Task**
The objective was to build an intelligent, scalable, and automated Applicant Tracking System (ATS) that eliminates manual document processing. The system needed to leverage Artificial Intelligence for intelligent parsing, provide Role-Based Access Control (RBAC) for different stakeholders, and be architecturally flexible to run both locally for development and on AWS for production without massive configuration overhead.

### **Action**
We developed a full-stack platform consisting of:
- **Spring Boot Backend**: Handled complex business logic, JWT authentication, and automated routing.
- **Dual Database Architecture**: Implemented Spring Profiles to seamlessly switch between local MySQL (for easy local testing and relational integrity) and AWS DynamoDB (for serverless, schema-flexible metadata storage in production).
- **AI Integration**: Integrated Google Gemini AI to analyze resumes (extracted via Apache PDFbox) to generate structured metadata, experience scores, and candidate summaries.
- **React Frontend**: Built a modern, responsive UI using React 19, Vite, and Recharts for dynamic analytics dashboards and user-friendly workflows.

### **Result**
The resulting platform drastically reduced the manual workload for recruiters by providing instant AI-driven candidate summaries and scores. Workloads were automatically balanced among recruiters, and HR Admins gained real-time visibility into hiring funnels. The dual-architecture design also reduced cloud costs by allowing developers to test locally while utilizing scalable, zero-maintenance AWS services in production.

---

## 5. System Workflow Pipeline

The recruitment pipeline follows a clear, automated workflow:

1. **Job Posting**: HR Admin creates and publishes a job listing on the platform.
2. **Application & Upload**: Candidate browses the job listing, registers an account, and uploads their resume.
3. **Text Extraction**: The backend (using Apache PDFbox) extracts raw text from the uploaded PDF resume.
4. **AI Processing**: The extracted text is sent to Google Gemini AI, which parses it to extract structured metadata (skills, experience score, salary clauses, etc.). *Fallback regex parsers are used if AI is unavailable.*
5. **Auto-Assignment**: The application is automatically assigned to an available Recruiter to balance workload.
6. **Recruiter Screening**: The Recruiter reviews the candidate's profile, augmented by the AI summary and scores. They take action (Approve, Reject, Request Interview, Request More Info).
7. **HR Final Decision**: If approved by the Recruiter, the application escalates to the HR Admin, who reviews the pipeline and makes the final decision (Hire, Hold, Reject).
8. **Automated Notification**: Once a decision is made, an event is published to SNS, triggering a Lambda function to email the candidate automatically.

---

## 6. Architecture & System Design (Dual Mode)

The platform is designed with a toggleable architecture using Spring Boot Profiles:

### **Local Development Mode (Profile: `default`)**
Designed for rapid development without cloud credentials.
- **Database**: MySQL (Relational DB for strict foreign keys and local testing).
- **Storage**: Local File System (`uploads/` folder).
- **Notifications**: In-app database-driven simulated alerts.

### **AWS Cloud Production Mode (Profile: `aws`)**
Designed for high scalability and zero database maintenance.
- **Compute**: Amazon EC2 (Ubuntu instance running the Spring Boot API and React frontend via Nginx).
- **Database**: Amazon DynamoDB (NoSQL database for schema-flexible AI metadata).
- **Storage**: Amazon S3 (Private buckets for secure document storage with Pre-signed URLs).
- **Messaging**: Amazon SNS (For event-driven alerts).
- **Serverless Compute**: AWS Lambda (Triggered by SNS for executing serverless email automations).
- **Security**: AWS IAM (For secure, fine-grained access control across all AWS resources).

#### **Architectural Decision: Why Serverless over EC2 for Data/Events?**
While our actual application code (Frontend/Backend API) is hosted on a single Amazon EC2 instance for simplicity, we deliberately chose a serverless and managed services architecture for our data layers (DynamoDB, Lambda, S3) rather than hosting databases directly on EC2:
- **Public IP & Maintenance Overhead**: EC2 instances require managing elastic IPs (as default public IPs change continuously upon restarts). Running a database on EC2 requires continuous OS patching, security updates, and active server maintenance, which massively increases operational overhead.
- **Cost Efficiency**: Serverless components (like Lambda and DynamoDB) scale down to zero when the platform is idle, meaning we only pay for exactly what we use.
- **Effortless Scalability**: Managed services automatically handle sudden spikes in job applications or document uploads without needing complex auto-scaling groups or load balancer configurations.

---

## 7. Technology Stack Breakdown

### **Backend**
- **Java 17 & Spring Boot 3**: Core backend framework for RESTful APIs and application logic.
- **Spring Security & JWT**: For robust, stateless authentication and authorization.
- **Apache PDFbox**: For extracting raw text from uploaded document files.
- **Jackson**: For JSON processing and data binding.
- **Maven**: Build automation and dependency management.

### **Frontend**
- **React 19 & Vite**: Fast, modern frontend framework and build tool.
- **Axios**: For making promise-based HTTP requests to the backend API.
- **Lucide React**: For modern, clean iconography.
- **Recharts**: For rendering interactive metrics, hiring funnels, and performance charts.

### **Cloud Infrastructure (AWS)**
- **Amazon EC2 (Elastic Compute Cloud)**: Serves as the primary compute instance (running Ubuntu) to host the Spring Boot Backend API and the React Frontend (via Nginx).
- **Amazon DynamoDB**: NoSQL database used in the cloud profile for schema-flexible AI metadata storage.
- **Amazon S3**: Used for secure, private document storage utilizing pre-signed URLs.
- **Amazon SNS & AWS Lambda**: Event-driven architecture used for triggering automated emails when hiring decisions are made.
- **AWS IAM**: For secure role and access management.

### **AI Integration**
- **Google Gemini API (gemini-1.5-flash)**: For document intelligence, text classification, and scoring.

---

## 8. Deployment & Migration Status
The transition from localhost to AWS was executed in distinct phases. 
- **Phase S3**: Local storage replaced by Amazon S3.
- **Phase DynamoDB**: MySQL replaced by DynamoDB NoSQL tables.
- **Phase SNS/Lambda**: In-app notifications replaced by serverless email dispatch.
- **Phase EC2 (Final)**: Backend and Frontend deployment to an Ubuntu EC2 instance. *(Deployment is automated via the `Deploy-EC2.ps1` and `ec2-setup.sh` scripts located in the project root).*
