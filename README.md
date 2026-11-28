# QuickBite — Demand-Driven Food Delivery & Order Orchestration System

Enterprise-style Spring Boot microservices project with React frontend.

## Stack
- Java 17
- Spring Boot 4.0.8
- Spring Cloud 2025.1.3
- Spring Cloud Netflix Eureka
- Spring Cloud Gateway
- Spring Security + JWT (JJWT)
- Spring Data JPA / Hibernate
- MySQL 8
- React + Vite

## Services
| Service | Port | Purpose |
|---|---:|---|
| eureka-server | 8761 | Service discovery |
| api-gateway | 8080 | Single entry point / routing / JWT validation |
| auth-service | 8081 | Registration, login, users, JWT |
| restaurant-service | 8082 | Restaurants and menus |
| order-service | 8083 | Orders, demand score, order orchestration |
| payment-service | 8084 | Mock digital payment + idempotency |
| frontend | 5173 | React UI |

## Database names
- quickbite_auth
- quickbite_restaurant
- quickbite_order
- quickbite_payment

Edit credentials in each service's `src/main/resources/application.properties` or use environment variables.

## Build order
1. Start MySQL.
2. Create the four databases (or keep `createDatabaseIfNotExist=true`).
3. Start Eureka.
4. Start Auth, Restaurant, Payment, Order.
5. Start API Gateway.
6. Start frontend.

## Maven
The project intentionally contains source + `pom.xml` files. Use Maven Wrapper or your installed Maven. STS can import each service as an existing Maven project.

## STS import
In STS: File → Import → Maven → Existing Maven Projects. Select the `QuickBite` root and import all six backend folders.

## Quick test
1. Open `http://localhost:8761` and verify services are UP.
2. Register through frontend or `POST http://localhost:8080/api/auth/register`.
3. Login through frontend or `POST /api/auth/login`.
4. Create a restaurant/menu as RESTAURANT role.
5. Browse restaurants.
6. Add menu items to cart.
7. Place order. Order Service calls Payment Service through Eureka/load balancing.

## Demo credentials
No hard-coded user account is included. Register your own account.

## Important
The payment service is a **demo/mock payment processor**. It does not charge real money or integrate with a bank/card network.
