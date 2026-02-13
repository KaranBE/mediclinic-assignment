package com.airtribe.meditrack.test;

import com.airtribe.meditrack.constants.Constants;
import com.airtribe.meditrack.entity.*;
import com.airtribe.meditrack.exception.AppointmentNotFoundException;
import com.airtribe.meditrack.exception.InvalidDataException;
import com.airtribe.meditrack.interfaces.Payable;
import com.airtribe.meditrack.service.*;
import com.airtribe.meditrack.util.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * Manual test runner to verify all components.
 * Run with: mvn exec:java
 * -Dexec.mainClass="com.airtribe.meditrack.test.TestRunner"
 */
public class TestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        System.out.println("\n🧪 ═══════════════════════════════════════");
        System.out.println("   MEDITRACK — TEST RUNNER");
        System.out.println("🧪 ═══════════════════════════════════════\n");

        // Trigger Constants static block
        String name = Constants.APP_NAME;

        testEntityCreation();
        testInheritanceAndPolymorphism();
        testEncapsulationAndValidation();
        testDeepVsShallowCopy();
        testImmutableBillSummary();
        testEnums();
        testSingleton();
        testGenericDataStore();
        testServiceCRUD();
        testObserverPattern();
        testFactoryPattern();
        testDynamicDispatch();
        testStreamsAndLambdas();
        testAIHelper();
        testStaticBlocksAndVariables();

        System.out.println("\n🧪 ═══════════════════════════════════════");
        System.out.println("   RESULTS: " + passed + " PASSED, " + failed + " FAILED");
        System.out.println("🧪 ═══════════════════════════════════════\n");
    }

    // ====== HELPER ======
    private static void assertTest(String testName, boolean condition) {
        if (condition) {
            System.out.println("  ✅ PASS: " + testName);
            passed++;
        } else {
            System.out.println("  ❌ FAIL: " + testName);
            failed++;
        }
    }

    // ====== TESTS ======

    private static void testEntityCreation() {
        System.out.println("\n--- Test: Entity Creation ---");
        Doctor doctor = new Doctor("DOC-T01", "Arun", 45, "Male", "9876543210",
                "arun@test.com", Specialization.CARDIOLOGY, 500.0);
        assertTest("Doctor created with ID", doctor.getId().equals("DOC-T01"));
        assertTest("Doctor name is correct", doctor.getName().equals("Arun"));
        assertTest("Doctor specialization", doctor.getSpecialization() == Specialization.CARDIOLOGY);

        Patient patient = new Patient("PAT-T01", "Ravi", 30, "Male", "9123456789", "ravi@test.com");
        assertTest("Patient created with ID", patient.getId().equals("PAT-T01"));
        assertTest("Patient entity type", patient.getEntityType().equals("Patient"));
    }

    private static void testInheritanceAndPolymorphism() {
        System.out.println("\n--- Test: Inheritance & Polymorphism ---");
        Doctor doctor = new Doctor("DOC-T02", "Priya", 38, "Female", "9876543211",
                "priya@test.com", Specialization.DERMATOLOGY, 400.0);

        // Inheritance: Doctor is a Person
        assertTest("Doctor is instance of Person", doctor instanceof Person);
        assertTest("Doctor is instance of MedicalEntity", doctor instanceof MedicalEntity);

        // Polymorphism: overloaded search
        assertTest("Search by keyword", doctor.search("Priya"));
        assertTest("Search by specialization", doctor.search(Specialization.DERMATOLOGY));
        assertTest("Search by fee range", doctor.search(300, 500));
        assertTest("Search not matching wrong spec", !doctor.search(Specialization.CARDIOLOGY));

        // Overridden getEntityType
        Person personRef = doctor; // upcasting
        assertTest("Dynamic dispatch: getEntityType()", personRef.getEntityType().equals("Doctor"));
    }

    private static void testEncapsulationAndValidation() {
        System.out.println("\n--- Test: Encapsulation & Validation ---");
        // Valid data
        try {
            Validator.validateName("John Doe");
            Validator.validateAge(25);
            Validator.validatePhone("1234567890");
            Validator.validateEmail("john@example.com");
            assertTest("Valid data passes validation", true);
        } catch (InvalidDataException e) {
            assertTest("Valid data passes validation", false);
        }

        // Invalid name
        try {
            Validator.validateName("");
            assertTest("Empty name throws exception", false);
        } catch (InvalidDataException e) {
            assertTest("Empty name throws exception", true);
        }

        // Invalid age
        try {
            Validator.validateAge(-5);
            assertTest("Negative age throws exception", false);
        } catch (InvalidDataException e) {
            assertTest("Negative age throws exception", true);
        }

        // Invalid phone
        try {
            Validator.validatePhone("123");
            assertTest("Short phone throws exception", false);
        } catch (InvalidDataException e) {
            assertTest("Short phone throws exception", true);
        }
    }

    private static void testDeepVsShallowCopy() {
        System.out.println("\n--- Test: Deep vs Shallow Copy ---");
        Patient original = new Patient("PAT-T02", "Meena", 25, "Female", "9876543212", "meena@test.com");
        original.addSymptom("headache");
        original.addSymptom("fever");

        // Clone
        Patient cloned = original.clone();

        assertTest("Clone has same name", cloned.getName().equals(original.getName()));
        assertTest("Clone has same symptoms count", cloned.getSymptoms().size() == original.getSymptoms().size());

        // Modify clone's symptoms — should NOT affect original (deep copy)
        cloned.addSymptom("cough");
        assertTest("Deep copy: modifying clone does not affect original symptoms",
                original.getSymptoms().size() == 2 && cloned.getSymptoms().size() == 3);

        // Modify clone's name
        cloned.setName("Meena Clone");
        assertTest("Deep copy: clone name change independent", !original.getName().equals(cloned.getName()));
    }

    private static void testImmutableBillSummary() {
        System.out.println("\n--- Test: Immutable BillSummary ---");
        BillSummary summary = new BillSummary("BIL-T01", "Ravi", "Dr. Arun",
                590.0, LocalDateTime.now());

        assertTest("BillSummary has correct billId", summary.getBillId().equals("BIL-T01"));
        assertTest("BillSummary has correct patient name", summary.getPatientName().equals("Ravi"));
        assertTest("BillSummary has correct total", summary.getTotalAmount() == 590.0);

        // Verify no setters exist — this is compile-time guarantee
        // At runtime we verify the class is final
        assertTest("BillSummary class is final",
                java.lang.reflect.Modifier.isFinal(BillSummary.class.getModifiers()));
    }

    private static void testEnums() {
        System.out.println("\n--- Test: Enums ---");
        assertTest("Specialization.CARDIOLOGY display",
                Specialization.CARDIOLOGY.getDisplayName().equals("Cardiology"));
        assertTest("AppointmentStatus.CONFIRMED display",
                AppointmentStatus.CONFIRMED.getDisplayName().equals("Confirmed"));
        assertTest("Enum valueOf works", Specialization.valueOf("ENT") == Specialization.ENT);
        assertTest("Enum values count", Specialization.values().length == 8);
    }

    private static void testSingleton() {
        System.out.println("\n--- Test: Singleton (IdGenerator) ---");
        IdGenerator instance1 = IdGenerator.getInstance();
        IdGenerator instance2 = IdGenerator.getInstance();
        assertTest("Singleton: same instance (eager)", instance1 == instance2);

        IdGenerator lazy1 = IdGenerator.getLazyInstance();
        IdGenerator lazy2 = IdGenerator.getLazyInstance();
        assertTest("Singleton: same instance (lazy)", lazy1 == lazy2);

        // Generate IDs
        String docId = instance1.generateDoctorId();
        assertTest("Generated doctor ID starts with DOC-", docId.startsWith("DOC-"));
    }

    private static void testGenericDataStore() {
        System.out.println("\n--- Test: Generic DataStore<T> ---");
        DataStore<String> store = new DataStore<>();
        store.add("key1", "value1");
        store.add("key2", "value2");

        assertTest("DataStore size", store.size() == 2);
        assertTest("DataStore getById", store.getById("key1").equals("value1"));
        assertTest("DataStore contains", store.contains("key2"));

        store.remove("key1");
        assertTest("DataStore remove", store.size() == 1 && !store.contains("key1"));

        // Filter with lambda
        store.add("key3", "another");
        List<String> filtered = store.filter(s -> s.startsWith("v"));
        assertTest("DataStore filter with lambda", filtered.size() == 1);
    }

    private static void testServiceCRUD() {
        System.out.println("\n--- Test: Service CRUD ---");
        DataStore<Doctor> docStore = new DataStore<>();
        DoctorService docService = new DoctorService(docStore);

        Doctor d = docService.addDoctor("Test Doctor", 40, "Male", "9876543213",
                "test@doc.com", Specialization.GENERAL, 300.0);
        assertTest("DoctorService: add doctor", d != null && docStore.size() == 1);

        DataStore<Patient> patStore = new DataStore<>();
        PatientService patService = new PatientService(patStore);

        Patient p = patService.addPatient("Test Patient", 28, "Female", "9876543214", "test@pat.com");
        assertTest("PatientService: add patient", p != null && patStore.size() == 1);

        boolean deleted = docService.deleteDoctor(d.getId());
        assertTest("DoctorService: delete doctor", deleted && docStore.size() == 0);
    }

    private static void testObserverPattern() {
        System.out.println("\n--- Test: Observer Pattern ---");
        DataStore<Appointment> aptStore = new DataStore<>();
        AppointmentService aptService = new AppointmentService(aptStore);

        // Track notification
        final boolean[] notified = { false };
        aptService.addObserver((appointment, message) -> {
            notified[0] = true;
        });

        Doctor doctor = new Doctor("DOC-OBS", "Observer Doc", 35, "Male", "9876543215",
                "obs@doc.com", Specialization.GENERAL, 200.0);
        Patient patient = new Patient("PAT-OBS", "Observer Pat", 22, "Female", "9876543216", "obs@pat.com");

        aptService.createAppointment(doctor, patient, LocalDateTime.now().plusDays(1), "09:00");
        assertTest("Observer notified on new appointment", notified[0]);
    }

    private static void testFactoryPattern() {
        System.out.println("\n--- Test: Factory Pattern (BillFactory) ---");
        Doctor doctor = new Doctor("DOC-FAC", "Factory Doc", 50, "Male", "9876543217",
                "fac@doc.com", Specialization.ORTHOPEDICS, 1000.0);
        Patient patient = new Patient("PAT-FAC", "Factory Pat", 35, "Male", "9876543218", "fac@pat.com");
        Appointment apt = new Appointment("APT-FAC", doctor, patient, LocalDateTime.now(), "10:00");

        Bill consultBill = BillFactory.createConsultationBill(apt);
        Bill procedureBill = BillFactory.createProcedureBill(apt);
        Bill followBill = BillFactory.createFollowUpBill(apt);

        assertTest("Factory: consultation bill type", consultBill.getBillType().equals("CONSULTATION"));
        assertTest("Factory: procedure bill amount > consultation",
                procedureBill.getAmount() > consultBill.getAmount());
        assertTest("Factory: followup bill amount < consultation",
                followBill.getAmount() < consultBill.getAmount());
    }

    private static void testDynamicDispatch() {
        System.out.println("\n--- Test: Dynamic Dispatch (Payable) ---");
        Doctor doctor = new Doctor("DOC-DD", "Dispatch Doc", 42, "Female", "9876543219",
                "dd@doc.com", Specialization.NEUROLOGY, 800.0);
        Patient patient = new Patient("PAT-DD", "Dispatch Pat", 55, "Male", "9876543220", "dd@pat.com");
        Appointment apt = new Appointment("APT-DD", doctor, patient, LocalDateTime.now(), "14:00");

        Bill bill = new Bill("BIL-DD", apt, "CONSULTATION");

        // Call via Payable reference — dynamic dispatch to Bill.generateBill()
        Payable payable = bill;
        String billOutput = payable.generateBill();
        assertTest("Dynamic dispatch: generateBill via Payable reference", billOutput.contains("MEDITRACK BILL"));
        assertTest("Dynamic dispatch: calculateTotal", payable.calculateTotal() > 0);
    }

    private static void testStreamsAndLambdas() {
        System.out.println("\n--- Test: Streams & Lambdas ---");
        DataStore<Doctor> docStore = new DataStore<>();
        DoctorService docService = new DoctorService(docStore);

        docService.addDoctor("Stream Doc One", 45, "Male", "9876501001",
                "s1@doc.com", Specialization.CARDIOLOGY, 500.0);
        docService.addDoctor("Stream Doc Two", 50, "Female", "9876501002",
                "s2@doc.com", Specialization.CARDIOLOGY, 700.0);
        docService.addDoctor("Stream Doc Three", 38, "Male", "9876501003",
                "s3@doc.com", Specialization.DERMATOLOGY, 400.0);

        // Filter by specialization
        List<Doctor> cardio = docService.filterBySpecialization(Specialization.CARDIOLOGY);
        assertTest("Streams: filter by specialization", cardio.size() == 2);

        // Average fee
        double avgFee = docService.getAverageConsultationFee();
        assertTest("Streams: average fee calculation", Math.abs(avgFee - 533.33) < 1.0);

        // Group by specialization
        Map<Specialization, List<Doctor>> grouped = docService.groupBySpecialization();
        assertTest("Streams: group by specialization", grouped.size() == 2);

        // Fee stats
        Map<String, Double> stats = docService.getFeeStatistics();
        assertTest("Streams: min fee", stats.get("min") == 400.0);
        assertTest("Streams: max fee", stats.get("max") == 700.0);
    }

    private static void testAIHelper() {
        System.out.println("\n--- Test: AI Helper ---");
        List<String> symptoms = List.of("headache", "migraine");
        Specialization recommended = AIHelper.recommendSpecialization(symptoms);
        assertTest("AI: headache+migraine → NEUROLOGY", recommended == Specialization.NEUROLOGY);

        List<String> heartSymptoms = List.of("chest pain", "shortness of breath");
        Specialization heartRec = AIHelper.recommendSpecialization(heartSymptoms);
        assertTest("AI: chest pain → CARDIOLOGY", heartRec == Specialization.CARDIOLOGY);

        List<String> unknownSymptoms = List.of("unknown symptom xyz");
        Specialization unknownRec = AIHelper.recommendSpecialization(unknownSymptoms);
        assertTest("AI: unknown symptoms → GENERAL", unknownRec == Specialization.GENERAL);
    }

    private static void testStaticBlocksAndVariables() {
        System.out.println("\n--- Test: Static Blocks & Variables ---");
        // Static blocks already ran during class loading — verify side effects
        assertTest("Constants.TAX_RATE is 0.18", Constants.TAX_RATE == 0.18);
        assertTest("Constants.APP_NAME is MediTrack", Constants.APP_NAME.equals("MediTrack"));

        int count = Person.getPersonCount();
        assertTest("Person static counter > 0 (persons created in tests)", count > 0);

        int totalEntities = MedicalEntity.getTotalEntitiesCreated();
        assertTest("MedicalEntity total > 0", totalEntities > 0);
    }
}
