# Backend – sCardRecall
This module provides the centralized backend service for the sCardRecall platform.
It handles authentication, data persistence, and recall scheduling using multiple spaced repetition algorithms.

## Responsibilities
- Provide RESTful APIs for all clients
- Handle authentication and authorization using JWT
- Manage flashcards, decks, and review sessions
- Execute recall scheduling logic using pluggable algorithms
- Persist learning progress and review history

## Recall Algorithms
The backend supports multiple spaced repetition algorithms, including:

- Leitner System
- SM-2 (SuperMemo)
- Experimental and future algorithms

Recall algorithms are implemented in an isolated and interchangeable manner.

## Algorithm Design
The recall engine follows a strategy-based design.
Each algorithm implements a common interface and can be extended independently.

## Module Structure
- `audit/`
- `authentication/`
- `setting/`
- `user/`
- `notification/`
- `schedule/`
- `...`

## Tech Stack
- Java 21
- Spring Boot
- Spring Security (JWT)
- Spring Data JPA
- PostgreSQL
- Docker & Docker Compose

## Running Locally
The backend service can be run either using Docker Compose (recommended) or directly via Maven.

### Prerequisites
- Java 21
- Docker & Docker Compose
- PostgreSQL (only required if running without Docker)

### Running with Docker Compose (Recommended)
Docker Compose starts the backend service along with required infrastructure services such as the database.

1. Navigate to the project root directory:
   ```bash
   cd sCardRecall
   ```

2. Start the services:
   ```bash
   docker-compose up
   ```

3. The backend API will be available at:
   ```
   http://localhost:8080
   ```

Docker volumes are used to persist database data between restarts.

### Running Without Docker (Local Development)

1. Navigate to the backend module:
   ```bash
   cd backend
   ```

2. Configure the database connection in `application.yml`
   or provide the required environment variables.

3. Run the application using Maven:
   ```bash
   ./mvnw spring-boot:run
   ```

4. The backend API will be available at:
   ```
   http://localhost:8080
   ```

### Environment Configuration
The backend supports configuration via environment variables.

Common variables include:

- `APP_URL`
- `MAIL_HOST`
- `MAIL_USERNAME`
- `JWT_ISSUER`
- `...`

When using Docker Compose, these values can be provided via a `.env` file.

---

### Generating JWT Keys

The backend uses an RSA key pair for JWT signing and verification. You must generate the private and public keys before running the application if they are not already available.

#### Prerequisites

Install OpenSSL and ensure that the openssl command is available in your terminal.

####  Generate the RSA Key Pair

Run the following commands from the project root directory:

```bash
mkdir -p config

# Generate a 2048-bit RSA private key
openssl genrsa -out config/jwt-private.pem 2048

# Extract the corresponding public key
openssl rsa -in config/jwt-private.pem \
-pubout -out config/jwt-public.pem
```

These commands generate the following files:

- config/jwt-private.pem: Used to sign JWTs. Keep this file secret and never commit it to version control.
- config/jwt-public.pem: Used to verify JWT signatures. This file can be committed to the repository if needed.

#### Verify the Keys

You can verify that the private key is valid with:

```bash
openssl rsa -in config/jwt-private.pem -check -noout
```

You can also inspect the public key with:

```bash
openssl pkey -pubin -in config/jwt-public.pem -text -noout
```

#### Security Notes
- Generate your own key pair for local development. 
- Never share or commit the private key. 
- Use separate key pairs for development, testing, and production. 
- If the private key is exposed, generate a new key pair and replace the corresponding public key wherever it is used to verify tokens. 
- Ensure that the generated key format is compatible with the JWT implementation configured in the application.

---

## Development Status
🚧 This module is under active development.
Core domain models and authentication are implemented.
Recall algorithms and advanced features are being added incrementally.

---

## Notes
- The backend is designed to be client-agnostic.
- All recall logic is handled server-side.