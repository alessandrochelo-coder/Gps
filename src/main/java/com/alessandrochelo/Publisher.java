package com.alessandrochelo;

import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence;
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import java.util.Scanner;

public class Publisher {
    
MqttClient clientP;
DatiGPS datiGPS = new DatiGPS();

    public Publisher()
    {
        
    }

    public void startPublisher()
    {
        try
        {
            clientP = new MqttClient(
                    "tcp://localhost:1883", // URI
                    MqttClient.generateClientId(), // ClientId
                    new MemoryPersistence()); // Persistence
            System.out.println("PUB Client creato con successo");

            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);

            clientP.connect(options);
            System.out.println("PUB Client connesso al broker");
            System.out.println("PUBClient è connesso: " + clientP.isConnected());
            
            datiGPS.riceviDatiGPS();

        }catch(Exception e)
        {
            e.printStackTrace();
        }
    }

    public void stopPublisher()
    {
        try{
            clientP.disconnect();
            clientP.close();
            System.out.println("PUBSClient disconnesso");
            }catch(Exception e)
            {
                e.printStackTrace();
            }
    }
    
}
