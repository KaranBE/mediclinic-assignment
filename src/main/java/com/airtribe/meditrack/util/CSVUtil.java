package com.airtribe.meditrack.util;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.*;

import java.io.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * CSV utility for saving and loading entities.
 * Demonstrates:
 * - File I/O with BufferedReader/BufferedWriter
 * - try-with-resources
 * - String.split(",") for CSV parsing
 */
public final class CSVUtil {

    private CSVUtil() {
        // utility class
    }

    // =========== DOCTORS ===========

    public static void saveDoctors(List<Doctor> doctors) {
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(Constants.DOCTORS_FILE))) {
            writer.write("id,name,age,gender,phone,email,specialization,fee");
            writer.newLine();
            for (Doctor d : doctors) {
                writer.write(String.join(",",
                        d.getId(), d.getName(), String.valueOf(d.getAge()),
                        d.getGender(), d.getPhone(), d.getEmail(),
                        d.getSpecialization().name(), String.valueOf(d.getConsultationFee())));
                writer.newLine();
            }
            System.out.println("✅ Doctors saved to " + Constants.DOCTORS_FILE);
        } catch (IOException e) {
            System.out.println("❌ Error saving doctors: " + e.getMessage());
        }
    }

    public static List<Doctor> loadDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        File file = new File(Constants.DOCTORS_FILE);
        if (!file.exists())
            return doctors;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 8) {
                    Doctor d = new Doctor(
                            parts[0].trim(), parts[1].trim(),
                            Integer.parseInt(parts[2].trim()), parts[3].trim(),
                            parts[4].trim(), parts[5].trim(),
                            Specialization.valueOf(parts[6].trim()),
                            Double.parseDouble(parts[7].trim()));
                    doctors.add(d);
                }
            }
            System.out.println("✅ Loaded " + doctors.size() + " doctors from " + Constants.DOCTORS_FILE);
        } catch (IOException e) {
            System.out.println("❌ Error loading doctors: " + e.getMessage());
        }
        return doctors;
    }

    // =========== PATIENTS ===========

    public static void savePatients(List<Patient> patients) {
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(Constants.PATIENTS_FILE))) {
            writer.write("id,name,age,gender,phone,email,symptoms");
            writer.newLine();
            for (Patient p : patients) {
                String symptoms = String.join(";", p.getSymptoms());
                writer.write(String.join(",",
                        p.getId(), p.getName(), String.valueOf(p.getAge()),
                        p.getGender(), p.getPhone(), p.getEmail(), symptoms));
                writer.newLine();
            }
            System.out.println("✅ Patients saved to " + Constants.PATIENTS_FILE);
        } catch (IOException e) {
            System.out.println("❌ Error saving patients: " + e.getMessage());
        }
    }

    public static List<Patient> loadPatients() {
        List<Patient> patients = new ArrayList<>();
        File file = new File(Constants.PATIENTS_FILE);
        if (!file.exists())
            return patients;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    Patient p = new Patient(
                            parts[0].trim(), parts[1].trim(),
                            Integer.parseInt(parts[2].trim()), parts[3].trim(),
                            parts[4].trim(), parts[5].trim());
                    if (parts.length >= 7 && !parts[6].trim().isEmpty()) {
                        String[] symptoms = parts[6].trim().split(";");
                        for (String s : symptoms) {
                            if (!s.isBlank())
                                p.addSymptom(s.trim());
                        }
                    }
                    patients.add(p);
                }
            }
            System.out.println("✅ Loaded " + patients.size() + " patients from " + Constants.PATIENTS_FILE);
        } catch (IOException e) {
            System.out.println("❌ Error loading patients: " + e.getMessage());
        }
        return patients;
    }

    // =========== APPOINTMENTS ===========

    public static void saveAppointments(List<Appointment> appointments) {
        ensureDataDir();
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(Constants.APPOINTMENTS_FILE))) {
            writer.write("id,doctorId,patientId,dateTime,timeSlot,status");
            writer.newLine();
            for (Appointment a : appointments) {
                writer.write(String.join(",",
                        a.getId(),
                        a.getDoctor() != null ? a.getDoctor().getId() : "",
                        a.getPatient() != null ? a.getPatient().getId() : "",
                        a.getDateTime() != null ? a.getDateTime().toString() : "",
                        a.getTimeSlot() != null ? a.getTimeSlot() : "",
                        a.getStatus().name()));
                writer.newLine();
            }
            System.out.println("✅ Appointments saved to " + Constants.APPOINTMENTS_FILE);
        } catch (IOException e) {
            System.out.println("❌ Error saving appointments: " + e.getMessage());
        }
    }

    public static List<Appointment> loadAppointments(DataStore<Doctor> doctorStore,
            DataStore<Patient> patientStore) {
        List<Appointment> appointments = new ArrayList<>();
        File file = new File(Constants.APPOINTMENTS_FILE);
        if (!file.exists())
            return appointments;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    Doctor doctor = doctorStore.getById(parts[1].trim());
                    Patient patient = patientStore.getById(parts[2].trim());
                    LocalDateTime dateTime = null;
                    try {
                        dateTime = LocalDateTime.parse(parts[3].trim());
                    } catch (Exception ignored) {
                    }

                    Appointment a = new Appointment(
                            parts[0].trim(), doctor, patient,
                            dateTime, parts[4].trim());
                    a.setStatus(AppointmentStatus.valueOf(parts[5].trim()));
                    appointments.add(a);
                }
            }
            System.out.println("✅ Loaded " + appointments.size() + " appointments from " + Constants.APPOINTMENTS_FILE);
        } catch (IOException e) {
            System.out.println("❌ Error loading appointments: " + e.getMessage());
        }
        return appointments;
    }

    // =========== HELPER ===========

    private static void ensureDataDir() {
        File dir = new File(Constants.DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
}
