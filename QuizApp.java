package FinalJavaQuizApp;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.Collections;

/**
 * QuizApp is the main GUI application for the Java Quiz.
 * It handles the login, main menu, quiz interface, and leaderboard display.
 */
public class QuizApp {

    private JFrame frame;
    private QuizCompetitor currentUser;
    private Question[] questions;
    private int[] answers;
    private int currentQuestion = 0;

    private final Color PRIMARY_COLOR = new Color(93, 64, 55); 
    private final Color ACCENT_COLOR = new Color(141, 110, 99); 
    private final Color BG_COLOR = new Color(239, 235, 233); 
    private final Color TEXT_COLOR = new Color(62, 39, 35); 
    private final Color CARD_BG = new Color(255, 252, 248); 

    private final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 32);
    private final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private final Font NORMAL_FONT = new Font("Segoe UI", Font.PLAIN, 18);

    // --- CUSTOM COMPONENTS ---

    /**
     * Custom styled button with hover effects and rounded corners.
     */
    class StyledButton extends JButton {
        /**
         * Constructs a styled button.
         * 
         * @param text Button text.
         */
        public StyledButton(String text) {
            super(text);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 20, 10, 20));
            setBackground(ACCENT_COLOR); // ✅ FIX: Set default color so it's visible without hover

            addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    setBackground(ACCENT_COLOR.darker());
                    repaint();
                }

                public void mouseExited(java.awt.event.MouseEvent evt) {
                    setBackground(ACCENT_COLOR);
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg = getBackground(); // Now effectively guaranteed to be non-null/visible
            g2.setColor(bg);
            g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 10, 10)); // Softer rounded corners

            super.paintComponent(g);
            g2.dispose();
        }

        @Override
        protected void paintBorder(Graphics g) {
            // No border
        }
    }

    /**
     * Custom panel with a shadow effect and rounded corners.
     */
    class CardPanel extends JPanel {
        public CardPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2.setColor(new Color(62, 39, 35, 20)); // Subtle Warm Shadow
            g2.fillRoundRect(5, 5, getWidth() - 5, getHeight() - 5, 20, 20);

            g2.setColor(CARD_BG);
            g2.fillRoundRect(0, 0, getWidth() - 5, getHeight() - 5, 20, 20);

            g2.dispose();
            super.paintComponent(g); // Draw children
        }
    }

    /**
     * Initializes the Quiz Application and sets the LookAndFeel.
     */
    public QuizApp() {
        // Set System Look and Feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        showLoginWindow();
    }

    /**
     * Helper to ensure a single JFrame instance is reused.
     * Starts a new frame if null, otherwise clears content and resets title.
     * 
     * @param title Title of the window.
     */
    // ✅ HELPER: Ensure one frame instance is used throughout
    private void ensureFrame(String title) {
        if (frame == null) {
            frame = new JFrame(title);
            frame.setSize(800, 600);
            frame.setMinimumSize(new Dimension(600, 500));
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        } else {
            frame.setTitle(title);
            frame.getContentPane().removeAll(); // Prepare for new content
           
            // Reset WindowListeners to avoid stacking them
            for (java.awt.event.WindowListener wl : frame.getWindowListeners()) {
                frame.removeWindowListener(wl);
            }
            // Reset default close operation to EXIT implied for menus unless overridden
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            if (!frame.isVisible())
                frame.setVisible(true);
        }
        // IMPORTANT: Do NOT call setSize or pack here if frame exists,
        // to preserve user's window state (maximized/resized).
    }

    // --- 1. LOGIN WINDOW (Responsive GridBagLayout) ---
    /**
     * Displays the login window where users enter their details.
     */
    private void showLoginWindow() {
        ensureFrame("Java Quiz - Login");

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(BG_COLOR);

        CardPanel card = new CardPanel();
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel title = new JLabel("Java Quiz Login", SwingConstants.CENTER);
        title.setFont(TITLE_FONT);
        title.setForeground(PRIMARY_COLOR);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        card.add(title, gbc);

        // Inputs
        JTextField nameField = new JTextField(15);
        JTextField countryField = new JTextField(15);
        JComboBox<String> levelBox = new JComboBox<>(new String[] { "Beginner", "Intermediate", "Advanced" });

        styleInput(nameField);
        styleInput(countryField);
        levelBox.setFont(NORMAL_FONT);
        levelBox.setBackground(Color.WHITE);

        addFormRow(card, "Full Name:", nameField, 1);
        addFormRow(card, "Country:", countryField, 2);
        addFormRow(card, "Select Level:", levelBox, 3);

        // Login Button
        JButton loginBtn = new StyledButton("Start Quiz");
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.fill = GridBagConstraints.NONE; // Don't stretch button
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 10, 10, 10);
        card.add(loginBtn, gbc);

        mainPanel.add(card); // Add card to main panel (centers automatically via GridBag)

        frame.add(mainPanel);
        frame.revalidate();
        frame.repaint();

        loginBtn.addActionListener(e -> {
            String fullName = nameField.getText().trim();
            String country = countryField.getText().trim();
            String level = (String) levelBox.getSelectedItem();

            if (fullName.isEmpty() || country.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please fill in all fields.", "Missing Info",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Create User
            String[] parts = fullName.split(" ");
            String first = parts[0];
            String last = parts.length > 1 ? fullName.substring(first.length() + 1) : ""; // handle multi-word last
                                                                                          // names roughly

            Name name = new Name(first, last);
            int[] scores = new int[5]; // Init empty scores
            currentUser = new QuizCompetitor(0, name, level, country, scores);

            try {
                loadQuestionsFromDB(level);
                // frame.dispose(); // NO!
                showMainMenu();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, "Could not load questions: " + ex.getMessage());
            }
        });
    }

    /**
     * Helper to add a labelled input row to the login form.
     */
    private void addFormRow(JPanel panel, String labelText, JComponent field, int row) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.anchor = GridBagConstraints.WEST;

        JLabel label = new JLabel(labelText);
        label.setFont(NORMAL_FONT);
        label.setForeground(TEXT_COLOR);

        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        panel.add(field, gbc);
    }

    // --- 2. MAIN MENU ---
    /**
     * Displays the main menu with options to start quiz, view leaderboard, details,
     * or quit.
     */
    private void showMainMenu() {
        ensureFrame("Java Quiz Main Menu");

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(BG_COLOR);

        CardPanel card = new CardPanel();
        card.setLayout(new GridLayout(5, 1, 15, 15)); // Vertical stack
        card.setBorder(new EmptyBorder(30, 50, 30, 50));

        JLabel welcome = new JLabel("Welcome, " + currentUser.getName().getFirstName(), SwingConstants.CENTER);
        welcome.setFont(TITLE_FONT);
        welcome.setForeground(PRIMARY_COLOR);

        StyledButton startBtn = new StyledButton("Start New Quiz");
        StyledButton leaderboardBtn = new StyledButton("Display Leaderboard");
        StyledButton detailsBtn = new StyledButton("Show Details");
        StyledButton quitBtn = new StyledButton("Exit Application");

        // Color variations for buttons
        quitBtn.setBackground(new Color(169, 50, 38)); // Burnt Red/Sienna for quit

        card.add(welcome);
        card.add(startBtn);
        card.add(leaderboardBtn);
        card.add(detailsBtn);
        card.add(quitBtn);

        mainPanel.add(card);
        frame.add(mainPanel);
        frame.revalidate();
        frame.repaint();

        startBtn.addActionListener(e -> {
            currentQuestion = 0;
            answers = new int[questions.length];
            // frame.dispose(); // NO!
            showQuizWindow();
        });

        leaderboardBtn.addActionListener(e -> showLeaderboardWindow());
        detailsBtn.addActionListener(e -> showDetailsDialog());
        quitBtn.addActionListener(e -> System.exit(0));
    }

    /**
     * Displays the quiz window with questions and options.
     */
    private void showQuizWindow() {
        ensureFrame("Java Basic Quiz");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // Prevent accidental closing
        
        // Add Close Confirmation
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int option = JOptionPane.showConfirmDialog(
                    frame,
                    "Are you sure you want to quit the quiz? Your progress will be lost.",
                    "Confirm Exit",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
                );
                
                if (option == JOptionPane.YES_OPTION) {
                    // Decide if you want to exit app or go to menu. 
                    // Usually Close button implies closing the app or window.
                    // Since it's the main frame, closing the app is standard behavior.
                    System.exit(0);
                }
            }
        });

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(BG_COLOR);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        // Top Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(BG_COLOR);
        JLabel progress = new JLabel("Loading...");
        progress.setFont(HEADER_FONT);
        progress.setForeground(PRIMARY_COLOR);
        topBar.add(progress, BorderLayout.WEST);
        mainPanel.add(topBar, BorderLayout.NORTH);

        // Content Area (Card)
        CardPanel qCard = new CardPanel();
        qCard.setLayout(new BorderLayout(20, 20));
        qCard.setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel qText = new JLabel();
        qText.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        qText.setForeground(TEXT_COLOR);
        qCard.add(qText, BorderLayout.NORTH);

        JPanel optionsPanel = new JPanel(new GridLayout(4, 1, 10, 10));
        optionsPanel.setOpaque(false);

        ButtonGroup group = new ButtonGroup();
        JRadioButton[] optionButtons = new JRadioButton[4];

        for (int i = 0; i < 4; i++) {
            optionButtons[i] = new JRadioButton();
            optionButtons[i].setOpaque(false);
            optionButtons[i].setFont(NORMAL_FONT);
            optionButtons[i].setForeground(TEXT_COLOR);
            group.add(optionButtons[i]);
            optionsPanel.add(optionButtons[i]);
        }
        qCard.add(optionsPanel, BorderLayout.CENTER);

        // Center the card
        JPanel cardWrapper = new JPanel(new GridBagLayout());
        cardWrapper.setBackground(BG_COLOR);
        cardWrapper.add(qCard);

        mainPanel.add(cardWrapper, BorderLayout.CENTER);

        // Bottom Bar
        // Change from FlowLayout to BorderLayout to accommodate Back and Next buttons
        JPanel bottomBar = new JPanel(new BorderLayout()); 
        bottomBar.setBackground(BG_COLOR);
        bottomBar.setBorder(new EmptyBorder(10, 0, 0, 0)); // Add spacing

        JButton backBtn = new StyledButton("Back"); // New Back Button
        JButton nextBtn = new StyledButton("Next Question");
        
        bottomBar.add(backBtn, BorderLayout.WEST);
        bottomBar.add(nextBtn, BorderLayout.EAST);
        
        mainPanel.add(bottomBar, BorderLayout.SOUTH);

        frame.add(mainPanel);
        frame.revalidate();
        frame.repaint();
        frame.setVisible(true); // Ensure visible

        // Function to update UI for current question
        Runnable updateUI = () -> {
            Question q = questions[currentQuestion];
            progress.setText("Question " + (currentQuestion + 1) + " of " + questions.length);
            qText.setText("<html><p style='width: 400px'>" + q.getQuestionText() + "</p></html>");

            group.clearSelection();
            for (int i = 0; i < 4; i++) {
                optionButtons[i].setText(q.getOptions()[i]);
            }

            nextBtn.setText(currentQuestion == questions.length - 1 ? "Submit Quiz" : "Next Question");
        };

        // Initial update
        updateUI.run();
        
        // Back Button Logic
        backBtn.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(
                frame,
                "Go back to Main Menu? Current progress will be lost.",
                "Confirm Back",
                JOptionPane.YES_NO_OPTION
            );
            if (option == JOptionPane.YES_OPTION) {
                showMainMenu();
            }
        });

        nextBtn.addActionListener(e -> {
            int selected = -1;
            for (int i = 0; i < 4; i++) {
                if (optionButtons[i].isSelected()) {
                    selected = i;
                    break;
                }
            }

            if (selected == -1) {
                JOptionPane.showMessageDialog(frame, "Please select an answer!", "Answer Required",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            answers[currentQuestion] = selected;
            currentQuestion++;

            if (currentQuestion < questions.length) {
                updateUI.run(); // Just update text, don't recreate frame!
            } else {
                try {
                    calculateScores();
                    JOptionPane.showMessageDialog(null, "Quiz Completed! Scores saved.", "Success",
                            JOptionPane.INFORMATION_MESSAGE);

                    // Clear and go to menu
                    frame.getContentPane().removeAll();
                    frame.revalidate();
                    frame.repaint();
                    showMainMenu(); // Main menu will rebuild its own UI on the same frame
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(frame, "Error submitting quiz: " + ex.getMessage(),
                            "Submission Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    // --- 4. LEADERBOARD + FREQUENCY (Clean Integration) ---
    /**
     * Opens a dialog showing the leaderboard and score frequencies.
     */
    private void showLeaderboardWindow() {
        JDialog dialog = new JDialog(frame, "Leaderboard & Statistics", true);
        dialog.setSize(900, 600);
        dialog.setLocationRelativeTo(frame);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(BG_COLOR); // Beige background

        QuizCompetitor[] all = DatabaseHandler.getAllCompetitors();

        // -- Table Panel --
        String[] columns = { "ID", "Name", "Level", "Country", "S1", "S2", "S3", "S4", "S5", "Overall" };
        Object[][] data = new Object[all.length][10];

        for (int i = 0; i < all.length; i++) {
            QuizCompetitor c = all[i];
            int[] s = c.getScoreArray();
            data[i][0] = c.getCompetitorID();
            data[i][1] = c.getName().getFullName();
            data[i][2] = c.getLevel();
            data[i][3] = c.getCountry();
            data[i][4] = s[0];
            data[i][5] = s[1];
            data[i][6] = s[2];
            data[i][7] = s[3];
            data[i][8] = s[4];
            data[i][9] = String.format("%.2f", c.getOverallScore());
        }

        JTable table = new JTable(data, columns);
        table.setRowHeight(35);
        table.setFont(NORMAL_FONT);
        table.setOpaque(true);
        table.setBackground(CARD_BG); // Warm White rows
        table.setGridColor(new Color(215, 204, 200)); // Soft Brown lines
        table.setSelectionBackground(ACCENT_COLOR); // Caramel selection
        table.setSelectionForeground(Color.WHITE);

        // Header Styling
        JTableHeader header = table.getTableHeader();
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(PRIMARY_COLOR);
        headerRenderer.setForeground(Color.WHITE);
        headerRenderer.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerRenderer.setHorizontalAlignment(JLabel.CENTER);
        header.setDefaultRenderer(headerRenderer);

        table.setFillsViewportHeight(true);

        // Center align cells
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int x = 0; x < table.getColumnCount(); x++) {
            table.getColumnModel().getColumn(x).setCellRenderer(centerRenderer);
        }

        JScrollPane tablePane = new JScrollPane(table);
        tablePane.setBorder(BorderFactory.createEmptyBorder()); // Remove default border
        tablePane.getViewport().setBackground(BG_COLOR); // Match background

        // Add a wrapper to apply padding
        JPanel tableWrapper = new JPanel(new BorderLayout());
        tableWrapper.setBackground(BG_COLOR);
        tableWrapper.setBorder(new EmptyBorder(10, 10, 10, 10));
        tableWrapper.add(tablePane, BorderLayout.CENTER);

        // -- Frequency Panel --
        JPanel frequencyPanel = new JPanel(new GridLayout(1, 6, 10, 10)); // Horizontal stats
        frequencyPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(PRIMARY_COLOR, 1),
                "Score Frequency",
                javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION,
                javax.swing.border.TitledBorder.DEFAULT_POSITION,
                NORMAL_FONT,
                PRIMARY_COLOR));
        frequencyPanel.setBackground(BG_COLOR);

        int[] freq = new int[6];
        for (QuizCompetitor c : all) {
            for (int s : c.getScoreArray()) {
                if (s >= 0 && s <= 5)
                    freq[s]++;
            }
        }

        for (int i = 0; i < freq.length; i++) {
            JPanel statBox = new JPanel(new BorderLayout());
            statBox.setBackground(Color.WHITE);
            statBox.setBorder(BorderFactory.createLineBorder(new Color(215, 204, 200), 2));

            JLabel scoreVal = new JLabel(String.valueOf(freq[i]), SwingConstants.CENTER);
            scoreVal.setFont(new Font("Segoe UI", Font.BOLD, 24));
            scoreVal.setForeground(ACCENT_COLOR);

            JLabel scoreLbl = new JLabel("Score " + i, SwingConstants.CENTER);
            scoreLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            scoreLbl.setForeground(Color.GRAY);

            statBox.add(scoreVal, BorderLayout.CENTER);
            statBox.add(scoreLbl, BorderLayout.SOUTH);
            frequencyPanel.add(statBox);
        }

        // Layout
        dialog.add(tableWrapper, BorderLayout.CENTER);

        JPanel bottomContainer = new JPanel(new BorderLayout());
        bottomContainer.add(frequencyPanel, BorderLayout.CENTER);
        bottomContainer.setBorder(new EmptyBorder(10, 20, 20, 20));
        bottomContainer.setBackground(BG_COLOR);

        // Add Back Button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(BG_COLOR);

        JButton backBtn = new StyledButton("Back");
        backBtn.addActionListener(e -> dialog.dispose());
        buttonPanel.add(backBtn);

        bottomContainer.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(bottomContainer, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    /**
     * Shows a dialog with options to view Short or Full details.
     */
    private void showDetailsDialog() {
        JDialog dialog = new JDialog(frame, "My Details", true);
        dialog.setSize(600, 450);
        dialog.setLocationRelativeTo(frame);
        dialog.setLayout(new BorderLayout());
        dialog.getContentPane().setBackground(BG_COLOR);

        // --- Top Control Panel ---
        JPanel controlPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        controlPanel.setOpaque(false);
        controlPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JButton shortViewBtn = new StyledButton("Short View");
        JButton fullViewBtn = new StyledButton("Full View");

        // Make buttons slightly smaller/different to distinguish from main actions
        Font btnFont = new Font("Segoe UI", Font.BOLD, 12);
        shortViewBtn.setFont(btnFont);
        fullViewBtn.setFont(btnFont);

        controlPanel.add(shortViewBtn);
        controlPanel.add(fullViewBtn);

        dialog.add(controlPanel, BorderLayout.NORTH);

        // --- Content Area ---
        CardPanel contentCard = new CardPanel();
        contentCard.setLayout(new BorderLayout(20, 20));
        contentCard.setBorder(new EmptyBorder(30, 30, 30, 30));

        JTextArea detailsArea = new JTextArea();
        detailsArea.setFont(NORMAL_FONT);
        detailsArea.setForeground(TEXT_COLOR);
        detailsArea.setLineWrap(true);
        detailsArea.setWrapStyleWord(true);
        detailsArea.setEditable(false);
        detailsArea.setOpaque(false);

        // Initial State
        detailsArea.setText(currentUser.getFullDetails());

        contentCard.add(detailsArea, BorderLayout.CENTER);

        // Wrapper for margins
        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setOpaque(false);
        contentWrapper.setBorder(new EmptyBorder(10, 20, 10, 20));
        contentWrapper.add(contentCard);

        dialog.add(contentWrapper, BorderLayout.CENTER);

        // --- Bottom Close Button ---
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(new EmptyBorder(0, 0, 10, 20));

        JButton closeBtn = new StyledButton("Close");
        closeBtn.setBackground(new Color(169, 50, 38)); // Burnt Red
        closeBtn.addActionListener(e -> dialog.dispose());

        bottomPanel.add(closeBtn);
        dialog.add(bottomPanel, BorderLayout.SOUTH);

        // --- Logic ---
        shortViewBtn.addActionListener(e -> detailsArea.setText(currentUser.getShortDetails()));
        fullViewBtn.addActionListener(e -> detailsArea.setText(currentUser.getFullDetails()));

        dialog.setVisible(true);
    }

    // --- HELPERS ---

    /**
     * Creates a base frame with default settings.
     */
    private JFrame createBaseFrame(String title) {
        JFrame f = new JFrame(title);
        f.setSize(800, 600); // Reasonable default size
        f.setMinimumSize(new Dimension(600, 500)); // Enforce minimum
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.setLocationRelativeTo(null);
        return f;
    }

    /**
     * Styles a text field with custom font and border.
     */
    private void styleInput(JTextField field) {
        field.setFont(NORMAL_FONT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(215, 204, 200)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));
    }

    /**
     * Loads questions from the database for the given level.
     */
    private void loadQuestionsFromDB(String level) {
        questions = QuestionDBHandler.getQuestionsByLevel(level);
        if (questions.length != 25) {
            // Fallback for demo/testing if DB is empty or has partial data
            // throw new RuntimeException("Expected 25 questions, found " +
            // questions.length);
            // Alternatively, handle gracefully if < 25
            if (questions.length == 0)
                throw new RuntimeException("No questions found for level " + level);
        }
        Collections.shuffle(Arrays.asList(questions));
        answers = new int[questions.length];
    }

    /**
     * Calculates the final scores based on the answers and saves to the database.
     */
    private void calculateScores() throws Exception {
        int[] finalScores = new int[5];
        // Questions logic: 5 sets of 5 questions?
        // Original code logic:
        // for i=0..4 { for j=0..4 { idx = i*5 + j ... } }
        // implying the 25 questions are grouped into 5 stages?
        // We will keep this logic but ensure array bounds safety.

        for (int i = 0; i < 5; i++) {
            int correct = 0;
            for (int j = 0; j < 5; j++) {
                int idx = i * 5 + j;
                if (idx < questions.length && idx < answers.length) {
                    if (answers[idx] == questions[idx].getCorrectOption())
                        correct++;
                }
            }
            finalScores[i] = correct;
        }

        currentUser = new QuizCompetitor(
                currentUser.getCompetitorID(),
                currentUser.getName(),
                currentUser.getLevel(),
                currentUser.getCountry(),
                finalScores);

        DatabaseHandler.saveCompetitor(currentUser);
    }

    /**
     * Main entry point for the application.
     * 
     * @param args Command line arguments.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(QuizApp::new);
    }
}
