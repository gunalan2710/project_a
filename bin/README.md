# TypeBot Java - Chatbot Builder

A Spring Boot implementation of TypeBot chatbot builder.

## Quick Start

### With Docker
```bash
docker-compose up -d
```

### Without Docker
```bash
# Install PostgreSQL and Redis
# Set environment variables
mvn spring-boot:run
```

## Access

- Application: http://localhost:8080
- Prometheus: http://localhost:8080/actuator/prometheus

## API Endpoints

- `GET /api/v1/chatbots` - Get all chatbots
- `POST /api/v1/chatbots` - Create chatbot
- `GET /api/v1/chatbots/{id}` - Get chatbot
- `PUT /api/v1/chatbots/{id}` - Update chatbot
- `DELETE /api/v1/chatbots/{id}` - Delete chatbot

## Features

✓ Visual chatbot builder
✓ Real-time chat execution
✓ Analytics and results tracking
✓ Multi-user support
✓ REST API
✓ Docker containerization

## Technology Stack

- Java 17
- Spring Boot 3
- PostgreSQL
- Redis
- Docker

