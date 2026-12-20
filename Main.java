package com.mycompany.lhmhanan;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Runs UC-01 with sample data. */
public class Main {

    public static void main(String[] args) {
        LHMSystem system = new LHMSystem(new EmailChannel());
        system.addPractitioner(new Consultant("Dr Khan", "Cardiology"));
        Surgeon surgeon = new Surgeon("Dr Noor", "Surgery");
        system.addPractitioner(surgeon);
        Client client = system.findClient("C001");
        if (client == null) client = system.registerClient("C001", "Sara Ali");
        client.getRecord().addAllergy("Penicillin");
        client.setPolicy(new InsurancePolicy("P100", new BigDecimal("1000"),
        new BigDecimal("0.10"), number -> true));
        Appointment appt = new Appointment("A001", client, LocalDateTime.of(2026, 12, 10, 9, 0));
        appt.confirm();
        system.addAppointment(appt);
        TreatmentCourse course = system.startTreatmentCourse("A001", "Cardiology");
        System.out.println("Allergy alert: " + client.getRecord().getAllergies());
        course.acknowledgeAllergies();
        course.addPractitioner(surgeon);
        system.addService(course, new Consultation("Heart consultation", new BigDecimal("200")));
        system.addService(course, new Operation("Stent", new BigDecimal("2000"),
                new ServiceProvider("City Hospital", new BigDecimal("100"))));
        course.changeDuration(30);
        BigDecimal estimate = course.estimateCost();
        CoverResult cover = system.verifyInsuranceCover(course);
        System.out.println("Estimate: GBP " + estimate);
        System.out.println("Insurer pays: GBP " + cover.insurerPays() + ", pending: " + cover.pending());
        system.agreeEstimate(course, true);
        System.out.println("Status: " + course.getStatus());
        System.out.println("History: "
                + client.getRecord().getHistory(LocalDate.now().minusYears(1), LocalDate.now()));
    }
}
