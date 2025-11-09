# Sales Conversion Tracker

A Spring Boot application that tracks and analyzes sales conversion data from affiliate landing pages by consuming the Juno e-commerce data API.

## Prerequisites
- Java 17 or higher
- Maven 3.5.x or higher
- Juno API application running locally on port 8081 (clone from [GitHub](https://github.com/ElgarsU/juno))

## Quick Start
1. Clone and build the repository.
   ```bash
   mvn clean install
   ```
2. Ensure the Juno API application is running on `http://localhost:8081`.
3. Run the application:
   ```bash
   mvn spring-boot:run
   ```
4. Access the application at `http://localhost:8082`.

The application will: 
1. Start on port 8082.
2. Fetch historical data from Juno API.
3. Begin polling for new actions every 5 minutes.

## API Documentation
### Access Swagger UI
Once the application is running, you can access the Swagger UI for API documentation at: http://localhost:8082/swagger-ui.html

### Available Endpoints
1. Get Conversion Rate
Returns convention rate for a specific landing page within a date range.

**Endpoint:** `GET /api/analytics/conversion-rate`

**Parameters:**
- `landingPageCode` (required): ID of the landing page.
- `startDate` (required): Start date in `YYYY-MM-DD` format.
- `endDate` (required): End date in `YYYY-MM-DD` format.

2. Get Total Commission
Returns total commission earned for a specific landing page within a date range.

**Endpoint:** `GET /api/analytics/commission`

**Parameters:**
- `landingPageCode` (required): ID of the landing page.
- `startDate` (required): Start date in `YYYY-MM-DD` format.
- `endDate` (required): End date in `YYYY-MM-DD` format.

3. Get Product Conversions
Returns conversion rates for all products within a date range.

**Endpoint:** `GET /api/analytics/product-conversions`

**Parameters:**
- `startDate` (required): Start date in `YYYY-MM-DD` format.
- `endDate` (required): End date in `YYYY-MM-DD` format.

## Technology Stack
- Spring Boot 3.5
- Java 17
- H2 Database
- Maven
- Spring Data JPA
- WebFlux WebClient
- Lombok
- Springdoc OpenAPI

## Testing
Run tests using Maven:
```bash
   mvn test
  ```

### Manual Testing with Swagger
1. Start both Juno and Sales Conversion Tracker applications.
2. Open Swagger UI at `http://localhost:8082/swagger-ui.html`.
3. Use the provided endpoints to test functionality.

### Database Inspection
The application uses an in-memory H2 database. You can inspect the database at `http://localhost:8082/h2-console` with the following credentials:
- JDBC URL: `jdbc:h2:file:./data/conversions`
- Username: `sa`
- Password: (leave blank)

