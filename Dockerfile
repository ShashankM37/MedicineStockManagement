
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/MedicineStockManagement-1.0-SNAPSHOT.jar app.jar

COPY certs/isrgrootx1.pem /app/certs/isrgrootx1.pem

RUN keytool -importcert \
    -alias tidb-ca \
    -file /app/certs/isrgrootx1.pem \
    -keystore /app/certs/tidb-truststore.p12 \
    -storetype PKCS12 \
    -storepass changeit \
    -noprompt

EXPOSE 10000

CMD ["java",
     "-Djavax.net.ssl.trustStore=/app/certs/tidb-truststore.p12",
     "-Djavax.net.ssl.trustStorePassword=changeit",
     "-Djavax.net.ssl.trustStoreType=PKCS12",
     "-jar", "app.jar"]
