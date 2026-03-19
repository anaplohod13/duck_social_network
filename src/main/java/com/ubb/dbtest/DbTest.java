package com.ubb.dbtest;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DbTest {
    public static void main(String[] args) {

        // MODIFICA parola cu parola pe care ai pus-o la instalare!
        String url = "jdbc:postgresql://localhost:5432/ducksocial";
        String user = "postgres";
        String password = "ana05lia08"; // daca ai pus alta la instalare, schimba aici

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println("Conectat cu succes la baza de date ducksocial!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
