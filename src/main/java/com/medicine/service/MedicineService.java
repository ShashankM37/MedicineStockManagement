
package com.medicine.service;

import com.medicine.database.DatabaseConnection;
import com.medicine.model.Medicine;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MedicineService {

    private Medicine mapMedicine(ResultSet rs) throws SQLException {
        return new Medicine(
            rs.getInt("medicine_id"),
            rs.getString("medicine_name"),
            rs.getString("category"),
            rs.getInt("quantity"),
            rs.getDouble("price"),
            rs.getDate("expiry_date").toString()
        );
    }

    public List<Medicine> getAllMedicines() throws SQLException {
        List<Medicine> medicines = new ArrayList<>();
        String sql = "SELECT * FROM medicines ORDER BY medicine_id";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                medicines.add(mapMedicine(rs));
            }
        }

        return medicines;
    }

    // Method overloading: search by ID
    public Medicine searchMedicine(int medicineId) throws SQLException {
        String sql = "SELECT * FROM medicines WHERE medicine_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, medicineId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapMedicine(rs);
                }
            }
        }

        return null;
    }

    // Method overloading: search by name
    public List<Medicine> searchMedicine(String medicineName)
            throws SQLException {

        List<Medicine> medicines = new ArrayList<>();
        String sql = "SELECT * FROM medicines WHERE medicine_name LIKE ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + medicineName.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    medicines.add(mapMedicine(rs));
                }
            }
        }

        return medicines;
    }

    public boolean addMedicine(Medicine medicine) throws SQLException {
        String sql = "INSERT INTO medicines " +
            "(medicine_name, category, quantity, price, expiry_date) " +
            "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, medicine.getMedicineName());
            ps.setString(2, medicine.getCategory());
            ps.setInt(3, medicine.getQuantity());
            ps.setDouble(4, medicine.getPrice());
            ps.setDate(5, java.sql.Date.valueOf(medicine.getExpiryDate()));

            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateStock(int medicineId, int quantity)
            throws SQLException {

        if (quantity < 0) {
            throw new IllegalArgumentException(
                "Quantity cannot be negative."
            );
        }

        String sql =
            "UPDATE medicines SET quantity = ? WHERE medicine_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, medicineId);

            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteMedicine(int medicineId) throws SQLException {
        String sql = "DELETE FROM medicines WHERE medicine_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, medicineId);

            return ps.executeUpdate() > 0;
        }
    }
}
