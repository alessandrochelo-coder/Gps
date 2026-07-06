package com.alessandrochelo;

import java.io.IOException;
import java.util.Properties;

import io.moquette.broker.Server;
import io.moquette.broker.config.MemoryConfig;

public class ServerMQTT {

    Server broker = new Server(); 

    public ServerMQTT()
    {

    }  

    public void startBroker()
    {
        try{
        Properties config = new Properties();
        config.setProperty("port", "1883");
        config.setProperty("host", "0.0.0.0");
        broker.startServer(new MemoryConfig(config));
        System.out.println("Broker avviato sulla porta 1883");
        }catch(IOException e)
        {
            e.printStackTrace();
        }
    }

    public void stopBroker()
    {
        try{
            broker.stopServer();
            System.out.println("Broker fermato");
        }catch(Exception e)
        {
            e.printStackTrace();
        }
    }
}
