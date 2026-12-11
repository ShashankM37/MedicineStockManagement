
package com.medicine;

import com.medicine.server.MedicineServer;

public class Main {

    public static void main(String[] args) {

        try {
            MedicineServer.startServer();

        } catch (Exception e) {
            System.out.println("Server startup failed!");
            e.printStackTrace();
        }
    }
}
