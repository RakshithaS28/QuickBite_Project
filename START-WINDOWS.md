# QuickBite — Windows / STS startup

## 1. MySQL
Start MySQL80 in Windows Services.

Edit these four files with your credentials:
- auth-service/src/main/resources/application.properties
- restaurant-service/src/main/resources/application.properties
- order-service/src/main/resources/application.properties
- payment-service/src/main/resources/application.properties

Change `CHANGE_ME` to your MySQL password.

## 2. STS
Import each backend folder as a Maven project.

Run in this order:
1. EurekaServerApplication → 8761
2. AuthServiceApplication → 8081
3. RestaurantServiceApplication → 8082
4. PaymentServiceApplication → 8084
5. OrderServiceApplication → 8083
6. ApiGatewayApplication → 8080

Check `http://localhost:8761` for all service registrations.

## 3. Frontend
Install Node.js 18+.

From `frontend`:
```bash
npm install
npm run dev
```
Open `http://localhost:5173`.

## 4. If MySQL is not available
You can still inspect/build the code, but JPA services that use MySQL will not fully start until a database is available.
