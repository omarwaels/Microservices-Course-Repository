FROM maven:3.9-eclipse-temurin-17 AS builder
WORKDIR /app
COPY pom.xml .
COPY api-gateway/pom.xml api-gateway/pom.xml
COPY discovery-server/pom.xml discovery-server/pom.xml
COPY saga-order-service/pom.xml saga-order-service/pom.xml
COPY saga-inventory-service/pom.xml saga-inventory-service/pom.xml
COPY saga-payment-service/pom.xml saga-payment-service/pom.xml
COPY saga-order-service/src saga-order-service/src
RUN mvn clean package -pl saga-order-service -am -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=builder /app/saga-order-service/target/*.jar app.jar
EXPOSE 8091
ENTRYPOINT ["java", "-jar", "app.jar"]
