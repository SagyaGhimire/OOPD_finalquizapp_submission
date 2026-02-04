package FinalJavaQuizApp;

/**
 * Question represents a single quiz question.
 * Stores question text, 4 options, and index of correct option (0-3).
 */
public class Question {

    private String questionText;
    private String[] options; // 4 options
    private int correctOption; // 0–3

    /**
     * Constructs a new Question.
     *
     * @param questionText  The text of the question.
     * @param options       Array of 4 possible answers.
     * @param correctOption Index of the correct answer (0-3).
     */
    public Question(String questionText, String[] options, int correctOption) {
        this.questionText = questionText;
        this.options = options;
        this.correctOption = correctOption;
    }

    /**
     * Gets the question text.
     *
     * @return The question text.
     */
    public String getQuestionText() {
        return questionText;
    }

    /**
     * Gets the possible answer options.
     *
     * @return Array of options.
     */
    public String[] getOptions() {
        return options;
    }

    /**
     * Gets the index of the correct option.
     *
     * @return Index (0-3) of the correct answer.
     */
    public int getCorrectOption() {
        return correctOption;
    }
}