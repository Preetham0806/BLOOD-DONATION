import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;

/**
 * Holds all records for the current server run in ArrayLists
 * (generic collections). There is NO database and NO file saving:
 * when the server stops, everything is gone. This is on purpose,
 * because the assignment only allows Core Java and fake sample data.
 */
public class DataManager {

    private final ArrayList<Donor> donors = new ArrayList<>();
    private final ArrayList<Donation> donations = new ArrayList<>();
    private final ArrayList<Camp> camps = new ArrayList<>();

    private int nextDonationId = 1;
    private int nextCampId = 1;

    /** Fake sample data so every page has something to show immediately. */
    public void loadSampleData() {
        donors.clear();
        donations.clear();
        camps.clear();
        nextDonationId = 1;
        nextCampId = 1;

        donors.add(new Donor("Aarav Sharma", "9000000001", BloodGroup.O_POSITIVE, AvailabilityStatus.AVAILABLE));
        donors.add(new Donor("Diya Menon", "9000000002", BloodGroup.A_POSITIVE, AvailabilityStatus.AVAILABLE));
        donors.add(new Donor("Rohan Gupta", "9000000003", BloodGroup.B_POSITIVE, AvailabilityStatus.UNAVAILABLE));
        donors.add(new Donor("Sara Khan", "9000000004", BloodGroup.AB_NEGATIVE, AvailabilityStatus.AVAILABLE));

        camps.add(addCampInternal("City Hospital Camp", "Main Hall, City Hospital", "2026-12-20"));
        camps.add(addCampInternal("School Annual Camp", "School Auditorium", "2026-12-25"));

        // One sample donation so the donation table is not empty.
        try {
            recordDonation("9000000001", 1);
        } catch (ValidationException e) {
            System.out.println("Could not create sample donation: " + e.getMessage());
        }
    }

    /* ---------------- Donor features ---------------- */

    /**
     * Feature 1: register a donor after validating every field.
     * Throws ValidationException with a helpful message for bad input.
     */
    public Donor registerDonor(String name, String phone, String bloodGroupText, String availabilityText)
            throws ValidationException {

        String cleanName = requireText(name, "Donor name");
        if (cleanName.length() < 2) {
            throw new ValidationException("Donor name must be at least 2 characters long.");
        }

        String cleanPhone = requireText(phone, "Phone number");
        if (!cleanPhone.matches("\\d{7,15}")) {
            throw new ValidationException("Phone number must contain 7 to 15 digits only.");
        }
        if (findDonorByPhone(cleanPhone) != null) {
            throw new ValidationException("A donor with phone " + cleanPhone + " is already registered.");
        }

        // fromCode() throws IllegalArgumentException for bad values; we convert
        // it into our friendly ValidationException.
        BloodGroup group;
        AvailabilityStatus availability;
        try {
            group = BloodGroup.fromCode(bloodGroupText);
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }
        try {
            availability = AvailabilityStatus.fromCode(availabilityText);
        } catch (IllegalArgumentException e) {
            throw new ValidationException(e.getMessage());
        }

        Donor donor = new Donor(cleanName, cleanPhone, group, availability);
        donors.add(donor);
        return donor;
    }

    /** Feature 2: all donors, for the donor list page. */
    public List<Donor> getAllDonors() {
        return donors;
    }

    /** Feature 3: search available donors by blood group using a loop. */
    public List<Donor> searchAvailableDonors(BloodGroup group) {
        ArrayList<Donor> result = new ArrayList<>();
        for (Donor donor : donors) {
            if (donor.getBloodGroup() == group && donor.getAvailability() == AvailabilityStatus.AVAILABLE) {
                result.add(donor);
            }
        }
        return result;
    }

    /** Finds a donor by phone using a loop, or returns null. */
    public Donor findDonorByPhone(String phone) {
        for (Donor donor : donors) {
            if (donor.getPhone().equals(phone)) {
                return donor;
            }
        }
        return null;
    }

    /** Extra feature: switch a donor between available and not available. */
    public void toggleAvailability(String phone) throws ValidationException {
        Donor donor = findDonorByPhone(requireText(phone, "Phone number"));
        if (donor == null) {
            throw new ValidationException("No donor found for phone " + phone + ".");
        }
        if (donor.getAvailability() == AvailabilityStatus.AVAILABLE) {
            donor.setAvailability(AvailabilityStatus.UNAVAILABLE);
        } else {
            donor.setAvailability(AvailabilityStatus.AVAILABLE);
        }
    }

    /* ---------------- Donation features ---------------- */

    /**
     * Feature 4: record a donation for a registered donor at a known camp.
     */
    public Donation recordDonation(String phone, int campId) throws ValidationException {
        Donor donor = findDonorByPhone(requireText(phone, "Donor"));
        if (donor == null) {
            throw new ValidationException("That donor is not registered. Please register first.");
        }
        Camp camp = findCampById(campId);
        if (camp == null) {
            throw new ValidationException("Please choose an existing camp for the donation.");
        }

        Donation donation = new Donation(
                nextDonationId++,
                donor.getName(),
                donor.getPhone(),
                donor.getBloodGroup().getCode(),
                camp.getName(),
                LocalDate.now());
        donations.add(donation);
        donor.increaseDonationCount();
        return donation;
    }

    /** All donation records, newest last. */
    public List<Donation> getAllDonations() {
        return donations;
    }

    /* ---------------- Camp features ---------------- */

    /** Feature 5: add a camp after validation. */
    public Camp addCamp(String name, String location, String date) throws ValidationException {
        String cleanName = requireText(name, "Camp name");
        String cleanLocation = requireText(location, "Camp location");
        String cleanDate = requireText(date, "Camp date");
        if (!cleanDate.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new ValidationException("Camp date must look like YYYY-MM-DD, for example 2026-12-25.");
        }
        return addCampInternal(cleanName, cleanLocation, cleanDate);
    }

    private Camp addCampInternal(String name, String location, String date) {
        Camp camp = new Camp(nextCampId++, name, location, date);
        camps.add(camp);
        return camp;
    }

    public List<Camp> getAllCamps() {
        return camps;
    }

    public Camp findCampById(int id) {
        for (Camp camp : camps) {
            if (camp.getId() == id) {
                return camp;
            }
        }
        return null;
    }

    /* ---------------- Shared helpers ---------------- */

    /** Trims text and throws a friendly error when it is empty. */
    private String requireText(String value, String fieldName) throws ValidationException {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " is required.");
        }
        return value.trim();
    }

    public int countAvailableDonors() {
        int count = 0;
        for (Donor donor : donors) {
            if (donor.getAvailability() == AvailabilityStatus.AVAILABLE) {
                count++;
            }
        }
        return count;
    }
}
