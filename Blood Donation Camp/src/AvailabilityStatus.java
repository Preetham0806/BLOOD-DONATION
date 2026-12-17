/**
 * Enum for whether a donor is currently available to donate.
 * Only these two values are allowed, so forms cannot send random text.
 */
public enum AvailabilityStatus {

    AVAILABLE("Available"),
    UNAVAILABLE("Not available");

    private final String label;

    AvailabilityStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /** Converts form text into an enum value, or throws for bad input. */
    public static AvailabilityStatus fromCode(String text) {
        if (text == null || text.trim().isEmpty()) {
            throw new IllegalArgumentException("Please choose an availability status.");
        }
        String cleaned = text.trim().toUpperCase(java.util.Locale.ROOT);
        try {
            return AvailabilityStatus.valueOf(cleaned.replace(' ', '_'));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("'" + text + "' is not a valid availability status.");
        }
    }
}
