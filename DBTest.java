package com.ride.server;

import java.sql.Connection;

public class DBTest {

    public static void main(String[] args) {

        try {
            Connection conn = DBConnection.getConnection();

            System.out.println("MySQL Connected Successfully!");

            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}