package com.alessandrochelo;

public class Main {
    public static void main(String[] args) {
        
        ServerMQTT server = new ServerMQTT();
        server.startBroker();

        server.stopBroker();
    }
}