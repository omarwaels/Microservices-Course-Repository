FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY discovery-server/pom.xml discovery-server/pom.xml
COPY saga-order-service/pom.xml saga-order-service/pom.xml
COPY saga-inventory-service/pom.xml saga-inventory-service/pom.xml
COPY saga-payment-service/pom.xml saga-payment-service/pom.xml
COPY saga-inventory-service/src saga-inventory-service/src
RUN mvn clean package -pl saga-inventory-service -am -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /app/saga-inventory-service/target/*.jar app.jar
EXPOSE 8092
ENTRYPOINT ["java", "-jar", "app.jar"]
