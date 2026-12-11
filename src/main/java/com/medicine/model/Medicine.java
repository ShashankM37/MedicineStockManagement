
package com.medicine.model;

public class Medicine {

    private int medicineId;
    private String medicineName;
    private String category;
    private int quantity;
    private double price;
    private String expiryDate;

    // Constructor
    public Medicine(int medicineId, String medicineName,
                    String category, int quantity,
                    double price, String expiryDate) {

        this.medicineId = medicineId;
        this.medicineName = medicineName;
        this.category = category;
        this.quantity = quantity;
        this.price = price;
        this.expiryDate = expiryDate;
    }

    // Display medicine details
    public void displayMedicine() {
        System.out.println("Medicine ID: " + medicineId);
        System.out.println("Medicine Name: " + medicineName);
        System.out.println("Category: " + category);
        System.out.println("Quantity: " + quantity);
        System.out.println("Price: " + price);
        System.out.println("Expiry Date: " + expiryDate);
    }

    public int getMedicineId() {
        return medicineId;
    }

    public String getMedicineName() {
        return medicineName;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }

    public String getExpiryDate() {
        return expiryDate;
    }
}
