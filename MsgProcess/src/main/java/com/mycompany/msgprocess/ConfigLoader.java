/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.msgprocess;

import java.io.InputStream;
import java.util.Properties;

/**
 *
 * @author igist
 */
public class ConfigLoader {
    
    private static Properties properties = new Properties();
    
    static {
        try {
             InputStream input = ConfigLoader.class
                .getClassLoader()
                .getResourceAsStream("application.properties");
        
        properties.load(input);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
       
    }
    
    public static  String get(String key) {
        return properties.getProperty(key);
    }
    
}
