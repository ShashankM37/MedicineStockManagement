
package com.medicine.database;

import java.nio.file.Path;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {

    public static Connection getConnection() throws SQLException {

        String host = System.getenv("TIDB_HOST");
        String user = System.getenv("TIDB_USER");
        String password = System.getenv("TIDB_PASSWORD");
        String trustPassword =
            System.getenv("TIDB_TRUSTSTORE_PASSWORD");
        String truststorePath =
            System.getenv("TIDB_TRUSTSTORE_PATH");

        if (host == null || host.isBlank() ||
            user == null || user.isBlank() ||
            password == null || password.isBlank() ||
            trustPassword == null || trustPassword.isBlank() ||
            truststorePath == null || truststorePath.isBlank()) {
            throw new SQLException("TiDB configuration is incomplete.");
        }

        Path truststore = Path.of(truststorePath)
                .toAbsolutePath().normalize();

        if (!Files.exists(truststore)) {
            throw new SQLException("TiDB truststore not found.");
        }

        String url = "jdbc:mysql://" + host +
                ":4000/medicine_stock?sslMode=VERIFY_IDENTITY";

        Properties props = new Properties();
        props.setProperty("user", user);
        props.setProperty("password", password);
        props.setProperty("trustCertificateKeyStoreUrl",
                truststore.toUri().toString());
        props.setProperty("trustCertificateKeyStoreType", "PKCS12");
        props.setProperty("trustCertificateKeyStorePassword",
                trustPassword);

        return DriverManager.getConnection(url, props);
    }
}
