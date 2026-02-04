package FinalJavaQuizApp;
import java.util.*;

/**
 * Manages a list of QuizCompetitor objects.
 * Provides methods to add competitors, calculate statistics, and display
 * reports.
 */
public class CompetitorList {

    private List<QuizCompetitor> competitors;

    /**
     * Constructs an empty CompetitorList.
     */
    public CompetitorList() {
        competitors = new ArrayList<>();
    }

    /**
     * Constructs a CompetitorList initialized with an array of competitors.
     *
     * @param array Array of initial QuizCompetitor objects.
     */
    public CompetitorList(QuizCompetitor[] array) {
        competitors = new ArrayList<>();
        for (QuizCompetitor c : array) {
            competitors.add(c);
        }
    }

    /**
     * Adds a new competitor to the list.
     *
     * @param c The QuizCompetitor to add.
     */
    public void addCompetitor(QuizCompetitor c) {
        competitors.add(c);
    }

    /**
     * Gets the list of all competitors.
     *
     * @return List of QuizCompetitor objects.
     */
    public List<QuizCompetitor> getCompetitors() {
        return competitors;
    }

    /**
     * Finds the competitor with the highest overall score.
     *
     * @return The top-performing QuizCompetitor, or null if the list is empty.
     */
    public QuizCompetitor getTopPerformer() {
        if (competitors.isEmpty())
            return null;

        QuizCompetitor top = competitors.get(0);
        for (QuizCompetitor c : competitors) {
            if (c.getOverallScore() > top.getOverallScore()) {
                top = c;
            }
        }
        return top;
    }

    /**
     * Calculates the frequency of each score (0-5) across all competitors.
     *
     * @return An integer array where index corresponds to the score (0-5) and value
     *         is the count.
     */
    public int[] getScoreFrequencies() {
        int[] freq = new int[6]; // index 0–5

        for (QuizCompetitor c : competitors) {
            int[] scores = c.getScoreArray();
            for (int s : scores) {
                if (s >= 0 && s <= 5) {
                    freq[s]++;
                }
            }
        }

        return freq;
    }

    /**
     * Displays a formatted leaderboard to the console.
     * Shows details like ID, name, level, country, scores, and overall score.
     */
    public void displayLeaderboard() {
        System.out.println("ID | Name | Level | Country | Score1 | Score2 | Score3 | Score4 | Score5 | OverallScore");
        System.out.println("-------------------------------------------------------------------------------");

        for (QuizCompetitor c : competitors) {
            int[] s = c.getScoreArray();
            System.out.printf("%d | %s | %s | %s | %d | %d | %d | %d | %d | %.2f\n",
                    c.getCompetitorID(),
                    c.getName().getFullName(),
                    c.getLevel(),
                    c.getCountry(),
                    s[0], s[1], s[2], s[3], s[4],
                    c.getOverallScore());
        }
    }

    /**
     * Displays the frequency of scores (0-5) to the console.
     */
    public void displayScoreFrequencies() {
        int[] freq = getScoreFrequencies();
        System.out.println("\nScore Frequencies:");
        System.out.println("Score: 0 1 2 3 4 5");
        System.out.print("Count: ");
        for (int i = 0; i <= 5; i++) {
            System.out.print(freq[i] + " ");
        }
        System.out.println();
    }
}