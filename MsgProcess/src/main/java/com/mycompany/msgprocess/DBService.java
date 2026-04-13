/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.msgprocess;

import java.util.ArrayList;
import java.util.List;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 *
 * @author igist
 */
public class DBService {
    
    private final String URL = ConfigLoader.get("db.url");
    private final String USER = ConfigLoader.get("db.user");
    private final String PASSWORD = ConfigLoader.get("db.password");

    public List<String> readData() {
        List<String> list = new ArrayList<>();

        String query = "SELECT message FROM messages";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                list.add(rs.getString("message"));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        System.out.println("com.mycompany.msgprocess.DBService.readData()"+ list);
        return list;
    }
    
}
