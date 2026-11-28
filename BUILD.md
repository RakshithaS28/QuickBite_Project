# Build

With Maven installed:

```bash
mvn -f eureka-server/pom.xml clean package -DskipTests
mvn -f auth-service/pom.xml clean package -DskipTests
mvn -f restaurant-service/pom.xml clean package -DskipTests
mvn -f order-service/pom.xml clean package -DskipTests
mvn -f payment-service/pom.xml clean package -DskipTests
mvn -f api-gateway/pom.xml clean package -DskipTests
```

Then run each generated JAR, or run the main class from STS.
