/**
 * A blood donor. Extends Person (INHERITANCE) and OVERRIDES getRole()
 * and getSummary() so a Donor describes itself with donor-specific details.
 */
public class Donor extends Person {

    private BloodGroup bloodGroup;
    private AvailabilityStatus availability;
    private int donationCount;

    public Donor(String name, String phone, BloodGroup bloodGroup, AvailabilityStatus availability) {
        super(name, phone);
        this.bloodGroup = bloodGroup;
        this.availability = availability;
        this.donationCount = 0;
    }

    /** Method overriding: the Donor version of the parent method. */
    @Override
    public String getRole() {
        return "Donor";
    }

    /** Method overriding: adds blood group and availability to the base summary. */
    @Override
    public String getSummary() {
        return super.getSummary() + " [Blood group: " + bloodGroup.getCode()
                + ", " + availability.getLabel()
                + ", Donations: " + donationCount + "]";
    }

    public BloodGroup getBloodGroup() {
        return bloodGroup;
    }

    public void setBloodGroup(BloodGroup bloodGroup) {
        this.bloodGroup = bloodGroup;
    }

    public AvailabilityStatus getAvailability() {
        return availability;
    }

    public void setAvailability(AvailabilityStatus availability) {
        this.availability = availability;
    }

    public int getDonationCount() {
        return donationCount;
    }

    /** Called when a donation is recorded for this donor. */
    public void increaseDonationCount() {
        donationCount++;
    }
}
