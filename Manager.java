package FinalJavaQuizApp;
import FinalJavaQuizApp.CompetitorList;
import FinalJavaQuizApp.Manager;
import FinalJavaQuizApp.QuizCompetitor;

/**
 * Manager class manages quiz competition reports.
 * Can show leaderboard, top performer, and competitor details.
 *
 * @author Sagya
 * @version 1.0
 */
public class Manager {

    private CompetitorList competitorList;

    /**
     * Constructs a Manager object.
     * Retrieves all competitors from the database to initialize the list.
     */
    public Manager() {

        QuizCompetitor[] all = DatabaseHandler.getAllCompetitors();
        competitorList = new CompetitorList(all);
    }

    /**
     * Displays the full leaderboard of all competitors.
     * Shows detailed scores and statistics.
     */
    public void showLeaderboard() {
        System.out.println("\n===== LEADERBOARD =====");
        competitorList.displayLeaderboard();
        competitorList.displayScoreFrequencies();
    }

    /**
     * Displays the details of the top performing competitor.
     */
    public void showTopPerformer() {
        QuizCompetitor top = competitorList.getTopPerformer();
        if (top != null) {
            System.out.println("\n===== TOP PERFORMER =====");
            System.out.println(top.getFullDetails());
        } else {
            System.out.println("No competitors found.");
        }
    }

    /**
     * Displays short details for a specific competitor by ID.
     *
     * @param id The competitor ID to search for.
     */
    public void showCompetitorByID(int id) {
        for (QuizCompetitor c : competitorList.getCompetitors()) {
            if (c.getCompetitorID() == id) {
                System.out.println(c.getShortDetails());
                return;
            }
        }
        System.out.println("Competitor ID " + id + " not found.");
    }

    /**
     * Gets the CompetitorList object.
     *
     * @return The CompetitorList instance.
     */
    public CompetitorList getCompetitorList() {
        return competitorList;
    }

    /**
     * Main method for testing the Manager class functionality.
     *
     * @param args Command line arguments (not used).
     */
    public static void main(String[] args) {
        Manager m = new Manager();
        m.showLeaderboard();
        m.showTopPerformer();
        m.showCompetitorByID(101);
    }
}