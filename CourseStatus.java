package com.mycompany.lhmhanan;

public enum CourseStatus { PROVISIONAL, ACTIVE, CANCELLED }

Appointment.java
package com.mycompany.lhmhanan;

import java.time.LocalDateTime;

public class Appointment {

    private final String appointmentId;
    private final Client client;
    private final LocalDateTime dateTime;
    private boolean confirmed;
    private TreatmentCourse course; // 0..1
    public Appointment(String appointmentId, Client client, LocalDateTime dateTime) {
        this.appointmentId = appointmentId;
        this.client = client;
        this.dateTime = dateTime;
    }

    public String getAppointmentId() { return appointmentId; }
    public Client getClient() { return client; }
    public LocalDateTime getDateTime() { return dateTime; }
    public boolean isConfirmed() { return confirmed; }
    public void confirm() { confirmed = true; }
    public TreatmentCourse getCourse() { return course; }
    void setCourse(TreatmentCourse course) { this.course = course; }
}
