# 🎓 Educational CRM System — Spring Boot

[![Java](https://img.shields.io/badge/Java-17-orange)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-brightgreen)](https://spring.io/projects/spring-boot)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)](https://www.mysql.com/)
[![JWT](https://img.shields.io/badge/Auth-JWT-yellow)](https://jwt.io/)
[![License](https://img.shields.io/badge/License-MIT-purple)](LICENSE)

A **production-grade, enterprise-level CRM backend** for educational institutions built with Spring Boot 3, Spring Security 6, JWT authentication, and MySQL.

---

## 📋 Table of Contents

- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Architecture](#-architecture)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [API Documentation](#-api-documentation)
- [Role & Permission Matrix](#-role--permission-matrix)
- [Environment Variables](#-environment-variables)
- [Deployment](#-deployment)

---

## ✨ Features

- 🔐 **JWT Authentication** — Access token + Refresh token flow
- 👥 **4-tier RBAC** — SUPER_ADMIN → ADMIN → STAFF → STUDENT
- 🔒 **BCrypt password hashing** (strength 12)
- 📄 **Pagination & sorting** on all list endpoints
- ✅ **Input validation** with detailed error responses
- 🛡️ **Ownership enforcement** — staff can only access their assigned students
- 📦 **Soft delete** via `is_active` flag
- 🕵️ **Audit fields** — `createdBy`, `updatedBy`, `createdAt`, `updatedAt`
- 🌐 **CORS configured**
- 📝 **SLF4J logging** throughout
- ⚙️ **Dev & Prod profiles** with externalized config

---

## 🛠 Tech Stack

| Layer        | Technology                      |
|--------------|---------------------------------|
| Language     | Java 17                         |
| Framework    | Spring Boot 3.2.0               |
| Security     | Spring Security 6 + JWT (JJWT)  |
| ORM          | Spring Data JPA / Hibernate     |
| Database     | MySQL 8                         |
| Mapping      | ModelMapper 3                   |
| Validation   | Jakarta Bean Validation         |
| Boilerplate  | Lombok                          |
| Build Tool   | Maven                           |

---

## 🏗 Architecture

```
Controller → Service → Repository → MySQL
               ↑
           DTOs (Request / Response)
               ↑
        Security (JWT Filter → UserDetails)
```

**Layer responsibilities:**

| Layer       | Responsibility                               |
|-------------|----------------------------------------------|
| Controller  | HTTP request/response, input validation       |
| Service     | Business logic, ownership checks             |
| Repository  | Data access via Spring Data JPA              |
| DTO         | API contract isolation (no entity exposure)  |
| Security    | JWT parsing, role enforcement                |

---

## 📁 Project Structure

```
src/main/java/com/crm/
├── EducationalCrmApplication.java
├── config/
│   ├── AppConfig.java              # ModelMapper + AuditorAware
│   ├── SecurityConfig.java         # Spring Security filter chain
│   └── DataInitializer.java        # Seeds SUPER_ADMIN on startup
├── controller/
│   ├── AuthController.java
│   ├── AdminController.java
│   ├── StaffController.java
│   └── StudentController.java
├── dto/
│   ├── request/
│   │   ├── LoginRequest.java
│   │   ├── RefreshTokenRequest.java
│   │   ├── CreateStaffRequest.java
│   │   ├── CreateStudentRequest.java
│   │   └── UpdateStudentRequest.java
│   └── response/
│       ├── ApiResponse.java
│       ├── AuthResponse.java
│       ├── UserResponse.java
│       ├── StaffResponse.java
│       └── StudentResponse.java
├── entity/
│   ├── Role.java                   # SUPER_ADMIN, ADMIN, STAFF, STUDENT
│   ├── User.java
│   ├── Staff.java
│   ├── Student.java
│   └── RefreshToken.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   ├── ResourceNotFoundException.java
│   ├── DuplicateEmailException.java
│   ├── UnauthorizedException.java
│   └── TokenRefreshException.java
├── repository/
│   ├── UserRepository.java
│   ├── StaffRepository.java
│   ├── StudentRepository.java
│   └── RefreshTokenRepository.java
├── security/
│   ├── JwtUtils.java
│   ├── JwtAuthenticationFilter.java
│   ├── CustomUserDetails.java
│   └── CustomUserDetailsService.java
└── service/
    ├── AuthService.java
    ├── AdminService.java
    ├── StaffService.java
    ├── StudentService.java
    └── impl/
        ├── AuthServiceImpl.java
        ├── AdminServiceImpl.java
        ├── StaffServiceImpl.java
        └── StudentServiceImpl.java
```

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8.0+

### 1. Clone the repository

```bash
git clone https://github.com/your-username/educational-crm.git
cd educational-crm
```

### 2. Set up MySQL

```sql
CREATE DATABASE educational_crm;
```

### 3. Configure environment

Copy and edit the properties file:

```bash
cp src/main/resources/application.properties src/main/resources/application-local.properties
```

Update `DB_USERNAME`, `DB_PASSWORD`, and `JWT_SECRET` accordingly (see [Environment Variables](#-environment-variables)).

### 4. Run the application

```bash
mvn spring-boot:run
```

The server starts on **http://localhost:8080**.

On first startup, a **SUPER_ADMIN** is seeded automatically:

| Field    | Value               |
|----------|---------------------|
| Email    | superadmin@crm.com  |
| Password | SuperAdmin@123      |

> ⚠️ **Change this password immediately in production.**

---

## 📡 API Documentation

All endpoints are prefixed with `/api/v1`.

### 🔑 Auth

| Method | Endpoint           | Access  | Description          |
|--------|--------------------|---------|----------------------|
| POST   | `/auth/login`      | Public  | Login & get tokens   |
| POST   | `/auth/refresh`    | Public  | Refresh access token |
| POST   | `/auth/logout`     | Any     | Invalidate session   |

**Login Request:**
```json
{
  "email": "superadmin@crm.com",
  "password": "SuperAdmin@123"
}
```

**Login Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "accessToken": "eyJ...",
    "refreshToken": "uuid-string",
    "tokenType": "Bearer",
    "email": "superadmin@crm.com",
    "role": "SUPER_ADMIN",
    "name": "Super Admin"
  }
}
```

---

### 🛠 Admin

> Requires role: `ADMIN` or `SUPER_ADMIN`
> Header: `Authorization: Bearer <accessToken>`

| Method | Endpoint                                      | Description              |
|--------|-----------------------------------------------|--------------------------|
| POST   | `/admin/create-staff`                         | Create a staff member    |
| POST   | `/admin/create-student`                       | Create a student         |
| GET    | `/admin/students?page=0&size=10&sortBy=id`    | Get all students (paged) |
| GET    | `/admin/staff?page=0&size=10`                 | Get all staff (paged)    |
| PATCH  | `/admin/users/{userId}/deactivate`            | Soft-delete a user       |
| PATCH  | `/admin/students/{studentId}/assign-staff/{staffId}` | Assign staff to student |

---

### 👩‍🏫 Staff

> Requires role: `STAFF`

| Method | Endpoint                    | Description                          |
|--------|-----------------------------|--------------------------------------|
| GET    | `/staff/students`           | Get own assigned students (paged)    |
| PUT    | `/staff/student/{id}`       | Update student academic data         |

> Staff can only access students **assigned to them**. Attempting to update another staff's student returns `403 Forbidden`.

---

### 🎓 Student

> Requires role: `STUDENT`

| Method | Endpoint           | Description         |
|--------|--------------------|---------------------|
| GET    | `/student/profile` | View own profile    |

---

### Standard API Response Format

All responses follow this envelope:

```json
{
  "success": true | false,
  "message": "Human-readable message",
  "data": { ... } | null
}
```

**Validation error response:**
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "email": "Invalid email format",
    "password": "Password must be at least 6 characters"
  }
}
```

---

## 🔐 Role & Permission Matrix

| Operation                   | SUPER_ADMIN | ADMIN | STAFF | STUDENT |
|-----------------------------|:-----------:|:-----:|:-----:|:-------:|
| Login / Refresh             | ✅          | ✅    | ✅    | ✅      |
| Create ADMIN                | ✅          | ❌    | ❌    | ❌      |
| Create STAFF                | ✅          | ✅    | ❌    | ❌      |
| Create STUDENT              | ✅          | ✅    | ❌    | ❌      |
| View all students           | ✅          | ✅    | ❌    | ❌      |
| View assigned students only | ❌          | ❌    | ✅    | ❌      |
| Update student data         | ❌          | ❌    | ✅*   | ❌      |
| View own profile            | ❌          | ❌    | ❌    | ✅      |
| Deactivate user             | ✅          | ✅    | ❌    | ❌      |
| Assign staff to student     | ✅          | ✅    | ❌    | ❌      |

> \* Staff can only update students **assigned to them**.

---

## ⚙️ Environment Variables

| Variable                  | Default                        | Description                  |
|---------------------------|--------------------------------|------------------------------|
| `DB_URL`                  | `jdbc:mysql://localhost:3306/educational_crm` | MySQL JDBC URL |
| `DB_USERNAME`             | `root`                         | MySQL username               |
| `DB_PASSWORD`             | `root`                         | MySQL password               |
| `JWT_SECRET`              | (hardcoded fallback)           | HS256 secret (Base64 encoded)|
| `JWT_ACCESS_EXPIRY`       | `900000` (15 min)              | Access token TTL in ms       |
| `JWT_REFRESH_EXPIRY`      | `604800000` (7 days)           | Refresh token TTL in ms      |

---

## 🌐 Deployment

### AWS (Recommended)

| Component | Service       |
|-----------|---------------|
| Backend   | AWS EC2       |
| Database  | AWS RDS MySQL |
| Frontend  | AWS S3 + CloudFront |

### Run with production profile

```bash
java -jar educational-crm.jar \
  --spring.profiles.active=prod \
  --DB_URL=jdbc:mysql://<RDS_ENDPOINT>:3306/educational_crm \
  --DB_USERNAME=<username> \
  --DB_PASSWORD=<password> \
  --JWT_SECRET=<strong-base64-secret>
```

### Build JAR

```bash
mvn clean package -DskipTests
java -jar target/educational-crm-1.0.0.jar
```

---

## 🧪 Running Tests

```bash
mvn test
```

---

## 📌 Future Enhancements

- [ ] Multi-tenant (multi-institution) support
- [ ] File uploads via AWS S3
- [ ] Email notifications
- [ ] Reporting dashboard
- [ ] Rate limiting (Bucket4j)
- [ ] Swagger / OpenAPI documentation

---

## 📄 License

This project is licensed under the MIT License.
