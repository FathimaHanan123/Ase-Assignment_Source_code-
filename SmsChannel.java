package com.mycompany.lhmhanan;

public class SmsChannel implements NotificationChannel {

    @Override
    public void deliver(String recipient, String message) {
        System.out.println("SMS to " + recipient + ": " + message);
    }
}
