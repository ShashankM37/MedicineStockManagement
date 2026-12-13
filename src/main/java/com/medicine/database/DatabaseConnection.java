
package com.medicine.database;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DatabaseConnection {

    private static final String URL =
        "jdbc:mysql://gateway01.ap-southeast-1.prod.aws.tidbcloud.com:4000/medicine_stock?sslMode=VERIFY_IDENTITY";

    private static final String USER =
        "39KxEY8PVsEAwrq.root";

    public static Connection getConnection() throws SQLException {

        String password = System.getenv("TIDB_PASSWORD");
        String trustPassword =
            System.getenv("TIDB_TRUSTSTORE_PASSWORD");

        String truststorePath =
            System.getenv("TIDB_TRUSTSTORE_PATH");

        if (password == null || password.isBlank()) {
            throw new SQLException("TIDB_PASSWORD is not configured.");
        }

        if (trustPassword == null || trustPassword.isBlank()) {
            throw new SQLException("TIDB_TRUSTSTORE_PASSWORD is not configured.");
        }

        if (truststorePath == null || truststorePath.isBlank()) {
            throw new SQLException("TIDB_TRUSTSTORE_PATH is not configured.");
        }

        Path truststore = Path.of(truststorePath)
                             .toAbsolutePath().normalize();

        if (!java.nio.file.Files.exists(truststore)) {
            throw new SQLException("TiDB truststore file not found: " + truststore);
        }

        Properties props = new Properties();
        props.setProperty("user", USER);
        props.setProperty("password", password);
        props.setProperty("sslMode", "VERIFY_IDENTITY");
        props.setProperty("trustCertificateKeyStoreUrl",
                          truststore.toUri().toString());
        props.setProperty("trustCertificateKeyStoreType", "PKCS12");
        props.setProperty("trustCertificateKeyStorePassword",
                          trustPassword);

        return DriverManager.getConnection(URL, props);
    }
}
