# Docker Setup Guide

This guide explains how to use Docker Compose to run MySQL, Redis, and Kafka for local development.

## Prerequisites

- Docker Desktop installed and running
- Docker Compose (included with Docker Desktop)

## Quick Start

### 1. Start All Services

```powershell
docker-compose up -d
```

This will start:
- **MySQL** on port `3306`
- **Redis** on port `6379`
- **Zookeeper** on port `2181`
- **Kafka** on port `9092`
- **Kafka UI** on port `8090` (optional monitoring tool)

### 2. Check Service Status

```powershell
docker-compose ps
```

All services should show as "Up" and "healthy".

### 3. View Logs

```powershell
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f mysql
docker-compose logs -f redis
docker-compose logs -f kafka
```

### 4. Stop All Services

```powershell
docker-compose down
```

### 5. Stop and Remove All Data

```powershell
docker-compose down -v
```

## Service Details

### MySQL
- **Host**: localhost
- **Port**: 3306
- **Database**: springboot_tutorial
- **Root Password**: root
- **User**: springuser
- **Password**: springpass

**Connection String:**
```
jdbc:mysql://localhost:3306/springboot_tutorial
```

**Connect via CLI:**
```powershell
docker exec -it springboot-mysql mysql -uroot -proot
```

### Redis
- **Host**: localhost
- **Port**: 6379
- **No password** (default)

**Connect via CLI:**
```powershell
docker exec -it springboot-redis redis-cli
```

**Test Redis:**
```powershell
docker exec -it springboot-redis redis-cli ping
# Should return: PONG
```

### Kafka
- **Host**: localhost
- **Port**: 9092 (for Spring Boot)
- **Port**: 29092 (alternative)
- **Zookeeper**: localhost:2181

**List Topics:**
```powershell
docker exec -it springboot-kafka kafka-topics --bootstrap-server localhost:9092 --list
```

**Create Topic (if not auto-created):**
```powershell
docker exec -it springboot-kafka kafka-topics --bootstrap-server localhost:9092 --create --topic product-events --partitions 3 --replication-factor 1
```

**Consume Messages:**
```powershell
docker exec -it springboot-kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic product-events --from-beginning
```

### Kafka UI
- **URL**: http://localhost:8090
- Web interface to monitor Kafka topics, messages, and consumers
- No authentication required

## Running Your Spring Boot Application

Once Docker services are running:

```powershell
mvn spring-boot:run
```

The application will connect to:
- MySQL at localhost:3306
- Redis at localhost:6379
- Kafka at localhost:9092

## Troubleshooting

### Services Not Starting

Check if ports are already in use:
```powershell
netstat -ano | findstr "3306"
netstat -ano | findstr "6379"
netstat -ano | findstr "9092"
```

### MySQL Connection Issues

Wait for MySQL to be fully initialized (check logs):
```powershell
docker-compose logs -f mysql
```

Look for: "mysqld: ready for connections"

### Kafka Not Ready

Kafka takes ~30 seconds to start. Check health:
```powershell
docker-compose ps kafka
```

### Reset Everything

If you encounter issues, reset all containers and volumes:
```powershell
docker-compose down -v
docker-compose up -d
```

## Useful Commands

### Restart a specific service
```powershell
docker-compose restart mysql
docker-compose restart redis
docker-compose restart kafka
```

### View resource usage
```powershell
docker stats
```

### Access container shell
```powershell
docker exec -it springboot-mysql bash
docker exec -it springboot-redis sh
docker exec -it springboot-kafka bash
```

### Export MySQL data
```powershell
docker exec springboot-mysql mysqldump -uroot -proot springboot_tutorial > backup.sql
```

### Import MySQL data
```powershell
docker exec -i springboot-mysql mysql -uroot -proot springboot_tutorial < backup.sql
```

## Production Notes

**This configuration is for local development only!**

For production, you should:
- Use environment variables for sensitive data
- Set up proper authentication for Redis
- Configure Kafka with multiple brokers
- Use persistent volumes with proper backup strategies
- Implement SSL/TLS encryption
- Set up monitoring and alerting
- Use managed services (AWS RDS, ElastiCache, MSK, etc.)

## Clean Up

Remove all containers, networks, and volumes:
```powershell
docker-compose down -v --remove-orphans
docker volume prune -f
```
