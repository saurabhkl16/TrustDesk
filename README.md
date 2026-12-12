# TrustDesk – AI Support Operations Agent

## Overview

TrustDesk is an AI-powered customer support operations platform built using Java, Spring Boot, Spring AI, PostgreSQL, PGVector, and Ollama.

The platform helps customer support teams manage tickets, classify customer issues, retrieve relevant company policies, generate AI-assisted responses, and handle sensitive actions through a human approval workflow.

The main goal of TrustDesk is to make customer support operations faster, safer, and more reliable using AI.

## Features

### 1. Ticket Management
- Manage customer support tickets.
- Retrieve ticket information through backend APIs.
- Process customer messages through the support workflow.

### 2. AI Ticket Triage
- Automatically classify customer issues.
- Identify ticket priority.
- Detect safety-related and sensitive issues.
- Determine whether escalation is required.

### 3. Knowledge Management
- Create knowledge documents.
- Retrieve knowledge documents.
- Update existing knowledge documents.
- Delete knowledge documents.
- Maintain company support policies and documentation.

### 4. Retrieval-Augmented Generation (RAG)
- Retrieve relevant knowledge using vector similarity search.
- Generate AI responses using retrieved policy documents.
- Provide knowledge-base citations.
- Validate generated answers against retrieved knowledge.
- Avoid unsupported policy claims.

### 5. AI Safety Guardrails
- Detect prompt injection attempts.
- Detect malicious instructions inside retrieved documents.
- Prevent unsupported AI responses.
- Escalate unsafe or unsupported requests.

### 6. Human Approval Workflow
- Create approval requests for sensitive actions.
- Approve or reject pending requests.
- Track approval status.
- Require human approval before initiating refund reviews.

### 7. Safe Tool Actions
- Execute approved operational actions.
- Maintain idempotency to prevent duplicate actions.
- Record action execution results.
- Refund review initiation does not execute an actual payment or refund.

### 8. AI Tracing and Evaluation
- Store AI workflow traces.
- Retrieve traces associated with tickets.
- Run evaluation cases to assess AI workflow behavior.

### 9. Authentication
- Configurable demo authentication.
- Protect backend API access.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming Language |
| Spring Boot | Backend Framework |
| Spring AI | AI Integration |
| Spring Data JPA | Database Operations |
| PostgreSQL | Relational Database |
| PGVector | Vector Storage |
| Ollama | Local AI Model Runtime |
| nomic-embed-text | Embedding Model |
| llama3.2:3b | Chat Model |
| Gradle | Build Tool |
| JUnit 5 | Unit Testing |
| Mockito | Mock Testing |
| JaCoCo | Code Coverage |

## System Architecture

```text
Customer
   |
   v
Support Ticket
   |
   v
Ticket Triage
   |
   v
Support Workflow
   |
   +----------------------+
   |                      |
   v                      v
Knowledge Retrieval   Safety Guardrails
   |                      |
   v                      |
PostgreSQL + PGVector     |
   |                      |
   +----------+-----------+
              |
              v
       RAG Answer Generation
              |
              v
       Grounded AI Response
              |
              v
       Suggested Action
              |
              v
       Human Approval
              |
              v
       Approved Tool Action
```

## Prerequisites

Install the following software:

- Java Development Kit (JDK) 21
- PostgreSQL
- PGVector PostgreSQL extension
- Ollama
- Git

## Ollama Setup

Install Ollama and download the required models.

```bash
ollama pull nomic-embed-text
ollama pull llama3.2:3b
```

Start Ollama before running AI-related backend features.

Ollama default URL:

```text
http://localhost:11434
```

## Database Setup

Create a PostgreSQL database:

```sql
CREATE DATABASE trustdesk_db;
```

Ensure that the PGVector extension is available in your PostgreSQL installation.

The application uses the following vector configuration:

- Vector table: `vector_store`
- Embedding dimensions: `768`
- Distance type: `COSINE_DISTANCE`
- Index type: `HNSW`

## Environment Configuration

Configure the following environment variables:

| Variable | Description |
|---|---|
| DB_USERNAME | PostgreSQL username |
| DB_PASSWORD | PostgreSQL password |
| TRUSTDESK_AUTH_USERNAME | Demo authentication username |
| TRUSTDESK_AUTH_PASSWORD | Demo authentication password |

The local PostgreSQL connection URL is:

```text
jdbc:postgresql://localhost:1998/trustdesk_db
```

Never commit database passwords, authentication credentials, or other secrets to GitHub.

## Run the Backend

Clone the repository:

```bash
git clone YOUR_GITHUB_REPOSITORY_URL
```

Navigate to the backend project directory:

```bash
cd trustdesk
```

Run the application on Windows:

```powershell
.\gradlew.bat bootRun
```

Run the application on macOS/Linux:

```bash
./gradlew bootRun
```

Make sure PostgreSQL and Ollama are running before starting the application.

## Build the Project

Windows:

```powershell
.\gradlew.bat clean build
```

macOS/Linux:

```bash
./gradlew clean build
```

## Automated Testing

Run all automated tests:

```powershell
.\gradlew.bat test
```

The project uses JUnit 5 and Mockito for automated testing.

Test source files are maintained separately under:

```text
src/test/java/com/airtribe/trustdesk/
```

## Code Coverage Report

The project uses JaCoCo for code coverage reporting.

Generate the report:

```powershell
.\gradlew.bat clean test
```

Open the HTML report:

```text
build/reports/jacoco/test/html/index.html
```

## Project Structure

```text
trustdesk/
|
├── src/
|   |
|   ├── main/
|   |   |
|   |   ├── java/com/airtribe/trustdesk/
|   |   |   |
|   |   |   ├── ai/
|   |   |   ├── approval/
|   |   |   ├── auth/
|   |   |   ├── knowledge/
|   |   |   ├── ticket/
|   |   |   └── toolaction/
|   |   |
|   |   └── resources/
|   |       └── application.properties
|   |
|   └── test/
|       └── java/com/airtribe/trustdesk/
|
├── build.gradle
├── settings.gradle
└── README.md
```

## Security and Safety Principles

- AI responses are grounded in retrieved knowledge.
- Prompt injection attempts are checked using safety guardrails.
- Malicious knowledge content is detected.
- Unsupported responses can be escalated.
- Sensitive actions require human approval.
- Approved refund review actions do not directly process payments.

## Project Status

TrustDesk backend includes ticket management, AI triage, knowledge management, RAG-based answer generation, safety guardrails, approval workflows, tool actions, AI tracing, and evaluation functionality.

Automated tests and JaCoCo coverage reporting are configured.

## License

This project was developed as part of an AI Software Engineering learning program.
