# Development Environment Setup

This guide walks through setting up a local development environment.

## Installing Prerequisites

Install the following tools before cloning any repositories:

- Git
- Java 21 (Temurin distribution recommended)
- Node.js 20 LTS
- Docker Desktop

## Cloning and Running the Backend

Clone the backend repository and run it with Maven:

```bash
git clone git@example.com:snyder/backend.git
cd backend
mvn spring-boot:run
```

The backend starts on port 8080 by default. You can override the port with the `SERVER_PORT` environment variable.

## Cloning and Running the Frontend

Clone the frontend repository and start the Vite dev server:

```bash
git clone git@example.com:snyder/frontend.git
cd frontend
npm install
npm run dev
```

## Common Environment Variables

| Variable | Purpose | Default |
|---|---|---|
| MONGO_URI | MongoDB connection string | mongodb://localhost:27017/training_tracker |
| SERVER_PORT | Backend HTTP port | 8080 |
| VITE_API_BASE | Frontend API base URL | http://localhost:8080/api |

If a variable is not set, the default above is used automatically by the application.
