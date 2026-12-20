package com.mycompany.lhmhanan;

import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.Before;
import org.junit.Test;

public class LHMSystemTest {

    private static final LocalDateTime TIME = LocalDateTime.of(2026, 12, 10, 9, 0);
    private final List<String> sent = new ArrayList<>();
    private LHMSystem system;
    private Client client;
    @Before
    public void setUp() {
        system = new LHMSystem((to, msg) -> sent.add(to)); // fake channel
        system.addPractitioner(new Consultant("Dr Khan", "Cardiology"));
        client = system.registerClient("C001", "Sara Ali");
        book("A001").confirm();
    }

    private Appointment book(String id) {
        Appointment a = new Appointment(id, client, TIME);
        system.addAppointment(a);
        return a;
    }

    private TreatmentCourse start() { return system.startTreatmentCourse("A001", "Cardiology"); }
    private static Consultation consultation() {
        return new Consultation("Consultation", money("200"));
    }

    private static BigDecimal money(String value) { return new BigDecimal(value); } private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, money(expected).compareTo(actual));
    }

    private TreatmentCourse readyCourse() {
        TreatmentCourse c = start();
        c.addService(consultation());
        c.changeDuration(30);
        c.estimateCost();
        return c;
    }

    private void insure(Insurer insurer) {
        client.setPolicy(new InsurancePolicy("P100", money("100"), money("0.10"), insurer));
    }

    @Test
    public void registeredClientCanBeFound() {
        assertSame(client, system.findClient("C001"));
        assertNull(system.findClient("C999"));
    }

    @Test(expected = IllegalStateException.class)
    public void duplicateClientIsRejected() { system.registerClient("C001", "Sara Ali"); }

    @Test
    public void newCourseIsProvisionalWithContactInTeam() {
        TreatmentCourse c = start();
        assertEquals(CourseStatus.PROVISIONAL, c.getStatus());
        assertTrue(c.getTeam().contains(c.getContact()));
    }

    @Test(expected = IllegalStateException.class)
    public void unconfirmedAppointmentIsRejected() {
        book("A002");
        system.startTreatmentCourse("A002", "Cardiology");
    }

    @Test(expected = IllegalStateException.class)
    public void secondCourseForSameAppointmentIsRejected() {
        start();
        start();
    }

    @Test(expected = IllegalStateException.class)
    public void missingSpecialityIsRejected() {
        system.startTreatmentCourse("A001", "Dermatology");
    }

    @Test
    public void bookedPractitionerGivesNextSlot() {
        start();
        book("A002").confirm();
        IllegalStateException e = assertThrows(IllegalStateException.class,
                () -> system.startTreatmentCourse("A002", "Cardiology"));
        assertTrue(e.getMessage().contains("2026-12-10T10:00"));
    }

    @Test
    public void specialistJoinsTeamAndAddsRate() {
        TreatmentCourse c = start();
        c.addPractitioner(new Surgeon("Dr Noor", "Surgery"));
        c.addService(consultation());
        assertEquals(2, c.getTeam().size());
        assertMoney("650", c.estimateCost()); // 150+300+200
    }

    @Test
    public void externalServiceAddsSurchargeAndSendsRequest() {
        TreatmentCourse c = start();
        system.addService(c, new Operation("Stent", money("2000"),
                new ServiceProvider("City Hospital", money("100"))));
        assertMoney("2750", c.estimateCost()); // 150+2000+100+500
        assertEquals(List.of("City Hospital"), sent);
    }

    @Test
    public void policySurchargeAppliesToMedicine() {
        insure(number -> true);
        TreatmentCourse c = start();
        c.addService(new Medicine("Aspirin", money("100")));
        assertMoney("260", c.estimateCost()); // 150+100+10
    }

    @Test(expected = IllegalStateException.class)
    public void estimateNeedsAService() { start().estimateCost(); }

    @Test(expected = IllegalStateException.class)
    public void changedServicesNeedANewEstimate() {
        TreatmentCourse c = readyCourse();
        c.addService(consultation());
        system.agreeEstimate(c, true);
    }

    @Test(expected = IllegalStateException.class)
    public void durationMustBePositive() { start().changeDuration(0); }

    @Test(expected = IllegalStateException.class)
    public void unacknowledgedAllergyBlocksActivation() {
        client.getRecord().addAllergy("Penicillin");
        system.agreeEstimate(readyCourse(), true);
    }

    @Test
    public void acknowledgedAllergyAllowsActivation() {
        client.getRecord().addAllergy("Penicillin");
        TreatmentCourse c = readyCourse();
        c.acknowledgeAllergies();
        assertTrue(system.agreeEstimate(c, true));
    }

    @Test
    public void coverIsCappedAtPolicyLimit() {
        insure(number -> true);
        CoverResult r = system.verifyInsuranceCover(readyCourse());
        assertMoney("100", r.insurerPays());
        assertFalse(r.pending());
    }

    @Test
    public void rejectedPolicyPaysNothing() {
        insure(number -> false);
        assertMoney("0",
        system.verifyInsuranceCover(readyCourse()).insurerPays());
    }

    @Test
    public void unavailableInsurerLeavesCoverPending() {
        insure(number -> { throw new RuntimeException("offline"); });
        assertTrue(system.verifyInsuranceCover(readyCourse()).pending());
    }

    @Test
    public void agreementActivatesRecordsAndNotifies() {
        TreatmentCourse c = readyCourse();
        assertTrue(system.agreeEstimate(c, true));
        assertEquals(CourseStatus.ACTIVE, c.getStatus());
        assertTrue(client.getRecord().getCourses().contains(c));
        assertEquals(List.of("Sara Ali", "Dr Khan"), sent);
    }

    @Test
    public void historyIsGroupedByCategoryAndDate() {
        system.agreeEstimate(readyCourse(), true);
        LocalDate today = LocalDate.now();
        assertTrue(client.getRecord().getHistory(today,
        today).containsKey("Consultation"));
        assertTrue(client.getRecord().getHistory(today.plusDays(1),
        today.plusDays(2)).isEmpty());
    }

    @Test
    public void decliningRemovesCourseAndFreesBooking() {
        TreatmentCourse c = readyCourse();
        assertFalse(system.agreeEstimate(c, false));
        assertTrue(system.listTreatmentCourses().isEmpty());
        assertTrue(c.getContact().isAvailable(TIME));
        assertTrue(sent.isEmpty());
    }

    @Test(expected = IllegalStateException.class)
    public void activeCourseCannotBeDeclined() {
        TreatmentCourse c = readyCourse();
        system.agreeEstimate(c, true);
        system.agreeEstimate(c, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativeFeeIsRejected() { new Consultation("Bad", money("-1")); }

    @Test
    public void clientPaysWhatInsurerDoesNot() {
        CoverResult r = new CoverResult(money("100"), false);
        assertMoney("250", r.clientShare(money("350")));
    }
}
