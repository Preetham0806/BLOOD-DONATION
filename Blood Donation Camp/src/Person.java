/**
 * Abstract parent class for any person in the system.
 * "Abstract" means we can never create a plain Person directly;
 * only subclasses such as Donor can be created.
 *
 * This class demonstrates ENCAPSULATION:
 * the fields are private and can only be reached through getters and setters.
 */
public abstract class Person {

    private String name;
    private String phone;

    protected Person(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    /** Every subclass says what kind of person it is. */
    public abstract String getRole();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    /**
     * Base version of the description.
 * Subclasses are expected to OVERRIDE this method
     * to add their own details (method overriding).
     */
    public String getSummary() {
        return getRole() + ": " + name + " (Phone: " + phone + ")";
    }
}
