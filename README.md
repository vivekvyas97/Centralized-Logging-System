# Centralized Logging System

A distributed, event-driven logging system built with Java 21, Spring Boot, and reactive programming. Features microservices architecture with Docker orchestration for scalable log collection, processing, and querying.

## 🏗️ Architecture

```
┌─────────────────┐     TCP/UDP      ┌──────────────────┐     HTTP      ┌─────────────┐
│ Client Services │ ───────────────> │  Log Collector   │ ───────────> │ Log Server  │
│  (Linux/Win)    │   JSON Logs      │  - Parse         │  POST /ingest│ - Store     │
│  - Generate     │                  │  - Validate      │              │ - Query API │
│  - Send Logs    │                  │  - Enrich        │              │ - Metrics   │
└─────────────────┘                  │  - Forward       │              └─────────────┘
                                     └──────────────────┘
```

## 📁 Project Structure

```
centralized-logging-system/
├── pom.xml                          # Parent POM (Java 21, Spring Boot 3.2.0)
├── docker-compose.yml               # Production deployment
├── docker-compose.dev.yml           # Development deployment
├── scripts/                         # Build and deployment scripts
│   ├── build.sh / build.bat
│   ├── start.sh / start.bat
│   └── stop.sh / stop.bat
├── client-service/                  # Port 8081
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
├── log-collector/                   # Port 9090, TCP/UDP 5140
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/
└── log-server/                      # Port 8080
    ├── Dockerfile
    ├── pom.xml
    └── src/
```

## 🎯 Features

- ✅ **Event-Driven Architecture** - Reactive streams with Spring WebFlux
- ✅ **Bounded Concurrency** - Worker pools with backpressure handling
- ✅ **TCP/UDP Log Collection** - Non-blocking network I/O with Reactor Netty
- ✅ **Intelligent Parsing** - Extracts structured data from raw logs
- ✅ **Blacklist Enrichment** - Real-time threat detection
- ✅ **RESTful Query API** - Flexible filtering and sorting
- ✅ **Metrics & Monitoring** - Real-time statistics per service
- ✅ **Docker Orchestration** - Multi-container deployment
- ✅ **Comprehensive Testing** - Unit tests for all components

## 📦 Microservices

### 1. **client-service** (Port: 8081)
Simulates log generation for Linux and Windows systems.
- Generates realistic logs every 1-2 seconds
- Supports: Linux (syslog, login/logout audit), Windows (login/logout audit)
- Sends logs via TCP/UDP in JSON format
- Metrics: Total logs generated, logs by category

### 2. **log-collector** (Port: 9090, TCP/UDP: 5140)
Collects, parses, enriches, and forwards logs.
- Listens on TCP/UDP port 5140
- Parses logs to extract: timestamp, category, username, hostname, severity, IP
- Enriches with blacklist checking (usernames/IPs)
- Forwards to log-server via HTTP
- Bounded worker pool (10 workers) with queue (1000 capacity)
- Metrics: Total received/processed/forwarded, logs by category/severity

### 3. **log-server** (Port: 8080)
Stores and provides query API for logs.
- **POST /ingest** - Accept logs from collector
- **GET /logs** - Query with filters (service, level, username, blacklisted)
- **GET /metrics** - Service statistics
- File-based storage with thread-safe operations
- Metrics: Total logs, logs by category/severity

## 🚀 Quick Start

### Prerequisites
- **Docker** and **Docker Compose** (recommended)
- **Java 21+** and **Maven 3.6+** (for local development)

### Option 1: Docker (Recommended)

**Development Mode** (2 clients):
```bash
docker-compose -f docker-compose.dev.yml up --build -d
```

**Production Mode** (4 clients):
```bash
docker-compose up --build -d
```

**View logs:**
```bash
docker-compose logs -f
```

**Stop services:**
```bash
docker-compose down
```

**Stop and remove volumes:**
```bash
docker-compose down -v
```

### Option 2: Local Development (Without Docker)

**Build all modules:**
```bash
mvn clean install
```

**Run services in separate terminals:**

**Terminal 1 - Log Server:**
```bash
cd log-server
mvn spring-boot:run
```

**Terminal 2 - Log Collector:**
```bash
cd log-collector
mvn spring-boot:run
```

**Terminal 3 - Client Service (Linux):**
```bash
cd client-service
mvn spring-boot:run -Dspring-boot.run.arguments="--client.os-type=linux"
```

**Terminal 4 - Client Service (Windows):**
```bash
cd client-service
mvn spring-boot:run -Dspring-boot.run.arguments="--client.os-type=windows"
```

## 📊 Monitoring & Health Checks

### Service Health
```bash
# Log Server
curl http://localhost:8080/metrics

# Log Collector
curl http://localhost:9090/metrics

# Client Service
curl http://localhost:8081/metrics
```

### Docker Container Status
```bash
docker-compose ps
docker-compose logs -f [service-name]
```

## 🔌 API Usage

### Metrics Endpoints (Working)

**Log Server Metrics:**
```bash
curl http://localhost:8080/metrics
```

**Example Response:**
```json
{
  "totalLogsReceived": 1523,
  "logsByCategory": {
    "login.audit": 512,
    "logout.audit": 498,
    "syslog": 513
  },
  "logsBySeverity": {
    "INFO": 1200,
    "WARN": 250,
    "ERROR": 73
  }
}
```

**Log Collector Metrics:**
```bash
curl http://localhost:9090/metrics
```

**Example Response:**
```json
{
  "totalLogsReceived": 1520,
  "totalLogsProcessed": 1518,
  "totalLogsForwarded": 1515,
  "logsByCategory": {
    "login.audit": 510,
    "logout.audit": 495,
    "syslog": 513
  },
  "logsBySeverity": {
    "INFO": 1198,
    "WARN": 249,
    "ERROR": 68
  },
  "status": "running"
}
```

### Verify System is Working

**Check all services are healthy:**
```bash
docker-compose -f docker-compose.dev.yml ps
```

**View live logs being generated:**
```bash
# Client generating logs
docker logs client-service-linux-dev --tail 10 -f

# Collector receiving logs
docker logs log-collector-dev --tail 10 -f

# Server ingesting logs
docker logs log-server-dev --tail 10 -f
```

**Check stored logs:**
```bash
# Count logs in storage
docker exec log-server-dev wc -l /app/data/logs.json

# View recent logs
docker exec log-server-dev tail -5 /app/data/logs.json
```

## ⚙️ Configuration

### Environment Variables

#### Client Service
| Variable | Description | Default |
|----------|-------------|---------|
| `LOG_COLLECTOR_HOST` | Log collector hostname | localhost |
| `LOG_COLLECTOR_PORT` | Log collector port | 5140 |
| `CLIENT_OS_TYPE` | OS type (linux/windows) | linux |
| `CLIENT_HOSTNAME` | Client hostname | localhost |

#### Log Collector
| Variable | Description | Default |
|----------|-------------|---------|
| `LOG_SERVER_URL` | Log server URL | http://localhost:8080 |
| TCP/UDP Port | Listener port | 5140 |
| HTTP API Port | REST API port | 9090 |

#### Log Server
| Variable | Description | Default |
|----------|-------------|---------|
| HTTP API Port | REST API port | 8080 |
| Storage | Storage type | File-based (data/logs.json) |

### Docker Compose Configuration

The system includes two compose files:
- **docker-compose.yml** - Production with 4 client instances (2 Linux, 2 Windows)
- **docker-compose.dev.yml** - Development with 2 client instances (1 Linux, 1 Windows)

## 🧪 Testing

### Run all tests
```bash
mvn test
```

### Run tests for specific module
```bash
cd log-server
mvn test
```

### Test Coverage
- Unit tests for log generators (Linux/Windows)
- Parser tests for log extraction
- Blacklist service tests
- Repository tests with file storage
- Controller tests with WebFlux

## 🐳 Docker Details

### Multi-Stage Builds
Each service uses multi-stage Docker builds:
1. **Build stage**: Maven with Java 21 to compile
2. **Runtime stage**: Minimal JRE Alpine image

### Networking
- All services run on `centralized-logging-network` bridge network
- Services communicate using container names (DNS resolution)
- Health checks ensure proper startup order

### Volumes
- `log-data`: Persistent storage for log-server data

### Health Checks
Each service includes health checks via `/metrics` endpoint:
- Interval: 30s
- Timeout: 10s
- Retries: 3
- Start period: 40s

## 🔧 Troubleshooting

### Logs not appearing
```bash
# Check if all services are running
docker-compose ps

# View service logs
docker-compose logs log-collector
docker-compose logs log-server

# Check network connectivity
docker network inspect centralized-logging-network
```

### Port conflicts
If ports 8080, 9090, or 5140 are in use, modify `docker-compose.yml`:
```yaml
ports:
  - "8081:8080"  # Map to different host port
```

### Performance issues
Adjust JVM memory in `docker-compose.yml`:
```yaml
environment:
  - JAVA_OPTS=-Xmx1g -Xms512m
```

### Clear all data
```bash
docker-compose down -v
rm -rf data/
```

## 📋 Requirements

- **Java 21+**
- **Maven 3.6+**
- **Spring Boot 3.2.0**
- **Docker & Docker Compose** (for containerized deployment)

## 🏆 Project Highlights

- **Event-Driven**: Reactive streams with bounded concurrency
- **Scalable**: Horizontal scaling of client services
- **Resilient**: Backpressure handling and retry logic
- **Observable**: Comprehensive metrics per service
- **Production-Ready**: Docker orchestration with health checks
- **Well-Tested**: Unit tests for all critical components

## 📄 License

MIT License
