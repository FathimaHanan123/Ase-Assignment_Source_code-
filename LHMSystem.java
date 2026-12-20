package com.mycompany.lhmhanan;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Facade for UC-01 Start Treatment Course. */
public class LHMSystem {

    private final Map<String, Client> clients = new HashMap<>();
    private final Map<String, Appointment> appointments = new HashMap<>();
    private final List<Practitioner> practitioners = new ArrayList<>();
    private final List<TreatmentCourse> courses = new ArrayList<>();
    private final Notification notification;
    public LHMSystem(NotificationChannel channel) {
        this.notification = new TreatmentUpdateNotification(channel);
    }

    public Client registerClient(String clientId, String fullName) {
        if (clientId.isBlank() || fullName.isBlank())
            throw new IllegalArgumentException("Client ID and name are required");
        if (clients.containsKey(clientId))
            throw new IllegalStateException("Client already registered");
        Client client = new Client(clientId, fullName);
        clients.put(clientId, client);
        return client;
    }

    /** Returns null if the client is not found. */
    public Client findClient(String clientId) { return clients.get(clientId); }
    public void addPractitioner(Practitioner p) { practitioners.add(p); }

    public void addAppointment(Appointment a) {
        if (findClient(a.getClient().getClientId()) != a.getClient())
            throw new IllegalStateException("Client is not registered");
        appointments.put(a.getAppointmentId(), a);
    }

    public TreatmentCourse startTreatmentCourse(String appointmentId, String speciality) {
        Appointment a = appointments.get(appointmentId);
        if (a == null || !a.isConfirmed())
            throw new IllegalStateException("A confirmed appointment is required");
        if (a.getCourse() != null)
            throw new IllegalStateException("Appointment already has a course");
        Practitioner contact = allocatePractitioner(speciality, a.getDateTime());
        TreatmentCourse course = new TreatmentCourse(a.getClient(), contact, a.getDateTime());
        a.setCourse(course);
        courses.add(course);
        return course;
    }

    private Practitioner allocatePractitioner(String speciality, LocalDateTime time) {
        List<Practitioner> matching = practitioners.stream()
                .filter(p -> p.getSpeciality().equals(speciality)).toList();
        if (matching.isEmpty())
            throw new IllegalStateException("No practitioner with speciality " + speciality);
        return matching.stream().filter(p -> p.isAvailable(time)).findFirst()
                .orElseThrow(() -> new IllegalStateException(
                "Not available. Next slot: " + nextSlot(matching, time)));
    }

    private LocalDateTime nextSlot(List<Practitioner> matching, LocalDateTime time) {
        LocalDateTime slot = time.plusHours(1);
        while (!isAnyAvailable(matching, slot)) slot = slot.plusHours(1);
        return slot;
    }

    private boolean isAnyAvailable(List<Practitioner> matching, LocalDateTime slot) {
        return matching.stream().anyMatch(p -> p.isAvailable(slot));
    }

    /** Adds a service and sends a request if another hospital supplies it. */
    public void addService(TreatmentCourse course, Service service) {
        course.addService(service);
        if (service.getProvider() != null)
            notification.send(service.getProvider().getName(),
                "service requested: " + service.getDescription());
    }

    public CoverResult verifyInsuranceCover(TreatmentCourse course) {
        InsurancePolicy policy = course.getClient().getPolicy();
        if (policy == null) return new CoverResult(BigDecimal.ZERO, false);
        if (course.getEstimatedCost() == null)
            throw new IllegalStateException("A current estimate is required");
        try {
            BigDecimal pays = policy.verify()
                    ? policy.calculateCover(course.getEstimatedCost()) : BigDecimal.ZERO; return new CoverResult(pays, false);
        } catch (RuntimeException insurerUnavailable) {
            return new CoverResult(BigDecimal.ZERO, true);
        }
    }

    /** Activates the course if accepted; otherwise removes the provisional course. */
    public boolean agreeEstimate(TreatmentCourse course, boolean accepted) {
        if (!accepted) {
            course.cancel();
            courses.remove(course);
            appointments.values().stream().filter(a -> a.getCourse() == course)
                    .forEach(a -> a.setCourse(null));
            return false;
        }
        course.activate();
        String name = course.getClient().getFullName();
        course.getClient().getRecord().addCourse(course);
        notification.send(name, "your course has started");
        for (Practitioner p : course.getTeam())
            notification.send(p.getName(), "course started for " + name);
        return true;
    }

    public List<TreatmentCourse> listTreatmentCourses() { return List.copyOf(courses); }
}
