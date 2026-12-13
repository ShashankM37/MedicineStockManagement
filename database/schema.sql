CREATE DATABASE IF NOT EXISTS medicine_stock;
USE medicine_stock;

CREATE TABLE IF NOT EXISTS medicines (
    medicine_id INT NOT NULL AUTO_INCREMENT,
    medicine_name VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    quantity INT NOT NULL DEFAULT 0,
    price DECIMAL(10, 2) NOT NULL,
    expiry_date DATE NOT NULL,
    PRIMARY KEY (medicine_id)
);