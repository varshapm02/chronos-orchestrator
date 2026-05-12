# chronos-orchestrator
# Chronos Orchestrator

A scalable distributed job scheduling and orchestration system built using Spring Boot, RabbitMQ, MySQL, and Docker.

Chronos Orchestrator enables users to schedule, execute, monitor, retry, and manage asynchronous background jobs efficiently.

---

# Features

## 1. Job Submission

* Submit jobs for immediate execution
* Schedule jobs for future execution
* Support different job types
* Store payloads and execution metadata

## 2. Recurring Jobs

Supports recurring job execution patterns:

* Hourly
* Daily
* Weekly
* Monthly

The scheduler automatically calculates and updates the next execution time.

## 3. Job Management APIs

Users can:

* Create jobs
* View all jobs
* View job by ID
* Cancel jobs
* Reschedule jobs
* Monitor job statistics

## 4. Failure Handling & Retry Mechanism

* Automatic retry support
* Configurable retry count
* Failed jobs are retried automatically
* Permanent failures are logged and user notification events are generated

## 5. Logging & Monitoring

* Detailed execution logs
* Real-time job status tracking
* Queue monitoring using RabbitMQ Management UI
* Job statistics API

---

# Architecture

```text
Client
   |
   v
REST APIs (Spring Boot)
   |
   v
Job Service
   |
   v
RabbitMQ Queue
   |
   v
Job Consumer / Worker
   |
   v
MySQL Database
```

---

# Tech Stack

| Technology            | Purpose                        |
| --------------------- | ------------------------------ |
| Java 17               | Backend Development            |
| Spring Boot           | Application Framework          |
| Spring Security + JWT | Authentication & Authorization |
| Spring Data JPA       | Database ORM                   |
| MySQL                 | Persistent Storage             |
| RabbitMQ              | Message Queue                  |
| Docker                | Containerization               |
| Lombok                | Boilerplate Reduction          |
| Maven                 | Dependency Management          |
| JUnit + Mockito       | Testing                        |

---

# Project Structure

```text
src/main/java/com/varsha/chronos_orchestrator
│
├── config
├── controller
├── dto
├── entity
├── enums
├── queue
├── repository
├── scheduler
├── security
├── service
├── util
├── worker
└── ChronosOrchestratorApplication
```

---

# Database Schema

## Jobs Table

| Column             | Description              |
| ------------------ | ------------------------ |
| id                 | Primary Key              |
| name               | Job Name                 |
| job_type           | Type of Job              |
| payload            | Job Payload              |
| schedule_time      | Scheduled Execution Time |
| next_run_time      | Next Execution Time      |
| status             | Current Job Status       |
| retry_count        | Number of Retries        |
| max_retries        | Maximum Retry Limit      |
| recurrence_pattern | Recurrence Configuration |
| created_at         | Job Creation Time        |
| updated_at         | Last Update Timestamp    |

---

# Job Lifecycle

```text
SCHEDULED
    ↓
QUEUED
    ↓
RUNNING
    ↓
SUCCESS
```

## Failure Flow

```text
RUNNING
    ↓
FAILED
    ↓
RETRYING
    ↓
SUCCESS / FAILED
```

---

# API Endpoints

## Base URL

```text
http://localhost:8080/api/jobs
```

---

## 1. Create Job

### POST `/api/jobs`

### Request Body

```json
{
  "name": "Email Notification Job",
  "jobType": "EMAIL",
  "payload": "Send notification",
  "scheduleTime": "2026-05-12T22:30:00",
  "maxRetries": 3,
  "recurrencePattern": "DAILY"
}
```

### Response

```json
{
  "id": 1,
  "name": "Email Notification Job",
  "status": "SCHEDULED"
}
```

---

## 2. Get Job By ID

### GET `/api/jobs/{id}`

---

## 3. Get All Jobs

### GET `/api/jobs`

---

## 4. Cancel Job

### PUT `/api/jobs/{id}/cancel`

---

## 5. Reschedule Job

### PUT `/api/jobs/{id}/reschedule?newTime=2026-05-12T23:00:00`

---

## 6. Job Statistics

### GET `/api/jobs/stats`

### Example Response

```json
{
  "SCHEDULED": 5,
  "RUNNING": 1,
  "SUCCESS": 10,
  "FAILED": 2
}
```

---

# RabbitMQ Integration

RabbitMQ is used for asynchronous job execution.

## Queue Components

| Component   | Purpose               |
| ----------- | --------------------- |
| Exchange    | Routes messages       |
| Queue       | Stores jobs           |
| Routing Key | Directs jobs to queue |
| Producer    | Sends jobs            |
| Consumer    | Processes jobs        |

---

# RabbitMQ Management Dashboard

## URL

```text
http://localhost:15672
```

## Default Credentials

```text
Username: guest
Password: guest
```

## What to Monitor

* Exchanges
* Queues
* Ready Messages
* Consumers
* Message Rates

---

# Docker Setup

## Start Containers

```bash
docker compose up -d
```

## Check Running Containers

```bash
docker ps
```

## Stop Containers

```bash
docker compose down
```

---

# Running the Application

## 1. Clone Repository

```bash
git clone <repository-url>
```

## 2. Navigate to Project

```bash
cd chronos-orchestrator
```

## 3. Start Docker Services

```bash
docker compose up -d
```

## 4. Run Spring Boot Application

```bash
mvn spring-boot:run
```

---

# Security

The project uses JWT-based authentication.

## Features

* User authentication
* JWT token generation
* Request authorization
* Stateless session management

---

# Scheduling Mechanism

A scheduler continuously checks for due jobs.

```java
@Scheduled(fixedRate = 10000)
```

The scheduler:

1. Finds due jobs
2. Marks them QUEUED
3. Sends jobs to RabbitMQ
4. Worker consumes and executes jobs

---

# Retry Mechanism

If a job execution fails:

1. Retry count increases
2. Status becomes RETRYING
3. Next retry time is scheduled
4. After max retries:

    * Status becomes FAILED
    * Notification event is logged

---

# Logging

The system maintains detailed logs for:

* Job creation
* Queue submission
* Job execution
* Retry attempts
* Failures
* Scheduling
* Monitoring

Example:

```text
Checking for scheduled jobs...
Queued job: 5
Executing job: Email Job
Job completed successfully
```

---

# Testing

The project includes:

## Unit Tests

* Controller Tests
* Service Tests
* Repository Tests

## Tools Used

* JUnit 5
* Mockito
* Spring Boot Test

## Run Tests

```bash
mvn test
```

---

# Example Job Statuses

| Status    | Meaning                |
| --------- | ---------------------- |
| SCHEDULED | Waiting for execution  |
| QUEUED    | Sent to RabbitMQ       |
| RUNNING   | Currently executing    |
| SUCCESS   | Completed successfully |
| RETRYING  | Retrying after failure |
| FAILED    | Permanently failed     |
| CANCELLED | Cancelled by user      |

---

# Sample Demo Flow

## Immediate Execution

1. Submit job with current time
2. Scheduler detects job
3. Job moves to queue
4. Worker executes job
5. Status becomes SUCCESS

## Failure Handling

1. Submit failing job
2. Execution throws exception
3. Job moves to RETRYING
4. Retry occurs automatically
5. Max retries exceeded
6. Status becomes FAILED

---

# Future Enhancements

* Cron expression support
* Email/SMS notifications
* Dashboard UI
* Distributed worker scaling
* Dead Letter Queue (DLQ)
* Kubernetes deployment
* Prometheus & Grafana monitoring
* WebSocket live updates

---

# Learning Outcomes

This project demonstrates:

* Distributed system design
* Asynchronous processing
* Queue-based architecture
* Retry strategies
* Scheduling systems
* REST API development
* Secure backend development
* Dockerized infrastructure

---

# Author

## Varsha

Backend Developer | Java | Spring Boot | Distributed Systems

---