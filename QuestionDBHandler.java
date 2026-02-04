package FinalJavaQuizApp;
import java.sql.*;
import java.util.ArrayList;

/**
 * QuestionDBHandler handles retrieving quiz questions from database.
 */
/**
 * Handles database operations for quiz questions.
 * Retrieves questions based on difficulty level.
 */
public class QuestionDBHandler {

    private static final String URL = "jdbc:mysql://localhost:3306/competitiondb";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    /**
     * Retrieves 25 random questions from the database for a specific difficulty
     * level.
     *
     * @param level The difficulty level ("Beginner", "Intermediate", "Advanced").
     * @return An array of 25 Question objects.
     */
    public static Question[] getQuestionsByLevel(String level) {
        ArrayList<Question> list = new ArrayList<>();
        String sql = """
                    SELECT * FROM Questions
                    WHERE level = ?
                    ORDER BY RAND()
                    LIMIT 25
                """;

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, level);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                String[] options = {
                        rs.getString("option1"),
                        rs.getString("option2"),
                        rs.getString("option3"),
                        rs.getString("option4")
                };
                int correct = rs.getInt("correctOption");
                list.add(new Question(rs.getString("questionText"), options, correct));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list.toArray(new Question[0]);
    }
}