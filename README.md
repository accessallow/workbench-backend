# Workbench Backend

A Spring Boot 3 REST API with stateless JWT authentication and role-based access control, serving the Workbench Angular frontend.

![Java](https://img.shields.io/badge/Java-17-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT-6DB33F?logo=springsecurity&logoColor=white)
![H2](https://img.shields.io/badge/H2-database-1E5BA8)
![Swagger](https://img.shields.io/badge/OpenAPI-Swagger%20UI-85EA2D?logo=swagger&logoColor=black)

> Frontend: [workbench-frontend](https://github.com/accessallow/workbench-frontend) (Angular 18)

## Overview

Workbench Backend (2025) is the API half of a full-stack starter: a clean, minimal Spring Boot 3 service
that shows how to wire Spring Security 6 with JSON Web Tokens end to end. Users log in with email and
password, receive a signed JWT carrying their roles, and call protected endpoints that are authorised
per role (`ROLE_USER`, `ROLE_ADMIN`). It is intended as a reusable foundation for internal tools and
dashboards.

## Features

- **JWT login** – `POST /api/auth/login` authenticates through Spring's `AuthenticationManager` and
  returns an HS256-signed token (1-day expiry) with a `roles` claim.
- **Stateless request filter** – `JwtAuthenticationFilter` validates the bearer token, loads the user
  and populates the `SecurityContext` on each request.
- **Role-based authorisation** – `/api/admin/**` for admins, `/api/user/**` for users and admins,
  `/api/public/**` and `/api/auth/**` open.
- **User management** – admins can list users and create users or admins; passwords are hashed with
  BCrypt.
- **Spring Data JPA + H2** – file-based H2 database (`./data/demo-db`) with schema auto-update and the
  H2 web console enabled.
- **OpenAPI / Swagger UI** – springdoc with a `bearerAuth` security scheme, so tokens can be tried
  directly from the browser.
- **CORS** pre-configured for the Angular dev server on `http://localhost:4200`.

## Tech Stack

| Layer        | Technology                                       |
| ------------ | ------------------------------------------------ |
| Language     | Java 17                                          |
| Framework    | Spring Boot 3.2.5 (Web, Data JPA, Security)       |
| Auth         | JJWT 0.11.5, BCrypt                              |
| Database     | H2 (file mode)                                   |
| API docs     | springdoc-openapi 2.3 (Swagger UI)               |
| Build        | Maven                                            |

## Architecture

```mermaid
flowchart LR
    FE["workbench-frontend<br/>Angular 18"] -- "POST /api/auth/login" --> AC[AuthController]
    AC -- JWT --> FE
    FE -- "Authorization: Bearer JWT" --> F[JwtAuthenticationFilter]
    F --> SC["SecurityFilterChain<br/>role rules"]
    SC --> UC[UserController]
    SC --> ADC[AdminController]
    UC & ADC --> R[(UserRepository<br/>H2)]
```

## Project Structure

```
src/main/java/com/example/demo/
├── DemoApplication.java
├── config/       SecurityConfig, JwtAuthenticationFilter, CorsConfig, SwaggerConfig
├── controller/   AuthController, AdminController, UserController, PublicController
├── dto/          AuthRequest, AuthResponse
├── model/        User (JPA entity with an element collection of roles)
├── repository/   UserRepository
├── service/      CustomUserDetailsService
└── util/         JwtUtil (token generation, parsing, validation)
src/main/resources/application.properties
```

## Getting Started

**Prerequisites:** JDK 17+, Maven 3.9+.

```bash
mvn spring-boot:run
```

The API starts on `http://localhost:8080`.

| Tool        | URL                                     |
| ----------- | --------------------------------------- |
| Swagger UI  | http://localhost:8080/swagger-ui.html   |
| OpenAPI     | http://localhost:8080/v3/api-docs       |
| H2 console  | http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/demo-db`, user `sa`) |

Creating users and admins through the API requires an admin token. For a fresh database, add the
first admin through the H2 console (a `users` row with a BCrypt-hashed password, plus a `ROLE_ADMIN` row in
`user_roles`).

Then log in:

```bash
curl -X POST http://localhost:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"email":"admin@example.com","password":"secret"}'
# -> {"token":"eyJhbGciOiJIUzI1NiJ9..."}

curl http://localhost:8080/api/user/info -H "Authorization: Bearer <token>"
```

## API Endpoints

| Method | Endpoint                   | Access        | Description                            |
| ------ | -------------------------- | ------------- | -------------------------------------- |
| POST   | `/api/auth/login`          | Public        | Authenticate, returns `{ token }`      |
| GET    | `/api/public`              | Public        | Public test endpoint / health check    |
| GET    | `/api/user/info`           | USER, ADMIN   | Greets the authenticated user          |
| GET    | `/api/admin/dashboard`     | ADMIN         | Admin test endpoint                    |
| GET    | `/api/admin/users`         | ADMIN         | List all users                         |
| POST   | `/api/admin/create_user`   | ADMIN         | Create a user with `ROLE_USER`         |
| POST   | `/api/admin/create_admin`  | ADMIN         | Create a user with `ROLE_ADMIN`        |

## Notes

The signing key is generated in memory at startup, so tokens are invalidated whenever the server
restarts. For anything beyond local use, load the key from configuration, and restrict the H2 console.

---

Built by [Pankaj Tiwari](https://github.com/accessallow) · [Portfolio](https://accessallow.github.io)
