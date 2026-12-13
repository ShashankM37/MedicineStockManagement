
FROM maven:3.9.9-eclipse-temurin-17 AS build

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre

WORKDIR /app

# Copy the generated application JAR
COPY --from=build /app/target/MedicineStockManagement-1.0-SNAPSHOT.jar app.jar

# Copy TiDB CA certificate
COPY certs/isrgrootx1.pem /app/certs/isrgrootx1.pem

# Generate the PKCS12 truststore
RUN keytool -importcert \
    -alias tidb-ca \
    -file /app/certs/isrgrootx1.pem \
    -keystore /app/certs/tidb-truststore.p12 \
    -storetype PKCS12 \
    -storepass changeit \
    -noprompt

EXPOSE 10000

CMD ["java", "-Djavax.net.ssl.trustStore=/app/certs/tidb-truststore.p12", "-Djavax.net.ssl.trustStorePassword=changeit", "-Djavax.net.ssl.trustStoreType=PKCS12", "-jar", "app.jar"]
