package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Doctor;
import com.airtribe.meditrack.entity.Specialization;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service class for Doctor CRUD operations and analytics.
 * Demonstrates Java Streams and Lambdas for filtering and aggregation.
 */
public class DoctorService {

    private final DataStore<Doctor> doctorStore;

    public DoctorService(DataStore<Doctor> doctorStore) {
        this.doctorStore = doctorStore;
    }

    // ====== CRUD ======

    public Doctor addDoctor(String name, int age, String gender, String phone,
            String email, Specialization specialization, double fee) {
        Validator.validateName(name);
        Validator.validateAge(age);
        Validator.validateGender(gender);
        Validator.validatePhone(phone);
        Validator.validateEmail(email);
        Validator.validatePositive(fee, "Consultation Fee");

        String id = IdGenerator.getInstance().generateDoctorId();
        Doctor doctor = new Doctor(id, name, age, gender, phone, email, specialization, fee);
        doctorStore.add(id, doctor);
        System.out.println("✅ Doctor added: " + doctor.getSummary() + " [ID: " + id + "]");
        return doctor;
    }

    public Doctor getDoctor(String id) {
        return doctorStore.getById(id);
    }

    public List<Doctor> getAllDoctors() {
        return doctorStore.getAll();
    }

    public boolean updateDoctor(String id, String name, int age, String gender,
            String phone, String email,
            Specialization specialization, double fee) {
        Doctor existing = doctorStore.getById(id);
        if (existing == null) {
            System.out.println("❌ Doctor not found: " + id);
            return false;
        }
        Validator.validateName(name);
        Validator.validateAge(age);
        Validator.validateGender(gender);
        Validator.validatePhone(phone);
        Validator.validateEmail(email);
        Validator.validatePositive(fee, "Consultation Fee");

        Doctor updated = new Doctor(id, name, age, gender, phone, email, specialization, fee);
        updated.setAvailableSlots(existing.getAvailableSlots());
        doctorStore.update(id, updated);
        System.out.println("✅ Doctor updated: " + updated.getSummary());
        return true;
    }

    public boolean deleteDoctor(String id) {
        if (doctorStore.remove(id)) {
            System.out.println("✅ Doctor removed: " + id);
            return true;
        }
        System.out.println("❌ Doctor not found: " + id);
        return false;
    }

    // ====== SEARCH ======

    public List<Doctor> searchDoctors(String keyword) {
        return doctorStore.filter(d -> d.search(keyword));
    }

    // ====== STREAMS & LAMBDAS ======

    /**
     * Filter doctors by specialization using streams.
     */
    public List<Doctor> filterBySpecialization(Specialization spec) {
        return doctorStore.getAll().stream()
                .filter(d -> d.getSpecialization() == spec)
                .sorted(Comparator.comparing(Doctor::getName))
                .collect(Collectors.toList());
    }

    /**
     * Compute the average consultation fee across all doctors.
     */
    public double getAverageConsultationFee() {
        return doctorStore.getAll().stream()
                .mapToDouble(Doctor::getConsultationFee)
                .average()
                .orElse(0.0);
    }

    /**
     * Get fee statistics: min, max, average.
     */
    public Map<String, Double> getFeeStatistics() {
        List<Doctor> doctors = doctorStore.getAll();
        double min = doctors.stream().mapToDouble(Doctor::getConsultationFee).min().orElse(0);
        double max = doctors.stream().mapToDouble(Doctor::getConsultationFee).max().orElse(0);
        double avg = doctors.stream().mapToDouble(Doctor::getConsultationFee).average().orElse(0);
        return Map.of("min", min, "max", max, "average", avg);
    }

    /**
     * Group doctors by specialization.
     */
    public Map<Specialization, List<Doctor>> groupBySpecialization() {
        return doctorStore.getAll().stream()
                .collect(Collectors.groupingBy(Doctor::getSpecialization));
    }

    // ====== STORE ACCESS ======

    public DataStore<Doctor> getStore() {
        return doctorStore;
    }
}
