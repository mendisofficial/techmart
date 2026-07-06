# TechMart Enterprise Modernization Prototype

Jakarta EE e-commerce prototype for the BCD I final assessment. It demonstrates JAX-RS, EJB session beans, JMS, MDB, JPA, asynchronous processing, MySQL integration, and performance metrics.

## Tech Stack

- Java 17
- Jakarta EE 10
- Maven WAR project
- Payara Server 6 Full or Payara 7 Full
- MySQL 8.4 in Docker
- Adminer for database GUI
- JAX-RS REST API
- JPA entities
- EJB stateless, stateful, and singleton beans
- JMS queue/topic and message-driven beans
- JUnit 5 tests
- Postman and JMeter support files

## Project Structure

```text
src/main/java/lk/techmart
├── config      # JAX-RS, datasource, JMS, CORS
├── dto         # REST request/response classes
├── ejb         # Session beans and business exceptions
├── entity      # JPA entities
├── messaging   # JMS producer and MDB consumers
└── resource    # JAX-RS REST endpoints

database/init   # MySQL schema and seed data
docker/mysql    # MySQL Dockerfile
docs/postman    # Postman collection
docs/jmeter     # JMeter load-test plan
```

## 1. Start MySQL And Adminer

Open Docker Desktop first, then run this from the `techmart` folder:

```bash
docker compose up -d --build
```

Check containers:

```bash
docker compose ps
```

Adminer opens at:

```text
http://localhost:8081
```

Adminer login:

```text
System: MySQL
Server: mysql
Username: techmart
Password: techmart123
Database: techmart_db
```

MySQL from your Mac is available at:

```text
Host: localhost
Port: 3306
Database: techmart_db
Username: techmart
Password: techmart123
```

If you need a clean database:

```bash
docker compose down -v
docker compose up -d --build
```

## 2. Open In IntelliJ Ultimate

1. Open IntelliJ Ultimate.
2. Choose **Open**.
3. Select this folder:
4. Wait for Maven import/reload.
5. Make sure the Project SDK is **Java 17**.

## 3. Configure Payara In IntelliJ

Use **Payara Server Full**, not Web Profile.

1. Go to **IntelliJ IDEA → Settings → Build, Execution, Deployment → Application Servers**.
2. Click `+`.
3. Select **GlassFish Server** if Payara is not listed.
4. Select your Payara installation folder, for example:

```text
/users/[username]/payara6
```

5. Go to **Run → Edit Configurations**.
6. Click `+`.
7. Choose **GlassFish Server → Local**.
8. Set:

```text
Server: Payara/GlassFish
Domain: domain1
URL: http://localhost:8080
JRE: Java 17
```

9. In **Deployment**, add:

```text
techmart-enterprise:war exploded
```

10. Run the configuration.

## 4. Important Payara MySQL Driver Note

The project includes MySQL Connector/J as a runtime dependency. If Payara still says it cannot load `com.mysql.cj.jdbc.MysqlDataSource`, copy the connector JAR into the Payara domain library and restart Payara.

The JAR is downloaded by Maven here after a build:

```text
.m2/repository/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar
```

Copy it to:

```text
/Applications/payara6/glassfish/domains/domain1/lib/
```

Then restart Payara:

```bash
/Applications/payara6/bin/asadmin restart-domain
```

## 5. Build The Project

From IntelliJ:

```text
Maven panel → Lifecycle → clean → package
```

From Terminal if Maven is installed:

```bash
mvn clean package
```

If `mvn` is not installed, use IntelliJ's bundled Maven:

```bash
"/Applications/IntelliJ IDEA.app/Contents/plugins/maven/lib/maven3/bin/mvn" -Dmaven.repo.local=.m2/repository clean package
```

Generated WAR:

```text
target/techmart-enterprise.war
```

## 6. Run The App

Start MySQL first:

```bash
docker compose up -d
```

Then run the Payara configuration in IntelliJ.

Open:

```text
http://localhost:8080/techmart-enterprise/
```

Health check:

```text
http://localhost:8080/techmart-enterprise/api/health
```

## 7. Main API Endpoints

```text
GET  /techmart-enterprise/api/health
GET  /techmart-enterprise/api/products
GET  /techmart-enterprise/api/products/low-stock
POST /techmart-enterprise/api/products
POST /techmart-enterprise/api/products/{id}/restock
GET  /techmart-enterprise/api/orders
POST /techmart-enterprise/api/orders
GET  /techmart-enterprise/api/orders/{id}
POST /techmart-enterprise/api/orders/{id}/process-now
GET  /techmart-enterprise/api/metrics
POST /techmart-enterprise/api/metrics/reset
```

Example order request:

```json
{
  "customerName": "Nimali Perera",
  "customerEmail": "nimali@example.com",
  "customerPhone": "+94771234567",
  "items": [
    {
      "productId": 1,
      "quantity": 1
    }
  ]
}
```

## 8. Testing

Run unit tests:

```bash
mvn test
```

Or with IntelliJ bundled Maven:

```bash
"/Applications/IntelliJ IDEA.app/Contents/plugins/maven/lib/maven3/bin/mvn" -Dmaven.repo.local=.m2/repository test
```

Current automated tests cover:

- Product stock reservation
- Overselling rejection
- Low-stock detection
- Performance metric recording

Postman collection:

```text
docs/postman/techmart.postman_collection.json
```

JMeter plan:

```text
docs/jmeter/techmart-load-test.jmx
```

Use JMeter to run the **10 Concurrent Users** thread group and take a screenshot of the Summary Report for the assignment test report.

## 9. Troubleshooting

If port `3306` is already used by another MySQL installation, stop that MySQL service or change the Docker port mapping in `compose.yaml`.

If the app cannot connect to MySQL, confirm Docker is running and Adminer can log in with:

```text
Server: mysql
Username: techmart
Password: techmart123
Database: techmart_db
```

If Payara deploys but the API fails, check the Payara server log for datasource/JMS errors first.
