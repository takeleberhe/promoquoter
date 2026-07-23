# Promoquoter

## Overview

This is a Spring Boot Maven project for a promotion quote engine. The actual project root is the inner folder `promoquoter/promoquoter`.

## Important note

This repository contains a nested Maven project. The actual project root is the inner folder named `promoquoter`, which contains `pom.xml`, `src/`, and the Maven wrapper scripts.

## Prerequisites

- Java 21
- Git
- A shell such as PowerShell, Bash, or CMD

## Clone and open the project

Clone the repository from GitHub or your Git host:

```bash
git clone <repo-url>
```

Open the nested project folder in your IDE:

```text
<cloned-repo>/promoquoter
```

## Build and run

### Using the Maven wrapper

From a terminal inside the nested `promoquoter` folder:

```bash
cd <cloned-repo>/promoquoter
./mvnw spring-boot:run
```

On Windows PowerShell or CMD, use:

```powershell
cd <cloned-repo>\promoquoter
.\mvnw spring-boot:run
```

### Build a jar

```bash
cd <cloned-repo>/promoquoter
./mvnw clean package
```

Then run the generated jar:

```bash
java -jar target/promoquoter-0.0.1-SNAPSHOT.jar
```

## Default application URL

The app starts on:

```text
http://localhost:8080
```

## Available API endpoints

### Create a product

POST `/products`

Example request body:

```json
{
  "name": "Example Product",
  "price": 1999,
  "category": "ELECTRONICS",
  "stock": 100
}
```

### Create a promotion

POST `/promotions`

Example request body:

```json
{
  "name": "Holiday Discount",
  "type": "PERCENTAGE",
  "category": "ELECTRONICS",
  "discount": 10,
  "customerSegment": "RETAIL"
}
```

### Quote a cart

POST `/cart/quote`

Example request body:

```json
{
  "customerSegment": "RETAIL",
  "items": [
    {
      "productId": 1,
      "quantity": 2
    }
  ]
}
```

### Confirm a cart

POST `/cart/confirm`

Example request body is the same as `/cart/quote`.

Optional header:

```text
Idempotency-Key: <some-unique-value>
```

## Notes

- The application name is configured as `promoquoter` in `src/main/resources/application.properties`.
- The project package root is `com.example.promoquoter`.
- If you see `promoquoter` twice in paths, that is because the folder structure is nested: outer workspace folder + inner project folder.
