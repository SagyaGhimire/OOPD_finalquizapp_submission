package FinalJavaQuizApp;
/**
 * Represents a person's name with first and last name components.
 * Provides utilities for full name and initials.
 */
public class Name {

    private String firstName;
    private String lastName;

    /**
     * Constructs a Name object.
     * null inputs are converted to empty strings.
     *
     * @param firstName The first name.
     * @param lastName  The last name.
     */
    public Name(String firstName, String lastName) {
        this.firstName = firstName == null ? "" : firstName;
        this.lastName = lastName == null ? "" : lastName;
    }

    /**
     * Gets the first name.
     *
     * @return The first name.
     */
    public String getFirstName() {
        return firstName;
    }

    /**
     * Gets the last name.
     *
     * @return The last name.
     */
    public String getLastName() {
        return lastName;
    }

    /**
     * Generates initials from the first characters of the first and last names.
     * Returns '?' if a name part is empty.
     *
     * @return A string containing the initials.
     */
    // ✅ SAFETY FIX ONLY
    public String getInitials() {
        char f = firstName.isEmpty() ? '?' : firstName.charAt(0);
        char l = lastName.isEmpty() ? '?' : lastName.charAt(0);
        return "" + f + l;
    }

    /**
     * Returns the full name.
     *
     * @return The first and last name separated by a space, trimmed.
     */
    public String getFullName() {
        return (firstName + " " + lastName).trim();
    }
}