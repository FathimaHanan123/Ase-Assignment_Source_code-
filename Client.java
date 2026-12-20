package com.mycompany.lhmhanan;

import java.util.ArrayList;
import java.util.List;

/** A patient of LHM. */
public class Client {

    private final String clientId;
    private final String fullName;
    private final MedicalRecord record = new MedicalRecord(); // composition (1)
    private InsurancePolicy policy; // 0..1
    public Client(String clientId, String fullName) {
        this.clientId = clientId;
        this.fullName = fullName;
    }

    public String getClientId() { return clientId; }
    public String getFullName() { return fullName; }
    public MedicalRecord getRecord() { return record; }
    public InsurancePolicy getPolicy() { return policy; }
    public void setPolicy(InsurancePolicy policy) { this.policy = policy; }
}
