package com.alessandrochelo;

public class Main {
    public static void main(String[] args) {
        
        ServerMQTT server = new ServerMQTT();
        server.startBroker();

        Publisher publisher = new Publisher();
        publisher.startPublisher();

        publisher.stopPublisher();
        server.stopBroker();
    }
}