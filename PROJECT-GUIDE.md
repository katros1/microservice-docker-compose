# Microservices Discovery with Docker Compose - Complete Guide

## Project Overview

This project demonstrates microservices architecture using Docker Compose for service discovery. It consists of three services:

1. **API Gateway** (Port 8080) - Entry point for all client requests
2. **User Service** (Internal Port 8080) - Manages user data
3. **Product Service** (Internal Port 8080) - Manages product data

## Architecture Explanation

### Service Discovery Mechanism

Docker Compose provides built-in DNS-based service discovery through:

**Automatic DNS Resolution**
- Docker creates a default bridge network for all services
- Each service name becomes a resolvable hostname within the network
- Services communicate using service names as hostnames (e.g., `http://user-service:8080`)

**Network Isolation**
- All services run on a custom network named `microservices-network`
- Only API Gateway exposes ports to the host machine
- User Service and Product Service are only accessible within the Docker network

**Configuration Pattern**
```yaml
services:
  user-service:
    url: http://user-service:8080
  product-service:
    url: http://product-service:8080
```

The service names (`user-service`, `product-service`) are automatically resolved by Docker's internal DNS to the correct container IP addresses.

## Component Details

### API Gateway

**Purpose:** Acts as a single entry point for all client requests and routes them to appropriate microservices

**Technology Stack:**
- Spring Boot with WebFlux (reactive programming)
- WebClient for non-blocking HTTP calls

**Key Components:**

1. **WebClientConfig**
   - Creates WebClient beans for each downstream service
   - Configures base URLs using service names from Docker network
   - Injected properties from application.yml

2. **GatewayController**
   - Exposes RESTful endpoints to clients
   - Routes requests to User Service and Product Service
   - Uses reactive programming (Mono/Flux) for efficient handling

**Routing Flow:**
```
Client → API Gateway (8080) → User Service (user-service:8080)
                           → Product Service (product-service:8080)
```

### User Service

**Purpose:** Manages user-related operations

**Data Model:**
- User: id, name, email, role

**Endpoints:**
- GET /users - Retrieve all users
- GET /users/{id} - Retrieve user by ID
- POST /users - Create new user
- GET /users/health - Health check

**Implementation:**
- In-memory storage using ArrayList
- Pre-populated with 3 sample users
- AtomicLong for thread-safe ID generation

### Product Service

**Purpose:** Manages product catalog operations

**Data Model:**
- Product: id, name, description, price, stock

**Endpoints:**
- GET /products - Retrieve all products
- GET /products/{id} - Retrieve product by ID
- POST /products - Create new product
- GET /products/health - Health check

**Implementation:**
- In-memory storage using ArrayList
- Pre-populated with 3 sample products
- AtomicLong for thread-safe ID generation

## Docker Compose Configuration

### Service Definitions

**api-gateway:**
- Builds from `./api-gateway` directory
- Exposes port 8080 to host machine
- Depends on user-service and product-service (starts after them)

**user-service:**
- Builds from `./user-service` directory
- Only exposes port internally within Docker network
- No external port mapping (not accessible from host directly)

**product-service:**
- Builds from `./product-service` directory
- Only exposes port internally within Docker network
- No external port mapping (not accessible from host directly)

### Network Configuration

```yaml
networks:
  microservices-network:
    driver: bridge
```

Creates an isolated network where:
- Services can communicate using service names
- Docker DNS automatically resolves service names to container IPs
- External access is only through the API Gateway

## How Service Discovery Works

### Step-by-Step Flow

1. **Container Startup:**
   - Docker Compose creates the `microservices-network`
   - Each service is assigned an IP address within this network
   - Docker's internal DNS server registers service names

2. **DNS Resolution:**
   - When API Gateway makes a request to `http://user-service:8080`
   - Docker DNS resolves `user-service` to the container's IP
   - Request is routed to the correct container

3. **Communication:**
   - API Gateway → Docker DNS → User Service Container
   - Response flows back through the same path
   - All communication happens within the Docker network

### Key Advantages

**Simplicity:**
- No external service registry required (like Eureka)
- No additional infrastructure to maintain
- Works out-of-the-box with Docker Compose

**Configuration:**
- Service URLs are static and predictable
- Environment-based configuration
- Easy to understand and debug

**Development:**
- Perfect for local development environments
- Quick startup and teardown
- Easy to add/remove services

### Limitations

**Static Configuration:**
- Service endpoints are hardcoded in configuration
- Cannot dynamically scale individual services
- No automatic load balancing

**Single Host:**
- All services must run on same Docker host
- Not suitable for distributed deployments
- Limited to Docker Compose capabilities

**No Health Checks:**
- No automatic health monitoring
- No circuit breaker patterns
- Manual service dependency management

## Request Flow Example

### Scenario: Get All Users

1. **Client Request:**
   ```
   GET http://localhost:8080/api/users
   ```

2. **API Gateway Receives Request:**
   - GatewayController handles `/api/users`
   - Calls userServiceClient (WebClient)

3. **Service Discovery:**
   - WebClient targets `http://user-service:8080/users`
   - Docker DNS resolves `user-service` to container IP

4. **User Service Processing:**
   - UserController receives request
   - UserService fetches data from in-memory store
   - Returns user list

5. **Response Path:**
   - User Service → API Gateway → Client
   - Reactive stream (Flux) handles data flow

### Complete Request Chain:

```
Client (Browser/Postman)
    ↓
API Gateway Container (localhost:8080)
    ↓
Docker Network DNS Resolution
    ↓
User Service Container (user-service:8080)
    ↓
In-Memory Data Store
    ↓
Response flows back through same chain
```

## Project Structure

```
microservices-discovery-demo/
├── api-gateway/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/demo/gateway/
│   │       │   ├── ApiGatewayApplication.java
│   │       │   ├── config/
│   │       │   │   └── WebClientConfig.java
│   │       │   └── controller/
│   │       │       └── GatewayController.java
│   │       └── resources/
│   │           └── application.yml
│   ├── Dockerfile
│   ├── build.gradle
│   └── settings.gradle
│
├── user-service/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/demo/user/
│   │       │   ├── UserServiceApplication.java
│   │       │   ├── controller/
│   │       │   │   └── UserController.java
│   │       │   ├── model/
│   │       │   │   └── User.java
│   │       │   └── service/
│   │       │       └── UserService.java
│   │       └── resources/
│   │           └── application.yml
│   ├── Dockerfile
│   ├── build.gradle
│   └── settings.gradle
│
├── product-service/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/demo/product/
│   │       │   ├── ProductServiceApplication.java
│   │       │   ├── controller/
│   │       │   │   └── ProductController.java
│   │       │   ├── model/
│   │       │   │   └── Product.java
│   │       │   └── service/
│   │       │       └── ProductService.java
│   │       └── resources/
│   │           └── application.yml
│   ├── Dockerfile
│   ├── build.gradle
│   └── settings.gradle
│
└── docker-compose.yml
```

## Running the Project

### Prerequisites

- Docker installed and running
- Docker Compose installed
- Java 17 (for local development)
- Gradle 8.5+ (for local development)

### Start All Services

```bash
cd microservices-discovery-demo
docker-compose up --build
```

The `--build` flag ensures Docker rebuilds images if code changes were made.

### Expected Output

You should see logs from all three services starting up:
```
api-gateway      | Started ApiGatewayApplication
user-service     | Started UserServiceApplication
product-service  | Started ProductServiceApplication
```

### Stop Services

```bash
docker-compose down
```

This stops and removes all containers but preserves the built images.

### Rebuild After Code Changes

```bash
docker-compose up --build
```

### View Service Logs

```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f api-gateway
docker-compose logs -f user-service
docker-compose logs -f product-service
```

## Testing the Services

### Using curl

**Get All Users:**
```bash
curl http://localhost:8080/api/users
```

**Get User by ID:**
```bash
curl http://localhost:8080/api/users/1
```

**Create New User:**
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Alice Brown",
    "email": "alice@example.com",
    "role": "USER"
  }'
```

**Get All Products:**
```bash
curl http://localhost:8080/api/products
```

**Get Product by ID:**
```bash
curl http://localhost:8080/api/products/1
```

**Create New Product:**
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Monitor",
    "description": "4K Monitor",
    "price": 399.99,
    "stock": 30
  }'
```

**Health Checks:**
```bash
curl http://localhost:8080/api/health
```

### Using Postman

1. Import the following endpoints:
   - GET: `http://localhost:8080/api/users`
   - GET: `http://localhost:8080/api/users/{id}`
   - POST: `http://localhost:8080/api/users`
   - GET: `http://localhost:8080/api/products`
   - GET: `http://localhost:8080/api/products/{id}`
   - POST: `http://localhost:8080/api/products`

2. Set Content-Type header to `application/json` for POST requests

3. Test the request flow through API Gateway

## Verifying Service Discovery

### Check DNS Resolution

1. Enter API Gateway container:
```bash
docker exec -it api-gateway sh
```

2. Test DNS resolution:
```bash
ping user-service
ping product-service
```

You should see the container IPs being resolved.

### Inspect Network

```bash
docker network inspect microservices-discovery-demo_microservices-network
```

This shows all containers connected to the network and their IP addresses.

### Direct Service Access (Not Recommended in Production)

For debugging, you can temporarily expose service ports:

```yaml
user-service:
  ports:
    - "8081:8080"  # Temporary for debugging
```

Then access directly: `http://localhost:8081/users`

## Troubleshooting

### Services Not Starting

**Check logs:**
```bash
docker-compose logs
```

**Common issues:**
- Port 8080 already in use: Stop other applications using this port
- Docker daemon not running: Start Docker Desktop
- Build failures: Check Java version and Gradle dependencies

### Service Discovery Not Working

**Verify network:**
```bash
docker network ls
docker network inspect microservices-discovery-demo_microservices-network
```

**Check service names in application.yml match docker-compose.yml**

**Restart services:**
```bash
docker-compose down
docker-compose up --build
```

### Connection Refused Errors

**Check if all services started:**
```bash
docker-compose ps
```

All services should show status as "Up"

**Check dependency order in docker-compose.yml:**
API Gateway depends_on user-service and product-service

### Performance Issues

**Increase Docker resources:**
- Docker Desktop → Settings → Resources
- Increase CPU and Memory allocation

**Check container resource usage:**
```bash
docker stats
```

## Key Learnings

### Docker Compose Service Discovery

1. **Automatic DNS:** Service names become hostnames automatically
2. **Network Isolation:** Services communicate securely within Docker network
3. **Simplicity:** No external service registry needed for basic scenarios
4. **Configuration Over Convention:** Service URLs are explicitly configured

### Microservices Patterns

1. **API Gateway Pattern:** Single entry point for all clients
2. **Service Isolation:** Each service has its own responsibility
3. **Reactive Programming:** Non-blocking communication for better performance
4. **Health Checks:** Monitor service availability

### Spring Boot Integration

1. **WebClient:** Reactive HTTP client for service-to-service communication
2. **Configuration Management:** Environment-based configuration with application.yml
3. **Dependency Injection:** Clean separation of concerns
4. **RESTful Design:** Standard HTTP methods and status codes

## Next Steps to Explore

### Add Database Persistence
- Integrate PostgreSQL or MySQL containers
- Use Spring Data JPA
- Implement proper data persistence

### Add Service Registry (Eureka)
- Compare Docker DNS with Eureka-based discovery
- Implement dynamic service registration
- Add client-side load balancing

### Implement API Gateway Features
- Request routing based on paths
- Load balancing across multiple instances
- Rate limiting and throttling
- Authentication and authorization

### Add Monitoring
- Integrate Prometheus for metrics
- Set up Grafana dashboards
- Implement distributed tracing with Zipkin

### Add Message Queue
- Integrate RabbitMQ or Kafka
- Implement event-driven communication
- Add asynchronous processing

### Implement Circuit Breaker
- Add Resilience4j
- Handle service failures gracefully
- Implement fallback mechanisms

### Container Orchestration
- Migrate to Kubernetes
- Implement horizontal scaling
- Add service mesh (Istio)

## Conclusion

This project demonstrates the fundamentals of microservices architecture using Docker Compose for service discovery. While Docker Compose DNS is perfect for development and small deployments, production systems typically require more robust solutions like Kubernetes with service meshes or dedicated service registries like Eureka.

The key takeaway is understanding how services discover and communicate with each other, which is fundamental to building scalable microservices architectures.
