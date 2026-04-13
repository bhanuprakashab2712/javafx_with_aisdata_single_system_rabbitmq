/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.msgprocess;

import com.rabbitmq.client.*;

import java.util.function.Consumer;
import java.nio.charset.StandardCharsets;


/**
 *t.*;
 * @author igist
 */
public class RabbitMQService {
    
    private final String HOST = ConfigLoader.get("rabbitmq.host");
    private final String TX_QUEUE = ConfigLoader.get("rabbitmq.tx.queue");
    private final String RX_QUEUE = ConfigLoader.get("rabbitmq.rx.queue");

    // SEND TO TxQueue
    public void sendToTxQueue(String message) throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(HOST);

        try (Connection connection = factory.newConnection();
             Channel channel = connection.createChannel()) {

            channel.queueDeclare(TX_QUEUE, false, false, false, null);
            channel.basicPublish("", TX_QUEUE, null, message.getBytes(StandardCharsets.UTF_8));
        }
    }

    // CONSUME FROM RxQueue
    public void consumeFromRxQueue(Consumer<String> callback) {
        try {
            ConnectionFactory factory = new ConnectionFactory();
            factory.setHost(HOST);

            Connection connection = factory.newConnection();
            Channel channel = connection.createChannel();

            channel.queueDeclare(RX_QUEUE, false, false, false, null);

            DeliverCallback deliverCallback = (consumerTag, delivery) -> {
                String message = new String(delivery.getBody(), StandardCharsets.UTF_8);
                callback.accept(message);
            };

            channel.basicConsume(RX_QUEUE, true, deliverCallback, consumerTag -> {});

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
