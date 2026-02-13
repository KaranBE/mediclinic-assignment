package com.airtribe.meditrack.entity;

/**
 * Base class for all people in the system (Doctor, Patient).
 * Extends MedicalEntity. Demonstrates inheritance, encapsulation, constructor chaining.
 *
 * - Private fields with public getters/setters (encapsulation)
 * - Constructor chaining with this() and super()
 * - Variable scopes: static vs instance demonstrated
 */
public class Person extends MedicalEntity {

    // Private fields — encapsulation
    private String name;
    private int age;
    private String gender;
    private String phone;
    private String email;

    // Static variable — shared across all instances
    private static int personCount = 0;

    // Static block — track person creation
    static {
        System.out.println("[Person] Static block initialized. Person tracking enabled.");
    }

    // Default constructor
    public Person() {
        super();
        personCount++;
    }

    // Constructor with id — chains to super(id)
    public Person(String id) {
        super(id);
        personCount++;
    }

    // Full constructor — chains to this(id) for constructor chaining
    public Person(String id, String name, int age, String gender, String phone, String email) {
        this(id);
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.phone = phone;
        this.email = email;
    }

    // --- Demonstrate primitive types and casting ---
    /**
     * Get age as a different primitive type (demonstrates casting).
     * byte → short → int → long → float → double (widening)
     */
    public double getAgeAsDouble() {
        // Widening cast: int to double (implicit)
        return (double) this.age;
    }

    public byte getAgeAsByte() {
        // Narrowing cast: int to byte (explicit, may lose data)
        return (byte) this.age;
    }

    // --- Encapsulation: Getters and Setters ---
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public static int getPersonCount() {
        return personCount;
    }

    // --- MedicalEntity abstract method implementations ---
    @Override
    public String getEntityType() {
        return "Person";
    }

    @Override
    public String getSummary() {
        return name + " (Age: " + age + ", " + gender + ")";
    }

    @Override
    public String toString() {
        return getEntityType() + " [ID=" + getId() + ", Name=" + name +
               ", Age=" + age + ", Gender=" + gender +
               ", Phone=" + phone + ", Email=" + email + "]";
    }
}
