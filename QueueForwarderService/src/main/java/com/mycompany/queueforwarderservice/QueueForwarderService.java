/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.queueforwarderservice;

/**
 *
 * @author igist
 */
public class QueueForwarderService {

    public static void main(String[] args) {
        System.out.println("Starting Queue Forwarder service...");
        
        RabbitForwarder forwarder = new RabbitForwarder();
        forwarder.start();
        
        while (true) {            
            try {
                Thread.sleep(1000);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
