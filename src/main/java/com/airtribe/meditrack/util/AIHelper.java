package com.airtribe.meditrack.util;

import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * AI Helper — Rule-based doctor recommendation and appointment slot suggestion.
 * Demonstrates the AI feature bonus.
 */
public final class AIHelper {

    // Symptom → Specialization mapping (rule-based)
    private static final Map<String, Specialization> SYMPTOM_MAP = new HashMap<>();

    static {
        // Cardiology
        SYMPTOM_MAP.put("chest pain", Specialization.CARDIOLOGY);
        SYMPTOM_MAP.put("heart palpitations", Specialization.CARDIOLOGY);
        SYMPTOM_MAP.put("shortness of breath", Specialization.CARDIOLOGY);
        SYMPTOM_MAP.put("high blood pressure", Specialization.CARDIOLOGY);

        // Dermatology
        SYMPTOM_MAP.put("skin rash", Specialization.DERMATOLOGY);
        SYMPTOM_MAP.put("acne", Specialization.DERMATOLOGY);
        SYMPTOM_MAP.put("eczema", Specialization.DERMATOLOGY);
        SYMPTOM_MAP.put("itching", Specialization.DERMATOLOGY);

        // Orthopedics
        SYMPTOM_MAP.put("back pain", Specialization.ORTHOPEDICS);
        SYMPTOM_MAP.put("joint pain", Specialization.ORTHOPEDICS);
        SYMPTOM_MAP.put("fracture", Specialization.ORTHOPEDICS);
        SYMPTOM_MAP.put("bone pain", Specialization.ORTHOPEDICS);

        // Pediatrics
        SYMPTOM_MAP.put("child fever", Specialization.PEDIATRICS);
        SYMPTOM_MAP.put("childhood vaccination", Specialization.PEDIATRICS);
        SYMPTOM_MAP.put("growth issues", Specialization.PEDIATRICS);

        // Neurology
        SYMPTOM_MAP.put("headache", Specialization.NEUROLOGY);
        SYMPTOM_MAP.put("migraine", Specialization.NEUROLOGY);
        SYMPTOM_MAP.put("dizziness", Specialization.NEUROLOGY);
        SYMPTOM_MAP.put("numbness", Specialization.NEUROLOGY);
        SYMPTOM_MAP.put("seizure", Specialization.NEUROLOGY);

        // ENT
        SYMPTOM_MAP.put("ear pain", Specialization.ENT);
        SYMPTOM_MAP.put("sore throat", Specialization.ENT);
        SYMPTOM_MAP.put("hearing loss", Specialization.ENT);
        SYMPTOM_MAP.put("sinus", Specialization.ENT);
        SYMPTOM_MAP.put("nasal congestion", Specialization.ENT);

        // Ophthalmology
        SYMPTOM_MAP.put("blurred vision", Specialization.OPHTHALMOLOGY);
        SYMPTOM_MAP.put("eye pain", Specialization.OPHTHALMOLOGY);
        SYMPTOM_MAP.put("red eyes", Specialization.OPHTHALMOLOGY);

        // General
        SYMPTOM_MAP.put("fever", Specialization.GENERAL);
        SYMPTOM_MAP.put("cold", Specialization.GENERAL);
        SYMPTOM_MAP.put("cough", Specialization.GENERAL);
        SYMPTOM_MAP.put("fatigue", Specialization.GENERAL);
        SYMPTOM_MAP.put("body ache", Specialization.GENERAL);
    }

    private AIHelper() {
        // utility class
    }

    /**
     * Recommend a specialization based on symptoms.
     * 
     * @param symptoms list of symptom strings
     * @return the recommended Specialization, or GENERAL if no match
     */
    public static Specialization recommendSpecialization(List<String> symptoms) {
        Map<Specialization, Integer> scores = new HashMap<>();
        for (String symptom : symptoms) {
            String lower = symptom.toLowerCase().trim();
            for (Map.Entry<String, Specialization> entry : SYMPTOM_MAP.entrySet()) {
                if (lower.contains(entry.getKey()) || entry.getKey().contains(lower)) {
                    scores.merge(entry.getValue(), 1, Integer::sum);
                }
            }
        }
        if (scores.isEmpty())
            return Specialization.GENERAL;
        return scores.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(Specialization.GENERAL);
    }

    /**
     * Recommend doctors based on symptoms from the given list.
     * 
     * @param symptoms   patient symptoms
     * @param allDoctors all available doctors
     * @return list of matching doctors sorted by fee (ascending)
     */
    public static List<Doctor> recommendDoctors(List<String> symptoms, List<Doctor> allDoctors) {
        Specialization recommended = recommendSpecialization(symptoms);
        System.out.println("🤖 AI Recommendation: Based on symptoms, suggested specialization → "
                + recommended.getDisplayName());

        return allDoctors.stream()
                .filter(d -> d.getSpecialization() == recommended)
                .sorted(Comparator.comparingDouble(Doctor::getConsultationFee))
                .collect(Collectors.toList());
    }

    /**
     * Suggest available appointment slots for a doctor on upcoming days.
     * 
     * @param doctor    the doctor
     * @param daysAhead number of days to show
     * @return map of date → available slots
     */
    public static Map<String, List<String>> suggestSlots(Doctor doctor, int daysAhead) {
        Map<String, List<String>> slotMap = new LinkedHashMap<>();
        List<String> baseSlots = doctor.getAvailableSlots();
        for (int i = 1; i <= daysAhead; i++) {
            LocalDate date = LocalDate.now().plusDays(i);
            slotMap.put(date.toString(), new ArrayList<>(baseSlots));
        }
        return slotMap;
    }
}
