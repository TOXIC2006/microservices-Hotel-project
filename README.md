# Hotel Microservices Project

A distributed hotel management system built with **Spring Boot**, **Spring Cloud**, **Netflix Eureka**, and **Spring Cloud Gateway**.

---

## 📐 Microservices Architecture Diagram

```mermaid
## 🏗️ Microservices Architecture

```mermaid
flowchart TD
    Client([👤 Client / Frontend / Postman])

    subgraph Infrastructure["☁️ Infrastructure & Management"]
        Gateway["🚪 API Gateway<br/>Port: 8084"]
        Eureka["🔎 Eureka Service Registry<br/>Port: 8761"]
        Config["⚙️ Config Server<br/>Port: 8085"]
    end

    subgraph Services["🧩 Microservices"]
        UserService["👤 User Service<br/>Port: 8081"]
        HotelService["🏨 Hotel Service<br/>Port: 8082"]
        RatingService["⭐ Rating Service<br/>Port: 8083"]
    end

    subgraph Data["🗄️ Data Layer"]
        DB_User[("🐬 MySQL<br/>microservices")]
        DB_Hotel[("🐬 MySQL<br/>hoteldb")]
        Cache[("⚡ Redis Cache")]
        DB_Rating[("🍃 MongoDB<br/>microservices")]
    end

    Client -->|"HTTP Requests"| Gateway

    Gateway -->|"/users/**"| UserService
    Gateway -->|"/Hotel/** /staff/**"| HotelService
    Gateway -->|"/Rating/**"| RatingService

    UserService -->|"RestTemplate"| RatingService
    UserService -->|"OpenFeign"| HotelService

    UserService --> DB_User
    HotelService --> DB_Hotel
    HotelService --> Cache
    RatingService --> DB_Rating

    UserService -.->|"Register / Discover"| Eureka
    HotelService -.->|"Register / Discover"| Eureka
    RatingService -.->|"Register / Discover"| Eureka
    Gateway -.->|"Register / Discover"| Eureka

    Gateway -.->|"Configuration"| Config
    UserService -.->|"Configuration"| Config
    HotelService -.->|"Configuration"| Config
    RatingService -.->|"Configuration"| Config

    classDef client fill:#24292f,stroke:#57606a,color:#fff,stroke-width:2px
    classDef gateway fill:#0969da,stroke:#0550ae,color:#fff,stroke-width:2px
    classDef infra fill:#6e7781,stroke:#24292f,color:#fff,stroke-width:2px
    classDef service fill:#1f883d,stroke:#116329,color:#fff,stroke-width:2px
    classDef database fill:#8250df,stroke:#6639ba,color:#fff,stroke-width:2px
    classDef cache fill:#bf8700,stroke:#9a6700,color:#fff,stroke-width:2px
    classDef config fill:#cf222e,stroke:#a40e26,color:#fff,stroke-width:2px

    class Client client
    class Gateway gateway
    class Eureka infra
    class Config config
    class UserService,HotelService,RatingService service
    class DB_User,DB_Hotel,DB_Rating database
    class Cache cache
```
```

```
                             +-------------------+
                             |  Client / Postman |
                             +-------------------+
                                       |
                                       v
                             +-------------------+
                             |    API Gateway    |  (Port: 8084)
                             +-------------------+
                              /        |        \
            /users/**        /         |         \        /Hotel/**
                            /  /Rating/**         \
                           v           v           v
                 +--------------+ +--------------+ +--------------+
                 | User Service | |Rating Service| | Hotel Service|
                 | (Port: 8081) | | (Port: 8083) | | (Port: 8082) |
                 +--------------+ +--------------+ +--------------+
                   |          |          ^                ^
      RestTemplate |          +----------+                |
                   +---------------- OpenFeign -----------+
                   |                     |                |
                   v                     v                v
              +----------+         +----------+     +----------+
              |  MySQL   |         | MongoDB  |     |  MySQL   |
              +----------+         +----------+     +----------+
                                                          |
                                                          v
                                                    +----------+
                                                    |  Redis   |
                                                    +----------+

  [ Eureka Service Registry : 8761 ]  <--->  [ Config Server : 8085 ]
```

---

## 🏗️ Services Overview

| Service | Directory | Port | Database / Cache | Description |
|---|---|:---:|---|---|
| **Service Registry** | `service registery` | `8761` | In-Memory | Eureka server for service discovery |
| **Config Server** | `configServer` | `8085` | Git Backend | Centralized configuration management |
| **API Gateway** | `ApiGateway` | `8084` | Stateless | Ingress point, load balancer & routing |
| **User Service** | `Userservice` | `8081` | MySQL (`microservices`) | User profile & ratings aggregator |
| **Hotel Service** | `hotel service` | `8082` | MySQL (`hoteldb`), Redis | Hotel details & staff management |
| **Rating Service** | `Rating service` | `8083` | MongoDB (`microservices`) | User reviews and hotel ratings |

---

## ⚡ Inter-Service Communication & Resilience

- **Routing:** API Gateway routes requests (`/users/**` ➔ `USER-SERVICE`, `/Hotel/**` ➔ `HOTELSERVICE`, `/Rating/**` ➔ `RATING-SERVICE`).
- **Aggregation:** User Service calls Rating Service (via `RestTemplate`) and Hotel Service (via `OpenFeign`) to enrich user profiles with hotel ratings.
- **Fault Tolerance:** User Service uses **Resilience4j** (Circuit Breaker & Rate Limiter) with fallback methods to handle service downtime gracefully.

---

## 🛠️ Prerequisites

- **Java 17+** & **Maven**
- **MySQL** (`3306`) with databases: `microservices`, `hoteldb`
- **MongoDB** (`27017`) with database: `microservices`
- **Redis** (`6379`)

---

## 🚀 Startup Order

Run the services in this order:

```bash
# 1. Service Registry (Eureka)
cd "service registery" && ./mvnw spring-boot:run

# 2. Config Server
cd configServer && ./mvnw spring-boot:run

# 3. Hotel Service
cd "hotel service" && ./mvnw spring-boot:run

# 4. Rating Service
cd "Rating service" && ./mvnw spring-boot:run

# 5. User Service
cd Userservice && ./mvnw spring-boot:run

# 6. API Gateway
cd ApiGateway && ./mvnw spring-boot:run
```

*Eureka Dashboard:* [http://localhost:8761](http://localhost:8761)

---

## 📡 API Endpoints (via Gateway :8084)

Requests require: `Authorization: Bearer <JWT_TOKEN>`

### Users (`/users`)
- `POST /users` — Create user
- `GET /users` — Get all users
- `GET /users/{id}` — Get user by ID (aggregates ratings & hotel details)
- `PUT /users/{id}` — Update user
- `DELETE /users/{id}` — Delete user

### Hotels (`/Hotel`)
- `POST /Hotel/Create` — Create hotel
- `GET /Hotel/Allhotel` — Get all hotels
- `GET /Hotel/one/{id}` — Get hotel by ID (cached in Redis)
- `PUT /Hotel/update/{id}` — Update hotel
- `GET /staff` — Get staff info

### Ratings (`/Rating`)
- `POST /Rating/createrating` — Add a rating
- `GET /Rating/{userId}` — Get ratings
- `GET /Rating/getRatingbyuserid/{userId}` — Get ratings by user ID
- `GET /Rating/getRatingByHotelId/{hotelId}` — Get ratings by hotel ID

---

## 🔐 Authentication

Services operate as OAuth2 Resource Servers validating JWT tokens signed with `jwt.secret`.

```
Authorization: Bearer <token>
```
Supported roles: `ADMIN`, `USER`.
