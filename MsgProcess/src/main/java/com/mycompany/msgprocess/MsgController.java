/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.mycompany.msgprocess;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import java.util.List;
import javafx.application.Platform;
import org.json.JSONObject;


/**
 * FXML Controller class
 *
 * @author igist
 */
public class MsgController  {

   @FXML
   private Label statusLabel;
   
   @FXML private ListView<String> messageList;
   
   private ScheduledExecutorService scheduler;
    
   private boolean  isRunning = false;
   
   private DBService dbService = new DBService();
private RabbitMQService rabbitService = new RabbitMQService();
private AISWebSocketService aisService = new AISWebSocketService();
   
   @FXML
   public void initialize(){
       startConsumer();
   }
    
   @FXML
   public void  startProducer(){
//       if(isRunning) return;
//       
//       isRunning = true;
//       statusLabel.setText("Status: Running");
//       
//       scheduler = Executors.newSingleThreadScheduledExecutor();
//       
//       scheduler.scheduleAtFixedRate(() -> {
//           try {
//               List<String> data = dbService.readData();
//               
//               for(String msg: data){
//                   rabbitService.sendToTxQueue(msg);
//                   System.out.println("sent :" + msg);
//               }
//               
//           } catch (Exception e) {
//               e.printStackTrace();
//           }
//           },0, 5, TimeUnit.SECONDS);

    
    if (isRunning) return;

    isRunning = true;
    statusLabel.setText("Status: AIS Streaming...");

    new Thread(() -> {
        try {

            aisService.connect(); // this will continuously receive data

        } catch (Exception e) {
            e.printStackTrace();
        }
    }).start();
   }
   
   @FXML
   public void stopProducer(){
//       isRunning = false;
//       statusLabel.setText("Status: Stopped");
//       
//       if(scheduler != null){
//           scheduler.shutdown();
//       }

    aisService.stop();
    statusLabel.setText("Status: Stopped");


   }
   
   private void startConsumer() {
       DateTimeFormatter formatter = DateTimeFormatter.BASIC_ISO_DATE.ofPattern("HH:mm:ss");
        new Thread(() -> {
            rabbitService.consumeFromRxQueue(msg -> {
                Platform.runLater(() -> {
                    String currentTime = LocalDateTime.now().format(formatter);
                    String displayData = extractImportantData(msg);
                    messageList.getItems().add(displayData+ " | "+currentTime);
                });
            });
        }).start();
    }
   

private String extractImportantData(String msg) {

    try {
        JSONObject obj = new JSONObject(msg);

        if (!obj.has("Message")) return "Invalid Data";

        JSONObject message = obj.getJSONObject("Message");

        // 📍 Position data
        if (message.has("PositionReport")) {
            JSONObject pos = message.getJSONObject("PositionReport");

            String mmsi = String.valueOf(pos.optLong("MMSI"));
            double lat = pos.optDouble("Latitude");
            double lon = pos.optDouble("Longitude");

            return "MMSI:" + mmsi + " | Lat:" + lat + " | Lon:" + lon;
        }

        // 🚢 Static data
        if (message.has("StaticData")) {
            JSONObject stat = message.getJSONObject("StaticData");

            String mmsi = String.valueOf(stat.optLong("MMSI"));
            String name = stat.optString("ShipName");

            return "MMSI:" + mmsi + " | Ship:" + name;
        }else{
            try {
        JSONObject objs = new JSONObject(msg);

        JSONObject meta = objs.getJSONObject("MetaData");

        String mmsi = String.valueOf(meta.optLong("MMSI"));
        double lat = meta.optDouble("latitude");
        double lon = meta.optDouble("longitude");

        return "MMSI:" + mmsi +
               " | Lat:" + lat +
               " | Lon:" + lon;

    } catch (Exception e) {
        return "Parse Error";
    }
        }

    } catch (Exception e) {
        return "Parse Error";
    }

    
}
}
