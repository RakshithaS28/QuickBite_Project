# Quick API tests

## Register
POST `http://localhost:8080/api/auth/register`
```json
{"name":"Demo Customer","email":"customer@example.com","password":"password123","role":"CUSTOMER"}
```

## Login
POST `http://localhost:8080/api/auth/login`
```json
{"email":"customer@example.com","password":"password123"}
```
Copy the `token` from the response.

For protected requests add:
`Authorization: Bearer <token>`

## Restaurant
POST `/api/restaurants`
```json
{"name":"QuickBite Kitchen","location":"Vijayawada","ownerUserId":1}
```

POST `/api/restaurants/1/menu`
```json
{"name":"Paneer Wrap","description":"Spicy paneer wrap","price":129,"prepMinutes":12,"available":true}
```

GET `/api/restaurants`
GET `/api/restaurants/1/menu`

## Order
POST `/api/orders`
```json
{"restaurantId":1,"items":[{"menuItemId":1,"name":"Paneer Wrap","unitPrice":129,"quantity":2}]}
```

Order Service calls Payment Service using Eureka service discovery and a load-balanced RestClient. It uses an idempotency key based on the order ID.
