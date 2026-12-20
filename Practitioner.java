package com.mycompany.lhmhanan;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

public abstract class Practitioner {

    private final String name;
    private final String speciality;
    private final Set<LocalDateTime> bookings = new HashSet<>();
    protected Practitioner(String name, String speciality) {
        this.name = name;
        this.speciality = speciality;
    }

    public String getName() { return name; }
    public String getSpeciality() { return speciality; }
    public boolean isAvailable(LocalDateTime time) { return !bookings.contains(time); }
    public void reserve(LocalDateTime time) { bookings.add(time); }
    public void release(LocalDateTime time) { bookings.remove(time); }

    public abstract BigDecimal getRate();
}

Consultant.java
package com.mycompany.lhmhanan;

import java.math.BigDecimal;

public class Consultant extends Practitioner {

    public Consultant(String name, String speciality) { super(name, speciality); }

    @Override
    public BigDecimal getRate() { return new BigDecimal("150"); }
}
