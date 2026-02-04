package FinalJavaQuizApp;
import FinalJavaQuizApp.Name;

/**
 * Represents a competitor in the quiz.
 * Stores personal details, difficulty level, and scores.
 */
public class QuizCompetitor {

    private int competitorID;
    private Name name;
    private String level;
    private String country;
    private int[] scores;

    /**
     * Constructs a QuizCompetitor.
     *
     * @param competitorID Unique ID for the competitor.
     * @param name         Competitor's Name object.
     * @param level        Difficulty level (Beginner, Intermediate, Advanced).
     * @param country      Competitor's country.
     * @param scores       Array of scores achieved.
     */
    public QuizCompetitor(int competitorID, Name name, String level, String country, int[] scores) {
        this.competitorID = competitorID;
        this.name = name;
        this.level = level;
        this.country = country;
        this.scores = scores;
    }

    /**
     * Gets the competitor's ID.
     *
     * @return The competitor ID.
     */
    public int getCompetitorID() {
        return competitorID;
    }

    /**
     * Sets the competitor's ID.
     *
     * @param competitorID The new ID.
     */
    public void setCompetitorID(int competitorID) {
        this.competitorID = competitorID;
    }

    /**
     * Gets the competitor's name.
     *
     * @return The Name object.
     */
    public Name getName() {
        return name;
    }

    /**
     * Gets the difficulty level.
     *
     * @return The level string.
     */
    public String getLevel() {
        return level;
    }

    /**
     * Gets the competitor's country.
     *
     * @return The country name.
     */
    public String getCountry() {
        return country;
    }

    /**
     * Gets the array of scores.
     *
     * @return Int array of scores.
     */
    public int[] getScoreArray() {
        return scores;
    }

    /**
     * Calculates the overall score based on the average and a level-based
     * multiplier.
     * Beginner: 0.7, Intermediate: 0.8, Advanced: 0.9.
     *
     * @return The weighted overall score.
     */
    public double getOverallScore() {
        int total = 0;
        for (int s : scores) {
            total += s;
        }

        double average = total / 5.0;

        if (level.equalsIgnoreCase("Beginner"))
            return average * 0.7;
        if (level.equalsIgnoreCase("Intermediate"))
            return average * 0.8;
        if (level.equalsIgnoreCase("Advanced"))
            return average * 0.9;

        return average;
    }

    /**
     * Returns full details of the competitor.
     *
     * @return A formatted string with ID, name, country, level, and score.
     */
    public String getFullDetails() {
        return "Competitor number " + competitorID +
                ", name " + name.getFullName() +
                ", country " + country + ".\n" +
                name.getFirstName() + " is a " + level +
                " and has an overall score of " + getOverallScore() + ".";
    }

    /**
     * Returns short details of the competitor.
     *
     * @return A concise string with ID, initials, and score.
     */
    public String getShortDetails() {
        return "CN " + competitorID +
                " (" + name.getInitials() + ") has overall score " +
                getOverallScore() + ".";
    }
}
