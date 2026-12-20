package com.mycompany.lhmhanan;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** A treatment course and the rules that protect its state. */
public class TreatmentCourse {

    private final Client client;
    private final Practitioner contact;
    private final LocalDateTime appointmentTime;
    private final List<Practitioner> team = new ArrayList<>();
    private final List<Service> services = new ArrayList<>();
    private CourseStatus status = CourseStatus.PROVISIONAL;
    private BigDecimal estimatedCost;
    private LocalDate startDate;
    private int plannedDurationDays;
    private boolean allergiesAcknowledged;
    TreatmentCourse(Client client, Practitioner contact, LocalDateTime appointmentTime) {
        this.client = client;
        this.contact = contact;
        this.appointmentTime = appointmentTime;
        contact.reserve(appointmentTime);
        team.add(contact);
    }

    public void addService(Service service) {
        requireProvisional();
        services.add(service);
        estimatedCost = null; // the old estimate is no longer valid
    }

    public void removeService(Service service) {
        requireProvisional();
        services.remove(service);
        estimatedCost = null;
    }

    public void addPractitioner(Practitioner p) {
        requireProvisional();
        require(p.isAvailable(appointmentTime), "Practitioner is not available");
        p.reserve(appointmentTime);
        team.add(p);
        estimatedCost = null;
    }

    public void changeDuration(int days) {
        require(status != CourseStatus.CANCELLED, "Course is cancelled");
        require(days > 0, "Duration must be positive");
        plannedDurationDays = days;
    }

    public void acknowledgeAllergies() { allergiesAcknowledged = true; }

    /** Team rates plus service fees plus any insurance policy surcharge. */
    public BigDecimal estimateCost() {
        require(!services.isEmpty(), "At least one service is required");
        BigDecimal total = BigDecimal.ZERO;
        for (Practitioner p : team) total = total.add(p.getRate());
        InsurancePolicy policy = client.getPolicy();
        for (Service s : services) {
            BigDecimal fee = s.calculateFee();
            total = total.add(fee);
            if (policy != null && s.attractsPolicySurcharge())
                total = total.add(fee.multiply(policy.getSurchargeRate()));
        }
        estimatedCost = total.setScale(2, RoundingMode.HALF_UP);
        return estimatedCost;
    }

    void activate() {
        requireProvisional();
        require(estimatedCost != null, "A current estimate is required");
        require(plannedDurationDays > 0, "Duration is required");
        require(allergiesAcknowledged || client.getRecord().getAllergies().isEmpty(), "Allergy alert must be acknowledged");
        status = CourseStatus.ACTIVE;
        startDate = LocalDate.now();
    }

    void cancel() {
        requireProvisional();
        status = CourseStatus.CANCELLED;
        for (Practitioner p : team) p.release(appointmentTime);
    }

    private void requireProvisional() {
        require(status == CourseStatus.PROVISIONAL, "Course is not provisional");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }

    public Client getClient() { return client; }
    public Practitioner getContact() { return contact; }
    public List<Practitioner> getTeam() { return List.copyOf(team); }
    public List<Service> getServices() { return List.copyOf(services); }
    public CourseStatus getStatus() { return status; }
    public BigDecimal getEstimatedCost() { return estimatedCost; }
    public LocalDate getStartDate() { return startDate; }
    public int getPlannedDurationDays() { return plannedDurationDays; }
}
