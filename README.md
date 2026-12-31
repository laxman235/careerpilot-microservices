# CareerPilot Microservices

CareerPilot is a Java 21 and Spring Boot microservices platform for career guidance, job discovery, resume building and AI-powered recommendations.

## Overview

The platform is designed as a set of independently deployable services that help users explore careers, manage their profiles and resumes, search for jobs and receive personalised recommendations.

## Tech Stack

- Java 21
- Spring Boot 3
- Spring Cloud (API Gateway, service discovery and configuration)
- Spring Security with JWT
- Spring Data JPA
- MySQL / PostgreSQL
- Redis for caching
- Apache Kafka for event-driven communication
- Docker and Docker Compose
- Maven
- JUnit, Mockito and Testcontainers

## Planned Services

- **API Gateway** — single entry point, routing and cross-cutting concerns
- **Auth Service** — registration, login and JWT-based security
- **User Profile Service** — user profiles, skills and preferences
- **Resume Service** — resume creation, parsing and management
- **Job Service** — job listings, search and applications
- **Recommendation Service** — AI-powered job and career recommendations
- **Notification Service** — email and in-app notifications

## Architecture

Each service owns its own data and communicates through REST APIs and asynchronous events. The API Gateway routes requests to services discovered through the service registry, with centralised configuration and observability across the system.

## Getting Started

Prerequisites: Java 21, Maven and Docker.

```bash
git clone https://github.com/laxman235/careerpilot-microservices.git
cd careerpilot-microservices
```

Build and run instructions for each service will be added as the services are implemented.

## Roadmap

- [ ] Project scaffolding and shared configuration
- [ ] Auth and user profile services
- [ ] Resume and job services
- [ ] Recommendation and notification services
- [ ] Docker Compose setup, CI/CD and deployment

## Author

Built by [laxman235](https://github.com/laxman235).
