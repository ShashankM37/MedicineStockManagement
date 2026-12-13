
FROM eclipse-temurin:17-jre

WORKDIR /app

COPY target/MedicineStockManagement-1.0-SNAPSHOT.jar app.jar

COPY certs/isrgrootx1.pem /app/certs/isrgrootx1.pem

RUN mkdir -p /app/certs && \
    keytool -importcert \
    -alias tidb-ca \
    -file /app/certs/isrgrootx1.pem \
    -keystore /app/certs/tidb-truststore.p12 \
    -storetype PKCS12 \
    -storepass changeit \
    -noprompt

EXPOSE 10000

CMD ["java", "-jar", "app.jar"]
