# Microservices Discovery with Docker Compose

A simple microservices architecture demonstrating service discovery using Docker Compose's built-in DNS.

## Quick Start

```bash
docker-compose up --build
```

Access the API Gateway at: `http://localhost:8080`

## Architecture

```
┌─────────────────────────────────────────┐
│           Client (Browser/API)          │
└────────────────┬────────────────────────┘
                 │
                 │ HTTP :8080
                 ▼
┌─────────────────────────────────────────┐
│          API Gateway (Port 8080)        │
│  - Routes requests to services          │
│  - Single entry point                   │
└────────┬────────────────────────────────┘
         │
         │ Docker Network DNS
         │
    ┌────┴────────────────────┐
    │                         │
    ▼                         ▼
┌───────────────┐    ┌─────────────────┐
│ User Service  │    │ Product Service │
│  (Port 8080)  │    │   (Port 8080)   │
│  - Manage     │    │   - Manage      │
│    users      │    │     products    │
└───────────────┘    └─────────────────┘
```

## Services

- **API Gateway** (localhost:8080) - Entry point for all requests
- **User Service** (user-service:8080) - User management
- **Product Service** (product-service:8080) - Product catalog

## Testing Endpoints

### Users

```bash
# Get all users
curl http://localhost:8080/api/users

# Get user by ID
curl http://localhost:8080/api/users/1

# Create user
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@example.com","role":"USER"}'
```

### Products

```bash
# Get all products
curl http://localhost:8080/api/products

# Get product by ID
curl http://localhost:8080/api/products/1

# Create product
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Monitor","description":"4K","price":399.99,"stock":30}'
```

## How Service Discovery Works

1. Docker Compose creates a network for all services
2. Each service name becomes a hostname (DNS)
3. API Gateway uses service names to communicate:
   - `http://user-service:8080`
   - `http://product-service:8080`
4. Docker's DNS resolves service names to container IPs

## Commands

```bash
# Start services
docker-compose up --build

# Stop services
docker-compose down

# View logs
docker-compose logs -f

# Rebuild and restart
docker-compose up --build --force-recreate
```

## For Complete Documentation

See [PROJECT-GUIDE.md](PROJECT-GUIDE.md) for:
- Detailed architecture explanation
- Service discovery deep dive
- Complete API documentation
- Troubleshooting guide
- Next steps and enhancements

## Technologies

- Spring Boot 3.2.0
- Java 17
- Docker & Docker Compose
- Spring WebFlux (API Gateway)
- Gradle

## Requirements

- Docker
- Docker Compose
- 4GB RAM minimum
