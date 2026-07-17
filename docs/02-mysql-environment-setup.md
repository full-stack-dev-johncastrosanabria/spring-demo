# 02 · MySQL Environment Setup

This project connects to MySQL. Because `spring.jpa.hibernate.ddl-auto` is set to
`none`, **the application will not create tables for you** — you must create the
schema yourself. This guide walks through it.

## 1. Install MySQL

| OS            | Command                                             |
| ------------- | --------------------------------------------------- |
| macOS (brew)  | `brew install mysql && brew services start mysql`   |
| Ubuntu/Debian | `sudo apt install mysql-server`                     |
| Windows       | Use the MySQL Installer from dev.mysql.com          |
| Any (Docker)  | see below                                           |

### Docker (fastest for local dev)

```bash
docker run --name spring-demo-mysql \
  -e MYSQL_ROOT_PASSWORD=secret \
  -e MYSQL_DATABASE=InterviewCleanApiDb \
  -p 3306:3306 \
  -d mysql:8
```

## 2. Create the database and table

The default connection URL points at a database named **`InterviewCleanApiDb`**.
Connect (`mysql -u root -p`) and run:

```sql
CREATE DATABASE IF NOT EXISTS InterviewCleanApiDb
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE InterviewCleanApiDb;

-- Column names match the @Column mappings in entity/Product.java exactly,
-- because the physical naming strategy is "standard" (no snake_case rewrite).
CREATE TABLE IF NOT EXISTS products (
    Id           BIGINT       NOT NULL AUTO_INCREMENT,
    Name         VARCHAR(255) NOT NULL,
    Description  VARCHAR(255) NULL,
    Price        DECIMAL(10,2) NOT NULL,
    Stock        INT          NOT NULL,
    CreatedAtUtc DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (Id)
);
```

> **Why `CreatedAtUtc` has a DEFAULT:** the entity marks that column
> `insertable = false, updatable = false`, so Hibernate never writes it. The
> database must supply the value — hence `DEFAULT CURRENT_TIMESTAMP`.

## 3. Configure the connection

The app reads settings from `src/main/resources/application.yaml`, which uses the
`${ENV_VAR:default}` pattern. You can either rely on the defaults or override via
environment variables (recommended — keeps secrets out of source control):

```yaml
spring:
  datasource:
    url: ${DB_URL:jdbc:mysql://localhost:3306/InterviewCleanApiDb?useSSL=false&serverTimezone=UTC}
    username: ${DB_USERNAME:root}
    password: ${DB_PASSWORD:}
```

Set them in your shell before starting the app:

```bash
export DB_URL="jdbc:mysql://localhost:3306/InterviewCleanApiDb?useSSL=false&serverTimezone=UTC"
export DB_USERNAME="root"
export DB_PASSWORD="secret"
```

There is also a checked-in `application-example.yaml` — copy it as a template for
new environments.

### Connection URL parameters explained

| Parameter          | Meaning                                                      |
| ------------------ | ----------------------------------------------------------- |
| `useSSL=false`     | Disables SSL for local dev. **Enable it in production.**     |
| `serverTimezone=UTC` | Prevents timezone drift between the JVM and MySQL.        |

## 4. Verify

```bash
./mvnw spring-boot:run
```

On success you will see Hibernate log the SQL (`show-sql: true`) and Tomcat start
on port 8080. Test it:

```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{"name":"Mouse","description":"Wireless","price":19.99,"stock":50}'

curl http://localhost:8080/api/products
```

## Troubleshooting

| Symptom                                             | Likely cause / fix                                              |
| --------------------------------------------------- | -------------------------------------------------------------- |
| `Communications link failure`                       | MySQL not running or wrong host/port.                          |
| `Access denied for user 'root'`                     | Wrong `DB_USERNAME` / `DB_PASSWORD`.                           |
| `Unknown database 'InterviewCleanApiDb'`            | You skipped `CREATE DATABASE` (step 2).                        |
| `Table 'products' doesn't exist`                    | `ddl-auto: none` — you must create the table yourself.        |
| `Unknown column 'Name'`                             | Column names must match the `@Column` names in the entity.    |
