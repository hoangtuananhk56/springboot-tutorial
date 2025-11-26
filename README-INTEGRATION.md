# Spring Boot Tutorial with MySQL, Redis, and Kafka

This project demonstrates a Spring Boot application integrated with MySQL, Redis, and Kafka.

## Prerequisites

Before running this application, you need to have the following installed and running:

### 1. MySQL
- Install MySQL Server
- Create a database (it will be auto-created if you keep the config):
  ```sql
  CREATE DATABASE springboot_tutorial;
  ```
- Update credentials in `src/main/resources/application.properties` if needed:
  ```properties
  spring.datasource.username=root
  spring.datasource.password=root
  ```

### 2. Redis
- Install Redis and start the server:
  ```bash
  # Windows (using Redis for Windows or WSL)
  redis-server
  
  # Default port: 6379
  ```

### 3. Kafka
- Download and install Apache Kafka
- Start Zookeeper:
  ```bash
  # Windows
  .\bin\windows\zookeeper-server-start.bat .\config\zookeeper.properties
  
  # Linux/Mac
  bin/zookeeper-server-start.sh config/zookeeper.properties
  ```
- Start Kafka Server:
  ```bash
  # Windows
  .\bin\windows\kafka-server-start.bat .\config\server.properties
  
  # Linux/Mac
  bin/kafka-server-start.sh config/server.properties
  ```

## Running the Application

### Option 1: Using Maven
```bash
mvn clean install
mvn spring-boot:run
```

### Option 2: Using Maven Wrapper
```bash
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```

### Option 3: Using IDE
- Open the project in your IDE
- Run `SpringbootTutorialApplication.java`

## Features

### MySQL Integration
- Persistent data storage for products
- Automatic table creation with JPA/Hibernate
- CRUD operations

### Redis Integration
- Caching layer for improved performance
- 10-minute TTL (Time-To-Live) for cached data
- Automatic cache invalidation on updates/deletes

### Kafka Integration
- Event-driven architecture
- Product events published on create/update/delete operations
- Consumer listening for product events
- Topic: `product-events`

## API Endpoints

### Get All Products
```
GET http://localhost:8080/api/v1/products
```

### Get Product by ID
```
GET http://localhost:8080/api/v1/products/{id}
```

### Create Product
```
POST http://localhost:8080/api/v1/products
Content-Type: application/json

{
  "productName": "iPhone 15",
  "productYear": 2024,
  "price": 999.99,
  "url": "https://example.com/iphone15"
}
```

### Update Product
```
PUT http://localhost:8080/api/v1/products/{id}
Content-Type: application/json

{
  "productName": "iPhone 15 Pro",
  "productYear": 2024,
  "price": 1199.99,
  "url": "https://example.com/iphone15pro"
}
```

### Delete Product
```
DELETE http://localhost:8080/api/v1/products/{id}
```

### Search by Product Name
```
GET http://localhost:8080/api/v1/products/search?name={productName}
```

## How It Works

1. **MySQL**: All product data is persisted in MySQL database
2. **Redis**: 
   - First request fetches from MySQL and caches in Redis
   - Subsequent requests are served from Redis (faster)
   - Cache expires after 10 minutes
   - Cache is invalidated on updates/deletes
3. **Kafka**:
   - When a product is created/updated/deleted, an event is published to Kafka
   - The Kafka consumer listens and logs these events
   - Can be extended for notifications, analytics, etc.

## Configuration

Edit `src/main/resources/application.properties` to configure:

- **MySQL**: Database URL, username, password
- **Redis**: Host, port, TTL
- **Kafka**: Bootstrap servers, consumer group, topics

## Testing

You can test the caching behavior:
1. Create a product
2. Get the product (will fetch from MySQL and cache in Redis)
3. Get the same product again (will be served from Redis - faster)
4. Check console for Kafka messages

## Project Structure

```
src/main/java/com/example/apidemo/Springboot/tutorial/
├── Config/
│   ├── KafkaConfig.java         # Kafka configuration and topic setup
│   └── RedisConfig.java         # Redis template configuration
├── Controllers/
│   └── ProductController.java   # REST API endpoints
├── Models/
│   └── Product.java             # Product entity
├── Repositories/
│   └── ProductRepository.java   # JPA repository
├── Services/
│   ├── ProductService.java      # Business logic with caching
│   ├── KafkaProducerService.java # Kafka event publisher
│   └── KafkaConsumerService.java # Kafka event consumer
└── SpringbootTutorialApplication.java
```

## Troubleshooting

### MySQL Connection Error
- Ensure MySQL is running
- Check credentials in `application.properties`
- Verify database exists or enable auto-creation in the URL

### Redis Connection Error
- Ensure Redis server is running on port 6379
- Test with: `redis-cli ping` (should return PONG)

### Kafka Connection Error
- Ensure Zookeeper is running
- Ensure Kafka server is running on port 9092
- Check Kafka logs for errors

## Next Steps

You can extend this project by:
- Adding authentication/authorization
- Implementing pagination for product listing
- Adding more Kafka topics for different events
- Implementing distributed caching with Redis Cluster
- Adding monitoring with Actuator and Prometheus
- Implementing API documentation with Swagger/OpenAPI
