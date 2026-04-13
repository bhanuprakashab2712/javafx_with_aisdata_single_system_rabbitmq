/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.queueforwarderservice;

import com.rabbitmq.client.*;
import java.nio.charset.StandardCharsets;

/**
 *
 * @author igist
 */
public class RabbitForwarder {
    
    private final String HOST = "localhost";
    private final String TX_QUEUE = "TxQueue";
    private final String RX_QUEUE = "RxQueue";

    public void start() {
        new Thread(() -> {
            try {
                ConnectionFactory factory = new ConnectionFactory();
                factory.setHost(HOST);

                Connection connection = factory.newConnection();
                Channel channel = connection.createChannel();

                channel.queueDeclare(TX_QUEUE, false, false, false, null);
                channel.queueDeclare(RX_QUEUE, false, false, false, null);

                System.out.println("Waiting for messages in TxQueue...");

                DeliverCallback callback = (consumerTag, delivery) -> {

                    String message = new String(delivery.getBody(), StandardCharsets.UTF_8);

                    System.out.println("Received: " + message);

                    // Forward to RxQueue
                    channel.basicPublish("", RX_QUEUE, null, message.getBytes(StandardCharsets.UTF_8));

                    System.out.println("Forwarded: " + message);
                };

                channel.basicConsume(TX_QUEUE, true, callback, consumerTag -> {});

            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
     
}
