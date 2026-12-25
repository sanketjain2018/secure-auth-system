<div align="center">

# 🔐 SecureAuth System

### Authentication and authorization backend with JWT, email verification and role-based access

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-Auth-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)

[Features](#-features) • [Architecture](#️-architecture) • [Quick Start](#-quick-start) • [API](#-api-reference) • [Roadmap](#️-roadmap)

</div>

---

## ✨ Features

| | Area | Highlights |
|---|---|---|
| 🔑 | **Authentication** | Registration, login, logout, JWT access tokens, refresh token rotation |
| 📧 | **Email verification** | Expiring, single-use tokens sent through Brevo, with resend |
| 🔄 | **Password recovery** | Single-use reset links that expire in 15 minutes |
| 🛡️ | **Access control** | `USER` and `ADMIN` roles with protected endpoints |
| 👥 | **User management** | View, update, enable or disable users and change roles |

### 🔒 Security Highlights

- Passwords are hashed with **BCrypt**.
- Verification and reset tokens are generated securely and hashed with **SHA-256**.
- Sessions are **stateless**, using JWT with Spring Security.
- Requests are validated and errors are handled globally.

## 🏗️ Architecture

```mermaid
flowchart LR
    C["💻 Client / Postman"] --> SEC["🛡️ Spring Security<br/>JWT"]
    SEC --> CTRL["Controllers"]
    CTRL --> SVC["Services"]
    SVC --> REPO["Repositories"]
    REPO --> DB[("🐬 MySQL")]
    SVC --> MAIL["📧 Brevo API"]
```

### Authentication flow

```mermaid
sequenceDiagram
    actor U as User
    participant A as API
    participant D as MySQL
    participant B as Brevo

    U->>A: Register
    A->>D: Save user
    A->>B: Send verification email
    B-->>U: Verification link
    U->>A: Verify email
    U->>A: Login
    A-->>U: Access + refresh tokens
    U->>A: Call protected API
    U->>A: Refresh
    A-->>U: Rotated tokens
    U->>A: Logout
    A->>D: Revoke refresh token
```

### Password recovery flow

```mermaid
flowchart LR
    A["Forgot password"] --> B["Generate token"]
    B --> C["Store token hash"]
    C --> D["Email reset link"]
    D --> E["Validate token"]
    E --> F["Update password"]
    F --> G["Mark token used"]
```

## 🛠️ Tech Stack

| Layer | Technologies |
|---|---|
| **Backend** | Java 21, Spring Boot 4.2.0 |
| **Security** | Spring Security, JWT, BCrypt |
| **Data** | MySQL 8.0, Spring Data JPA, Hibernate |
| **Email** | Brevo API |
| **Tooling** | Maven, Postman, Spring Tool Suite |

## 🚀 Quick Start

**Prerequisites:** JDK 21, Maven 3.9+, MySQL 8.0+, Git and Postman.

**1. Clone**

```bash
git clone https://github.com/YOUR_GITHUB_USERNAME/secure-auth-system.git
cd secure-auth-system
```

**2. Create the database**

```sql
CREATE DATABASE secure_auth_db;
```

**3. Set environment variables**

| Variable | Purpose |
|---|---|
| `DB_USERNAME` | MySQL username |
| `DB_PASSWORD` | MySQL password |
| `JWT_SECRET` | JWT signing secret |
| `BREVO_API_KEY` | Brevo API key |
| `BREVO_SENDER_EMAIL` | Sender email address |

**4. Build and run**

```bash
mvn clean install
mvn spring-boot:run
```

The API runs at `http://localhost:8080` 🎉

<details>
<summary><b>Configuration in <code>application.properties</code></b></summary>

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/secure_auth_db
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update

jwt.secret=${JWT_SECRET}

brevo.api.url=https://api.brevo.com/v3/smtp/email
brevo.api.key=${BREVO_API_KEY}

app.email.sender=${BREVO_SENDER_EMAIL}
```

Additional JWT, email verification and password reset settings are required. See `application.properties` for the complete configuration.

</details>

> [!WARNING]
> Never commit real API keys, database passwords or JWT secrets.

## 🔗 API Reference

Base URL: `http://localhost:8080`

### Authentication

| Method | Endpoint | Description |
|:---:|---|---|
| `POST` | `/api/auth/register` | Register a new user |
| `POST` | `/api/auth/login` | Log in |
| `POST` | `/api/auth/refresh` | Refresh access token |
| `POST` | `/api/auth/logout` | Revoke refresh token |
| `GET` | `/api/auth/verify-email` | Verify email address |
| `POST` | `/api/auth/resend-verification` | Resend verification email |
| `POST` | `/api/auth/forgot-password` | Request password reset |
| `POST` | `/api/auth/reset-password` | Reset password |

### User

| Method | Endpoint | Description |
|:---:|---|---|
| `GET` | `/api/user/profile` | Logged-in user's profile |
| `GET` | `/api/user/dashboard` | User dashboard |

### Admin (`ADMIN` role only)

| Method | Endpoint | Description |
|:---:|---|---|
| `GET` | `/api/admin/dashboard` | Admin dashboard |
| `GET` | `/api/admin/users` | List users |
| `GET` | `/api/admin/users/{id}` | Get user by ID |
| `PUT` | `/api/admin/users/{id}` | Update user |
| `PATCH` | `/api/admin/users/{id}/status` | Enable or disable account |
| `PATCH` | `/api/admin/users/{id}/role` | Change role |

## 🧪 API Testing

All REST APIs are tested with Postman, covering registration, verification, login, token rotation, logout, password reset, user management and role-based authorization. The collection will be available in the `postman/` directory.

## 📂 Project Structure

```text
secure-auth-system/
├── src/main/
│   ├── java/in/sj/secureauth/
│   │   ├── config/          # Application and security setup
│   │   ├── controller/      # REST endpoints
│   │   ├── dto/
│   │   │   ├── auth/        # Auth requests and responses
│   │   │   └── error/       # Error responses
│   │   ├── entity/          # JPA entities
│   │   ├── exception/       # Error handling
│   │   ├── repository/      # Database access
│   │   ├── security/        # JWT and security components
│   │   └── service/         # Business logic
│   └── resources/
│       └── application.properties
├── docs/
├── postman/
├── pom.xml
└── README.md
```

## 🗺️ Roadmap

- [ ] Login rate limiting
- [ ] Account lockout after repeated failures
- [ ] Authentication audit logging
- [ ] Refresh token revocation after password changes
- [ ] Swagger / OpenAPI documentation
- [ ] Docker deployment
- [ ] CI/CD pipeline
- [ ] React frontend

## 👨‍💻 Author

Developed as a Java Spring Boot backend portfolio project.

## 📄 License

This project is intended for educational and portfolio purposes.

---

<div align="center">

⭐ **Star this repo if you found it useful!**

</div>
