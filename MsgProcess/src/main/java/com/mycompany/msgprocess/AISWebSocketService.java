/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.msgprocess;

import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

import java.net.URI;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

public class AISWebSocketService {

    private static final String WS_URL = ConfigLoader.get("ais.url");
    private static final String API_KEY = ConfigLoader.get("ais.api.key");
    private  WebSocketClient client;
    
    public void connect() {
        try {
        client = new WebSocketClient(new URI(WS_URL)) {

                @Override
                public void onOpen(ServerHandshake handshake) {
                    System.out.println("✅ Connected to AIS Stream");

                    String msg = "{"
                            + "\"APIKey\":\"" + API_KEY + "\","
                            + "\"BoundingBoxes\":[[[1.0,100.0],[5.0,105.0]]]"
                            + "}";

                    System.out.println("📤 Sending:");
                    System.out.println(msg);

                    send(msg);
                }

                // 🔥 IMPORTANT: THIS IS THE REAL DATA METHOD
                @Override
                public void onMessage(ByteBuffer message) {
                    String json = StandardCharsets.UTF_8.decode(message).toString();

                    System.out.println("📩 RECEIVED:");
                    System.out.println(json);

                    // Send to RabbitMQ
                    try {
                        RabbitMQService rabbit = new RabbitMQService();
                        rabbit.sendToTxQueue(json);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                
               

                // Not used
                @Override
                public void onMessage(String message) {
                    // AIS does not use this
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    System.out.println("❌ CLOSED: " + code + " reason=" + reason);
                }

                @Override
                public void onError(Exception ex) {
                    System.out.println("❌ ERROR:");
                    ex.printStackTrace();
                }
            };

            client.connectBlocking();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
     public void stop(){
                    try {
                        if(client != null && client.isOpen() ){
                            System.out.println("AIS is stop()");
                            client.close();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
}