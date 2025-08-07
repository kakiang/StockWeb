# StockWeb

Stock Management API built with Spring Boot and PostgreSQL, testing uses Testcontainers. (This is Mr Sonko's class project)

## Getting Started

### Prerequisites

- Java 21+
- PostgreSQL

### Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/kakiang/StockWeb.git
   cd StockWeb
   ```

2. **Configure Database:**

   - For PostgreSQL:
     Edit `src/main/resources/application.properties` to set your PostgreSQL credentials.
     No additional configuration needed.

3. **Build and Run:**
   ```bash
   ./mvnw spring-boot:run
   ```
   
   Skip tests
   ```bash
   ./mvnw spring-boot:run -Dmaven.test.skip=true
   ```

   Or to build:
   ```bash
   ./mvnw clean package
   java -jar target/StockWeb-0.0.1-SNAPSHOT.jar
   ```

## Project Structure

- `src/main/java` - Application source code.
- `src/main/resources` - Configuration files (e.g., `application.properties`).
- `src/test/java` - Test classes.
- `pom.xml` - Maven dependencies and plugins.

## Dependencies

- `spring-boot-starter-web` - REST API support
- `spring-boot-starter-data-jpa` - JPA and database support
- `postgresql` - PostgreSQL driver (runtime)
- `lombok` - Reduces boilerplate code
- `spring-boot-devtools` - Hot reloading for development
- `spring-boot-starter-test` - Testing support
- `spring-boot-testcontainers` -  Testing support (lightweight services in containers)

## API Endpoints
> - `GET http://localhost:8080/api/categories`
> - `GET http://localhost:8080/api/categories/{id}`
> - `GET http://localhost:8080/api/categories/{id}/with-products`
> - `POST http://localhost:8080/api/categories`
> - `PUT http://localhost:8080/api/categories/{id}`
> - `DELETE http://localhost:8080/api/categories/{id}`
> - `GET http://localhost:8080/api/produits`
> - `GET http://localhost:8080/api/produits/{id}`
> - `POST http://localhost:8080/api/produits`
> - `PUT http://localhost:8080/api/produits/{id}`
> - `DELETE http://localhost:8080/api/produits/{id}`

## License

...
