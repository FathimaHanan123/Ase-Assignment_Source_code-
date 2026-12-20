package com.mycompany.lhmhanan;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** A client's allergies and previous treatment courses. */
public class MedicalRecord {

    private final List<String> allergies = new ArrayList<>();
    private final List<TreatmentCourse> courses = new ArrayList<>();
    public void addAllergy(String allergy) { allergies.add(allergy); }
    public List<String> getAllergies() { return List.copyOf(allergies); }
    void addCourse(TreatmentCourse course) { courses.add(course); }
    public List<TreatmentCourse> getCourses() { return List.copyOf(courses); }

    /** Treatments started between two dates (inclusive), grouped by category. */
    public Map<String, List<String>> getHistory(LocalDate from, LocalDate to) {
        Map<String, List<String>> history = new TreeMap<>();
        for (TreatmentCourse c : courses) {
            LocalDate date = c.getStartDate();
            if (date.isBefore(from) || date.isAfter(to)) continue;
            for (Service s : c.getServices())
                history.computeIfAbsent(s.getClass().getSimpleName(), k -> new ArrayList<>())
                    .add(date + " " + s.getDescription());
        }
        return history;
    }
}
