
FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/target/MedicineStockManagement-1.0-SNAPSHOT.jar app.jar
COPY --from=build /app/src/main/resources/static ./src/main/resources/static
COPY certs/tidb-truststore.p12 ./certs/tidb-truststore.p12

EXPOSE 8080

CMD ["java", "-jar", "app.jar"]
