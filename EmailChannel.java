package com.mycompany.lhmhanan;

public class EmailChannel implements NotificationChannel {

    @Override
    public void deliver(String recipient, String message) {
        System.out.println("EMAIL to " + recipient + ": " + message);
    }
}
