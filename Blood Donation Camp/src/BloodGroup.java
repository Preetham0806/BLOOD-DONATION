import java.util.Locale;

/**
 * Enum for the blood groups we accept.
 * Using an enum (instead of free text) means an invalid blood group
 * can never be stored in the system.
 */
public enum BloodGroup {

    A_POSITIVE("A+"),
    A_NEGATIVE("A-"),
    B_POSITIVE("B+"),
    B_NEGATIVE("B-"),
    AB_POSITIVE("AB+"),
    AB_NEGATIVE("AB-"),
    O_POSITIVE("O+"),
    O_NEGATIVE("O-");

    private final String code;

    BloodGroup(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    /**
     * Converts text coming from an HTML form into a BloodGroup.
     * Throws IllegalArgumentException for any value we do not support,
     * so bad input is caught by exception handling instead of being stored.
     */
    public static BloodGroup fromCode(String text) {
        if (text == null) {
            throw new IllegalArgumentException("Please choose a blood group.");
        }
        String cleaned = text.trim().toUpperCase(Locale.ROOT);
        for (BloodGroup group : values()) {
            if (group.getCode().toUpperCase(Locale.ROOT).equals(cleaned)) {
                return group;
            }
        }
        throw new IllegalArgumentException("'" + text + "' is not a valid blood group.");
    }
}
