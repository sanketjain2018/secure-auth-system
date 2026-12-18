# SecureAuth System

A secure authentication and authorization backend application built using Java 21, Spring Boot, Spring Security, JWT and MySQL.

SecureAuth System demonstrates real-world authentication features, including user registration, email verification, JWT authentication, refresh token rotation, role-based access control, user management and password recovery.

## Project Overview

SecureAuth System is a RESTful backend application designed to provide secure user authentication and authorization.

It uses Spring Security for access control, JWT for stateless authentication, BCrypt for password encryption, MySQL for persistent storage and Brevo for transactional emails.

## Features

### Authentication
- User registration
- Secure password encryption using BCrypt
- User login
- JWT access token generation
- Refresh token generation and rotation
- User logout
- Protected REST APIs

### Email Verification
- Secure verification token generation
- SHA-256 token hashing
- Email verification through Brevo
- Verification token expiration
- Resend verification email
- Single-use verification tokens

### Password Management
- Forgot password functionality
- Password reset email
- Secure password reset token generation
- SHA-256 token hashing
- 15-minute token expiration
- Single-use reset tokens
- Password update using BCrypt

### Role-Based Access Control
- USER role
- ADMIN role
- Admin-only endpoints
- Role-based API authorization

### User Management
- View all users
- View user details
- Update user information
- Enable or disable user accounts
- Change user roles
- User dashboard
- Admin dashboard

### Security
- Spring Security
- JWT authentication
- BCrypt password hashing
- Secure random token generation
- SHA-256 token hashing
- Stateless session management
- Request validation
- Global exception handling

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 4.2.0 | Backend framework |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database operations |
| Hibernate | ORM |
| MySQL 8.0 | Database |
| JWT | Token-based authentication |
| BCrypt | Password encryption |
| Brevo API | Transactional emails |
| Maven | Build management |
| Postman | REST API testing |
| Spring Tools Suite | Development IDE |

## Project Architecture

```text
secure-auth-system
│
├── src
│   └── main
│       ├── java
│       │   └── in.sj.secureauth
│       │       │
│       │       ├── config
│       │       ├── controller
│       │       ├── dto
│       │       │   ├── auth
│       │       │   └── error
│       │       ├── entity
│       │       ├── exception
│       │       ├── repository
│       │       ├── security
│       │       └── service
│       │
│       └── resources
│           └── application.properties
│
├── docs
├── postman
├── .gitignore
├── pom.xml
└── README.md
```

## REST API Documentation

Base URL:

```text
http://localhost:8080
```

### 1. Authentication APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a new user |
| POST | `/api/auth/login` | Authenticate user |
| POST | `/api/auth/refresh` | Refresh access token |
| POST | `/api/auth/logout` | Revoke refresh token |

### 2. Email Verification APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/auth/verify-email` | Verify email address |
| POST | `/api/auth/resend-verification` | Resend verification email |

### 3. Password Recovery APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/forgot-password` | Request password reset |
| POST | `/api/auth/reset-password` | Reset account password |

### 4. User APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/user/profile` | Get logged-in user profile |
| GET | `/api/user/dashboard` | Get user dashboard |

### 5. Admin APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/admin/dashboard` | Get admin dashboard |
| GET | `/api/admin/users` | Get all users |
| GET | `/api/admin/users/{id}` | Get user by ID |
| PUT | `/api/admin/users/{id}` | Update user |
| PATCH | `/api/admin/users/{id}/status` | Update account status |
| PATCH | `/api/admin/users/{id}/role` | Change user role |

## Database Configuration

Create a MySQL database:

```sql
CREATE DATABASE secure_auth_db;
```

Configure your database credentials using environment variables.

Required environment variables:

```text
DB_USERNAME
DB_PASSWORD
JWT_SECRET
BREVO_API_KEY
BREVO_SENDER_EMAIL
```

Configure the following properties in `application.properties`:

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

Additional JWT, email verification and password reset configuration is required. See `application.properties` for the complete configuration.

**Never commit actual API keys, database passwords or JWT secrets.**

## Application Setup

### Prerequisites

Install the following:

- Java JDK 21
- Maven 3.9+
- MySQL 8.0+
- Git
- Postman

### Step 1: Clone Repository

```bash
git clone https://github.com/YOUR_GITHUB_USERNAME/secure-auth-system.git
```

### Step 2: Open Project

Open the project in Spring Tool Suite or your preferred Java IDE.

### Step 3: Configure MySQL

Create the database:

```sql
CREATE DATABASE secure_auth_db;
```

### Step 4: Configure Environment Variables

Set the required database, JWT and Brevo environment variables.

### Step 5: Build Project

```bash
mvn clean install
```

### Step 6: Run Application

```bash
mvn spring-boot:run
```

Application URL:

```text
http://localhost:8080
```

## API Testing

Postman is used to test all REST APIs.

The Postman collection will be available in the `postman` directory.

Testing includes:

- User registration
- Login and JWT generation
- Email verification
- Refresh token rotation
- Logout
- Forgot password
- Password reset
- User profile
- User dashboard
- Admin dashboard
- User management
- Role-based authorization

## Authentication Flow

```text
             User Registration
                    |
                    v
              Save User in DB
                    |
                    v
             Send Verification Email
                    |
                    v
              Verify Email
                    |
                    v
                 Login
                    |
                    v
            Generate JWT Tokens
                    |
                    v
           Access Protected APIs
                    |
                    v
             Refresh / Logout
```

## Password Recovery Flow

```text
             Forgot Password
                    |
                    v
             Enter Email Address
                    |
                    v
          Generate Secure Reset Token
                    |
                    v
           Store Token Hash in DB
                    |
                    v
          Send Reset Email via Brevo
                    |
                    v
             Validate Reset Token
                    |
                    v
             Update User Password
                    |
                    v
             Mark Token as Used
```

## Future Enhancements

- Login attempt rate limiting
- Account lockout after repeated failures
- Authentication audit logging
- Refresh token revocation after password changes
- API documentation using Swagger/OpenAPI
- Docker deployment
- CI/CD integration
- Frontend integration using React

## Author

Developed as a Java Spring Boot backend portfolio project.

## License

This project is intended for educational and portfolio purposes.
