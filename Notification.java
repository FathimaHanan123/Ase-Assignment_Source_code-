package com.mycompany.lhmhanan;

public abstract class Notification {

    private final NotificationChannel channel;
    protected Notification(NotificationChannel channel) { this.channel = channel; }

    public void send(String recipient, String message) {
        channel.deliver(recipient, compose(message));
    }

    protected abstract String compose(String message);
}

TreatmentUpdateNotification.java
package com.mycompany.lhmhanan;

public class TreatmentUpdateNotification extends Notification {

    public TreatmentUpdateNotification(NotificationChannel channel) { super(channel); }

    @Override
    protected String compose(String message) { return "Treatment update: " + message; }
}

NotificationChannel.java
package com.mycompany.lhmhanan;

public interface NotificationChannel {

    void deliver(String recipient, String message);
}

