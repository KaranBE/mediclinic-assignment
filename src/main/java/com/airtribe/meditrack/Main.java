package com.airtribe.meditrack;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.service.*;
import com.airtribe.meditrack.util.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Main entry point — menu-driven console UI for MediTrack.
 * Demonstrates:
 * - Command-line arg parsing (--loadData)
 * - Console I/O with Scanner
 * - Integration of all subsystems
 */
public class Main {

    // Data stores (generic)
    private static final DataStore<Doctor> doctorStore = new DataStore<>();
    private static final DataStore<Patient> patientStore = new DataStore<>();
    private static final DataStore<Appointment> appointmentStore = new DataStore<>();
    private static final DataStore<Bill> billStore = new DataStore<>();

    // Services
    private static DoctorService doctorService;
    private static PatientService patientService;
    private static AppointmentService appointmentService;
    private static BillingService billingService;

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Trigger Constants static block
        String appName = Constants.APP_NAME;

        // Initialize services
        doctorService = new DoctorService(doctorStore);
        patientService = new PatientService(patientStore);
        appointmentService = new AppointmentService(appointmentStore);
        billingService = new BillingService(billStore);

        // Register Observer
        appointmentService.addObserver(new ConsoleNotifier());

        // Check for --loadData argument
        for (String arg : args) {
            if (arg.equalsIgnoreCase("--loadData")) {
                loadPersistedData();
                break;
            }
        }

        // Main menu loop
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> patientMenu();
                case 2 -> doctorMenu();
                case 3 -> appointmentMenu();
                case 4 -> billingMenu();
                case 5 -> aiMenu();
                case 6 -> analyticsMenu();
                case 7 -> {
                    saveAllData();
                    running = false;
                }
                default -> System.out.println("⚠ Invalid option. Try again.");
            }
        }
        System.out.println("\n👋 Thank you for using " + Constants.APP_NAME + "! Goodbye.");
        scanner.close();
    }

    // ============================================================
    // MAIN MENU
    // ============================================================
    private static void printMainMenu() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║         🏥 MEDITRACK — MAIN MENU         ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  1. 👤 Patient Management                ║");
        System.out.println("║  2. 🩺 Doctor Management                 ║");
        System.out.println("║  3. 📅 Appointments                      ║");
        System.out.println("║  4. 💳 Billing                           ║");
        System.out.println("║  5. 🤖 AI Features                       ║");
        System.out.println("║  6. 📊 Analytics                         ║");
        System.out.println("║  7. 💾 Save & Exit                       ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    // ============================================================
    // PATIENT MENU
    // ============================================================
    private static void patientMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- 👤 Patient Management ---");
            System.out.println("1. Add Patient");
            System.out.println("2. View All Patients");
            System.out.println("3. Update Patient");
            System.out.println("4. Delete Patient");
            System.out.println("5. Search Patient");
            System.out.println("6. Add Symptoms");
            System.out.println("0. Back");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> addPatient();
                case 2 -> viewAllPatients();
                case 3 -> updatePatient();
                case 4 -> deletePatient();
                case 5 -> searchPatient();
                case 6 -> addSymptoms();
                case 0 -> back = true;
                default -> System.out.println("⚠ Invalid option.");
            }
        }
    }

    private static void addPatient() {
        System.out.println("\n--- Add New Patient ---");
        String name = readLine("Name: ");
        int age = readInt("Age: ");
        String gender = readLine("Gender (M/F/Other): ");
        String phone = readLine("Phone (10 digits): ");
        String email = readLine("Email: ");
        try {
            patientService.addPatient(name, age, gender, phone, email);
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private static void viewAllPatients() {
        List<Patient> patients = patientService.getAllPatients();
        if (patients.isEmpty()) {
            System.out.println("📭 No patients registered.");
            return;
        }
        System.out.println("\n--- All Patients (" + patients.size() + ") ---");
        patients.forEach(p -> System.out.println("  " + p));
    }

    private static void updatePatient() {
        String id = readLine("Patient ID to update: ");
        Patient existing = patientService.getPatient(id);
        if (existing == null) {
            System.out.println("❌ Patient not found.");
            return;
        }
        System.out.println("Current: " + existing);
        String name = readLine("New Name [" + existing.getName() + "]: ");
        if (name.isBlank())
            name = existing.getName();
        int age = readInt("New Age [" + existing.getAge() + "]: ", existing.getAge());
        String gender = readLine("New Gender [" + existing.getGender() + "]: ");
        if (gender.isBlank())
            gender = existing.getGender();
        String phone = readLine("New Phone [" + existing.getPhone() + "]: ");
        if (phone.isBlank())
            phone = existing.getPhone();
        String email = readLine("New Email [" + existing.getEmail() + "]: ");
        if (email.isBlank())
            email = existing.getEmail();
        try {
            patientService.updatePatient(id, name, age, gender, phone, email);
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private static void deletePatient() {
        String id = readLine("Patient ID to delete: ");
        patientService.deletePatient(id);
    }

    private static void searchPatient() {
        System.out.println("Search by: 1. Keyword  2. Age");
        int choice = readInt("Choice: ");
        if (choice == 1) {
            String keyword = readLine("Enter keyword: ");
            List<Patient> results = patientService.searchPatient(keyword);
            printSearchResults("Patients", results);
        } else if (choice == 2) {
            int age = readInt("Enter age: ");
            List<Patient> results = patientService.searchPatient(age);
            printSearchResults("Patients", results);
        }
    }

    private static void addSymptoms() {
        String id = readLine("Patient ID: ");
        Patient p = patientService.getPatient(id);
        if (p == null) {
            System.out.println("❌ Patient not found.");
            return;
        }
        System.out.println("Patient: " + p.getName());
        String symptoms = readLine("Enter symptoms (comma-separated): ");
        for (String s : symptoms.split(",")) {
            if (!s.trim().isBlank()) {
                patientService.addSymptom(id, s.trim());
            }
        }
    }

    // ============================================================
    // DOCTOR MENU
    // ============================================================
    private static void doctorMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- 🩺 Doctor Management ---");
            System.out.println("1. Add Doctor");
            System.out.println("2. View All Doctors");
            System.out.println("3. Update Doctor");
            System.out.println("4. Delete Doctor");
            System.out.println("5. Search Doctor");
            System.out.println("0. Back");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> addDoctor();
                case 2 -> viewAllDoctors();
                case 3 -> updateDoctor();
                case 4 -> deleteDoctor();
                case 5 -> searchDoctor();
                case 0 -> back = true;
                default -> System.out.println("⚠ Invalid option.");
            }
        }
    }

    private static void addDoctor() {
        System.out.println("\n--- Add New Doctor ---");
        String name = readLine("Name: ");
        int age = readInt("Age: ");
        String gender = readLine("Gender (M/F/Other): ");
        String phone = readLine("Phone (10 digits): ");
        String email = readLine("Email: ");
        System.out.println("Specializations:");
        Specialization[] specs = Specialization.values();
        for (int i = 0; i < specs.length; i++) {
            System.out.println("  " + (i + 1) + ". " + specs[i].getDisplayName());
        }
        int specChoice = readInt("Choose specialization (1-" + specs.length + "): ");
        Specialization specialization = (specChoice >= 1 && specChoice <= specs.length)
                ? specs[specChoice - 1]
                : Specialization.GENERAL;
        double fee = readDouble("Consultation Fee (₹): ");
        try {
            doctorService.addDoctor(name, age, gender, phone, email, specialization, fee);
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private static void viewAllDoctors() {
        List<Doctor> doctors = doctorService.getAllDoctors();
        if (doctors.isEmpty()) {
            System.out.println("📭 No doctors registered.");
            return;
        }
        System.out.println("\n--- All Doctors (" + doctors.size() + ") ---");
        doctors.forEach(d -> System.out.println("  " + d));
    }

    private static void updateDoctor() {
        String id = readLine("Doctor ID to update: ");
        Doctor existing = doctorService.getDoctor(id);
        if (existing == null) {
            System.out.println("❌ Doctor not found.");
            return;
        }
        System.out.println("Current: " + existing);
        String name = readLine("New Name [" + existing.getName() + "]: ");
        if (name.isBlank())
            name = existing.getName();
        int age = readInt("New Age [" + existing.getAge() + "]: ", existing.getAge());
        String gender = readLine("New Gender [" + existing.getGender() + "]: ");
        if (gender.isBlank())
            gender = existing.getGender();
        String phone = readLine("New Phone [" + existing.getPhone() + "]: ");
        if (phone.isBlank())
            phone = existing.getPhone();
        String email = readLine("New Email [" + existing.getEmail() + "]: ");
        if (email.isBlank())
            email = existing.getEmail();
        Specialization specialization = existing.getSpecialization();
        String specInput = readLine("New Specialization [" + specialization.name() + "] (enter to keep): ");
        if (!specInput.isBlank()) {
            try {
                specialization = Specialization.valueOf(specInput.toUpperCase());
            } catch (IllegalArgumentException e) {
                System.out.println("⚠ Invalid specialization. Keeping current.");
            }
        }
        double fee = readDouble("New Fee [" + existing.getConsultationFee() + "]: ",
                existing.getConsultationFee());
        try {
            doctorService.updateDoctor(id, name, age, gender, phone, email, specialization, fee);
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private static void deleteDoctor() {
        String id = readLine("Doctor ID to delete: ");
        doctorService.deleteDoctor(id);
    }

    private static void searchDoctor() {
        String keyword = readLine("Enter search keyword: ");
        List<Doctor> results = doctorService.searchDoctors(keyword);
        printSearchResults("Doctors", results);
    }

    // ============================================================
    // APPOINTMENT MENU
    // ============================================================
    private static void appointmentMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- 📅 Appointments ---");
            System.out.println("1. Book Appointment");
            System.out.println("2. View All Appointments");
            System.out.println("3. Cancel Appointment");
            System.out.println("4. View by Doctor");
            System.out.println("0. Back");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> bookAppointment();
                case 2 -> viewAllAppointments();
                case 3 -> cancelAppointment();
                case 4 -> viewByDoctor();
                case 0 -> back = true;
                default -> System.out.println("⚠ Invalid option.");
            }
        }
    }

    private static void bookAppointment() {
        System.out.println("\n--- Book Appointment ---");
        if (doctorService.getAllDoctors().isEmpty()) {
            System.out.println("❌ No doctors available. Add a doctor first.");
            return;
        }
        if (patientService.getAllPatients().isEmpty()) {
            System.out.println("❌ No patients registered. Add a patient first.");
            return;
        }

        String patientId = readLine("Patient ID: ");
        Patient patient = patientService.getPatient(patientId);
        if (patient == null) {
            System.out.println("❌ Patient not found.");
            return;
        }

        String doctorId = readLine("Doctor ID: ");
        Doctor doctor = doctorService.getDoctor(doctorId);
        if (doctor == null) {
            System.out.println("❌ Doctor not found.");
            return;
        }

        System.out.println("Available slots for Dr. " + doctor.getName() + ":");
        List<String> slots = doctor.getAvailableSlots();
        if (slots.isEmpty()) {
            System.out.println("❌ No available slots.");
            return;
        }
        for (int i = 0; i < slots.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + slots.get(i));
        }
        int slotChoice = readInt("Choose slot (1-" + slots.size() + "): ");
        if (slotChoice < 1 || slotChoice > slots.size()) {
            System.out.println("⚠ Invalid slot choice.");
            return;
        }
        String timeSlot = slots.get(slotChoice - 1);

        String dateStr = readLine("Date (dd-MM-yyyy): ");
        LocalDate date = DateUtil.parseDate(dateStr);
        if (date == null)
            return;

        LocalDateTime dateTime = date.atTime(
                Integer.parseInt(timeSlot.split(":")[0]),
                Integer.parseInt(timeSlot.split(":")[1]));

        appointmentService.createAppointment(doctor, patient, dateTime, timeSlot);
    }

    private static void viewAllAppointments() {
        List<Appointment> appointments = appointmentService.getAllAppointments();
        if (appointments.isEmpty()) {
            System.out.println("📭 No appointments.");
            return;
        }
        System.out.println("\n--- All Appointments (" + appointments.size() + ") ---");
        appointments.forEach(a -> System.out.println("  " + a));
    }

    private static void cancelAppointment() {
        String id = readLine("Appointment ID to cancel: ");
        try {
            appointmentService.cancelAppointment(id);
        } catch (AppointmentNotFoundException e) {
            System.out.println("❌ " + e.getMessage());
        }
    }

    private static void viewByDoctor() {
        String doctorId = readLine("Doctor ID: ");
        List<Appointment> appointments = appointmentService.getAppointmentsByDoctor(doctorId);
        if (appointments.isEmpty()) {
            System.out.println("📭 No appointments for this doctor.");
            return;
        }
        appointments.forEach(a -> System.out.println("  " + a));
    }

    // ============================================================
    // BILLING MENU
    // ============================================================
    private static void billingMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- 💳 Billing ---");
            System.out.println("1. Generate Bill");
            System.out.println("2. View All Bills");
            System.out.println("3. View Bill Summary");
            System.out.println("0. Back");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> generateBill();
                case 2 -> viewAllBills();
                case 3 -> viewBillSummary();
                case 0 -> back = true;
                default -> System.out.println("⚠ Invalid option.");
            }
        }
    }

    private static void generateBill() {
        String aptId = readLine("Appointment ID: ");
        Appointment apt = appointmentStore.getById(aptId);
        if (apt == null) {
            System.out.println("❌ Appointment not found.");
            return;
        }
        System.out.println("Bill type: 1. CONSULTATION  2. PROCEDURE  3. FOLLOWUP");
        int typeChoice = readInt("Choose: ");
        String billType = switch (typeChoice) {
            case 2 -> "PROCEDURE";
            case 3 -> "FOLLOWUP";
            default -> "CONSULTATION";
        };
        billingService.generateBill(apt, billType);
    }

    private static void viewAllBills() {
        List<Bill> bills = billingService.getAllBills();
        if (bills.isEmpty()) {
            System.out.println("📭 No bills generated.");
            return;
        }
        System.out.println("\n--- All Bills (" + bills.size() + ") ---");
        bills.forEach(b -> System.out.println("  " + b));
    }

    private static void viewBillSummary() {
        String billId = readLine("Bill ID: ");
        BillSummary summary = billingService.getBillSummary(billId);
        if (summary != null) {
            System.out.println(summary);
        }
    }

    // ============================================================
    // AI MENU
    // ============================================================
    private static void aiMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- 🤖 AI Features ---");
            System.out.println("1. Recommend Doctor by Symptoms");
            System.out.println("2. Suggest Appointment Slots");
            System.out.println("0. Back");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> recommendDoctor();
                case 2 -> suggestSlots();
                case 0 -> back = true;
                default -> System.out.println("⚠ Invalid option.");
            }
        }
    }

    private static void recommendDoctor() {
        String patientId = readLine("Patient ID (or press Enter to type symptoms): ");
        List<String> symptoms;
        if (!patientId.isBlank()) {
            Patient p = patientService.getPatient(patientId);
            if (p == null) {
                System.out.println("❌ Patient not found.");
                return;
            }
            symptoms = p.getSymptoms();
            if (symptoms.isEmpty()) {
                System.out.println("⚠ No symptoms recorded. Add symptoms first.");
                return;
            }
            System.out.println("Symptoms: " + String.join(", ", symptoms));
        } else {
            String input = readLine("Enter symptoms (comma-separated): ");
            symptoms = List.of(input.split(","));
        }

        List<Doctor> recommended = AIHelper.recommendDoctors(symptoms, doctorService.getAllDoctors());
        if (recommended.isEmpty()) {
            System.out.println("⚠ No matching doctors found. Consult a General practitioner.");
        } else {
            System.out.println("\n📋 Recommended Doctors:");
            recommended.forEach(d -> System.out.println("  " + d.getSummary()));
        }
    }

    private static void suggestSlots() {
        String doctorId = readLine("Doctor ID: ");
        Doctor doctor = doctorService.getDoctor(doctorId);
        if (doctor == null) {
            System.out.println("❌ Doctor not found.");
            return;
        }
        Map<String, List<String>> slots = AIHelper.suggestSlots(doctor, 3);
        System.out.println("\n📅 Suggested Slots for Dr. " + doctor.getName() + ":");
        slots.forEach((date, slotList) -> {
            System.out.println("  📆 " + date + ": " + String.join(", ", slotList));
        });
    }

    // ============================================================
    // ANALYTICS MENU
    // ============================================================
    private static void analyticsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- 📊 Analytics ---");
            System.out.println("1. Appointments per Doctor");
            System.out.println("2. Average Consultation Fee");
            System.out.println("3. Fee Statistics");
            System.out.println("4. Doctors by Specialization");
            System.out.println("5. Appointment Status Summary");
            System.out.println("6. Total Revenue");
            System.out.println("0. Back");

            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1 -> {
                    Map<String, Long> aptsPerDoc = appointmentService.getAppointmentsPerDoctor();
                    if (aptsPerDoc.isEmpty()) {
                        System.out.println("📭 No data.");
                    } else {
                        System.out.println("\n📊 Appointments per Doctor:");
                        aptsPerDoc.forEach(
                                (doc, count) -> System.out.println("  " + doc + ": " + count + " appointments"));
                    }
                }
                case 2 -> {
                    double avg = doctorService.getAverageConsultationFee();
                    System.out.printf("  Average Fee: ₹%.2f%n", avg);
                }
                case 3 -> {
                    Map<String, Double> stats = doctorService.getFeeStatistics();
                    System.out.printf("  Min: ₹%.2f  |  Max: ₹%.2f  |  Avg: ₹%.2f%n",
                            stats.get("min"), stats.get("max"), stats.get("average"));
                }
                case 4 -> {
                    Map<Specialization, List<Doctor>> grouped = doctorService.groupBySpecialization();
                    grouped.forEach((spec, docs) -> {
                        System.out.println("  " + spec.getDisplayName() + " (" + docs.size() + "):");
                        docs.forEach(d -> System.out.println("    - " + d.getSummary()));
                    });
                }
                case 5 -> {
                    Map<AppointmentStatus, Long> statusMap = appointmentService.getAppointmentsByStatus();
                    statusMap.forEach((status, count) -> System.out.println("  " + status + ": " + count));
                }
                case 6 -> {
                    double revenue = billingService.getTotalRevenue();
                    System.out.printf("  Total Revenue: ₹%.2f%n", revenue);
                }
                case 0 -> back = true;
                default -> System.out.println("⚠ Invalid option.");
            }
        }
    }

    // ============================================================
    // DATA PERSISTENCE
    // ============================================================
    private static void loadPersistedData() {
        System.out.println("\n📂 Loading persisted data...");
        List<Doctor> doctors = CSVUtil.loadDoctors();
        for (Doctor d : doctors) {
            doctorStore.add(d.getId(), d);
        }

        List<Patient> patients = CSVUtil.loadPatients();
        for (Patient p : patients) {
            patientStore.add(p.getId(), p);
        }

        List<Appointment> appointments = CSVUtil.loadAppointments(doctorStore, patientStore);
        for (Appointment a : appointments) {
            appointmentStore.add(a.getId(), a);
        }

        // Update ID counters based on loaded data
        IdGenerator gen = IdGenerator.getInstance();
        gen.setDoctorCounter(doctors.size());
        gen.setPatientCounter(patients.size());
        gen.setAppointmentCounter(appointments.size());

        System.out.println("📂 Data loading complete.");
    }

    private static void saveAllData() {
        System.out.println("\n💾 Saving data...");
        CSVUtil.saveDoctors(doctorService.getAllDoctors());
        CSVUtil.savePatients(patientService.getAllPatients());
        CSVUtil.saveAppointments(appointmentService.getAllAppointments());
        System.out.println("💾 All data saved.");
    }

    // ============================================================
    // INPUT HELPERS
    // ============================================================
    private static String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int readInt(String prompt) {
        System.out.print(prompt);
        try {
            String line = scanner.nextLine().trim();
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static int readInt(String prompt, int defaultVal) {
        System.out.print(prompt);
        try {
            String line = scanner.nextLine().trim();
            if (line.isBlank())
                return defaultVal;
            return Integer.parseInt(line);
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private static double readDouble(String prompt) {
        System.out.print(prompt);
        try {
            String line = scanner.nextLine().trim();
            return Double.parseDouble(line);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static double readDouble(String prompt, double defaultVal) {
        System.out.print(prompt);
        try {
            String line = scanner.nextLine().trim();
            if (line.isBlank())
                return defaultVal;
            return Double.parseDouble(line);
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    private static <T> void printSearchResults(String label, List<T> results) {
        if (results.isEmpty()) {
            System.out.println("🔍 No " + label.toLowerCase() + " found.");
        } else {
            System.out.println("🔍 Found " + results.size() + " " + label.toLowerCase() + ":");
            results.forEach(r -> System.out.println("  " + r));
        }
    }
}
