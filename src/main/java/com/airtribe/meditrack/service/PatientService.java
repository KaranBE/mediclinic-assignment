package com.airtribe.meditrack.service;

import com.airtribe.meditrack.entity.Patient;
import com.airtribe.meditrack.util.DataStore;
import com.airtribe.meditrack.util.IdGenerator;
import com.airtribe.meditrack.util.Validator;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service class for Patient CRUD operations and search.
 * Demonstrates overloaded searchPatient() for polymorphism (by ID, name, age).
 */
public class PatientService {

    private final DataStore<Patient> patientStore;

    public PatientService(DataStore<Patient> patientStore) {
        this.patientStore = patientStore;
    }

    // ====== CRUD ======

    public Patient addPatient(String name, int age, String gender,
            String phone, String email) {
        Validator.validateName(name);
        Validator.validateAge(age);
        Validator.validateGender(gender);
        Validator.validatePhone(phone);
        Validator.validateEmail(email);

        String id = IdGenerator.getInstance().generatePatientId();
        Patient patient = new Patient(id, name, age, gender, phone, email);
        patientStore.add(id, patient);
        System.out.println("✅ Patient added: " + patient.getSummary() + " [ID: " + id + "]");
        return patient;
    }

    public Patient getPatient(String id) {
        return patientStore.getById(id);
    }

    public List<Patient> getAllPatients() {
        return patientStore.getAll();
    }

    public boolean updatePatient(String id, String name, int age, String gender,
            String phone, String email) {
        Patient existing = patientStore.getById(id);
        if (existing == null) {
            System.out.println("❌ Patient not found: " + id);
            return false;
        }
        Validator.validateName(name);
        Validator.validateAge(age);
        Validator.validateGender(gender);
        Validator.validatePhone(phone);
        Validator.validateEmail(email);

        Patient updated = new Patient(id, name, age, gender, phone, email);
        updated.setMedicalHistory(existing.getMedicalHistory());
        updated.setSymptoms(existing.getSymptoms());
        patientStore.update(id, updated);
        System.out.println("✅ Patient updated: " + updated.getSummary());
        return true;
    }

    public boolean deletePatient(String id) {
        if (patientStore.remove(id)) {
            System.out.println("✅ Patient removed: " + id);
            return true;
        }
        System.out.println("❌ Patient not found: " + id);
        return false;
    }

    // ====== POLYMORPHISM: Overloaded search methods ======

    /**
     * Search by keyword (name, ID, phone).
     */
    public List<Patient> searchPatient(String keyword) {
        return patientStore.filter(p -> p.search(keyword));
    }

    /**
     * Search by exact age — overloaded method demonstrating polymorphism.
     */
    public List<Patient> searchPatient(int age) {
        return patientStore.getAll().stream()
                .filter(p -> Patient.searchPatient(p, age))
                .collect(Collectors.toList());
    }

    /**
     * Search by name with partial match — overloaded with different semantics.
     */
    public List<Patient> searchPatientByName(String name) {
        return patientStore.getAll().stream()
                .filter(p -> Patient.searchPatientByName(p, name))
                .collect(Collectors.toList());
    }

    // ====== SYMPTOM MANAGEMENT ======

    public void addSymptom(String patientId, String symptom) {
        Patient p = patientStore.getById(patientId);
        if (p != null) {
            p.addSymptom(symptom);
            System.out.println("✅ Symptom added for " + p.getName() + ": " + symptom);
        } else {
            System.out.println("❌ Patient not found: " + patientId);
        }
    }

    public void addMedicalHistory(String patientId, String entry) {
        Patient p = patientStore.getById(patientId);
        if (p != null) {
            p.addMedicalHistory(entry);
            System.out.println("✅ Medical history added for " + p.getName());
        } else {
            System.out.println("❌ Patient not found: " + patientId);
        }
    }

    // ====== STORE ACCESS ======

    public DataStore<Patient> getStore() {
        return patientStore;
    }
}
