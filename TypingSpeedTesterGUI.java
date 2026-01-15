import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Random;

// Base class for Typing Speed Tester GUI
public class TypingSpeedTesterGUI extends JFrame {

    //UI Components
    private JTextArea display;      // Shows words and test results
    private JTextField inputField;  // User types words here
    private JButton startButton;    // Starts the typing test
    private JPanel keyboardPanel;   // Displays finger placement guide

    //Color Sets (Dark Theme) 
    private final Color BG_DARK = new Color(18, 18, 18);
    private final Color BG_GRAY = new Color(28, 28, 30);
    private final Color GREENY = new Color(0, 230, 118);
    private final Color LightGray = new Color(230, 230, 230);
    private final Color CYAN = new Color(0, 255, 255);
    private final Color RED = new Color(255, 60, 60);

    //Word Bank
    private String[] words = {
        "apple","banana","cat","dog","fine","goat","house","ice","kite","lion",
        "monkey","nest","orange","pencil","queen","river","sun","tree","van","water",
        "happy","sad","fast","slow","jump","run","walk","sleep","game","play",
        "book","chair","desk","lamp","note","pen","road","star","cloud","rain",
        "moon","sky","car","bike","train","plane","ball","box","cup","key",
        "hat","shoe","shirt","pants","sock","door","window","bag","ring","coin",
        "clock","phone","watch","glass","leaf","flower","seed","bird","fish","ant",
        "bee","frog","cow","pig","hen","duck","goose","sheep","horse","camel",
        "table","pizza","beach","smile","heart","music","light","dance","dream","color",
        "green","friend","magic","tiger","robot","bread","story","laugh","peace","world"
    };

    //Test Variables
    private String[] testWords;   // Words used for the current test
    private int currentIndex = 0; // Tracks which word user is on
    private int correctWords = 0; // Number of correct words typed
    private int totalWords = 0;   // Total words attempted
    private long startTime;       // Test start time
    private Timer timer;          // Timer for countdown
    private int timeLimit;        // Duration of test (easy/hard)

    //Constructor (The whole outer Frame)
    public TypingSpeedTesterGUI() {
        setTitle("Typing Speed Tester");
        setSize(800, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null); // Centers window

        // Main container panel (acts as root layout)
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BG_DARK);
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        //Header section (title area)
        JPanel headerPanel = createHeaderPanel();
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        

        //Text display area (shows words/test output)
        display = new JTextArea();
        display.setFont(new Font("JetBrains Mono", Font.PLAIN, 24));
        display.setEditable(false);
        display.setBackground(BG_GRAY);
        display.setForeground(GREENY);
        display.setCaretColor(GREENY);
        display.setLineWrap(true);
        display.setWrapStyleWord(true);
        display.setBorder(new CompoundBorder(
            new LineBorder(new Color(60, 60, 60), 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));

        // Scroll for display area
       JScrollPane scrollPanel = new JScrollPane(display);
        scrollPanel.setBorder(null);
        scrollPanel.getViewport().setBackground(BG_GRAY);
        mainPanel.add(scrollPanel, BorderLayout.CENTER);

        //Bottom section (input field + start button) 
        JPanel bottomPanel = new JPanel(new BorderLayout(15, 15));
        bottomPanel.setBackground(BG_DARK);

        // Input field setup
        inputField = new JTextField();
        inputField.setFont(new Font("JetBrains Mono", Font.PLAIN, 24));
        inputField.setEnabled(false);
        inputField.setCaretColor(RED);
        inputField.setBackground(BG_GRAY);
        inputField.setForeground(RED);
        inputField.setBorder(new CompoundBorder(
            new LineBorder(new Color(60, 60, 60), 1, true),
            new EmptyBorder(15, 20, 15, 20)
        ));
        bottomPanel.add(inputField, BorderLayout.CENTER);

        // Start button setup
        startButton = new JButton("START TEST");
        startButton.setFont(new Font("JetBrains Mono", Font.BOLD, 16));
        startButton.setBackground(GREENY);
        startButton.setForeground(BG_DARK);
        startButton.setFocusPainted(false);
        startButton.setBorderPainted(false);
        startButton.setPreferredSize(new Dimension(150, 55));
        startButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Hover color change
        startButton.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                startButton.setBackground(new Color(0, 200, 100));
            }
            public void mouseExited(MouseEvent e) {
                startButton.setBackground(GREENY);
            }
        });
        bottomPanel.add(startButton, BorderLayout.EAST);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        add(mainPanel);

        // Button listener to start test
        startButton.addActionListener(e -> startTest());

        // Handles typing input + space key
        inputField.addActionListener(e -> checkInput());
        inputField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_SPACE) {
                    e.consume(); // prevent space from being added
                    checkInput();
                }
            }
        });
    }

    //Header Panel (Title + Keyboard Guide)
    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout(10, 10));
        headerPanel.setBackground(BG_DARK);

        // Title text
        JLabel titleLabel = new JLabel("⚡ TYPING SPEED TESTER");
        titleLabel.setFont(new Font("JetBrains Mono", Font.BOLD, 28));
        titleLabel.setForeground(GREENY);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        // Keyboard guide area
        keyboardPanel = new JPanel();
        keyboardPanel.setLayout(new BoxLayout(keyboardPanel, BoxLayout.Y_AXIS));
        keyboardPanel.setBackground(BG_GRAY);
        keyboardPanel.setBorder(new CompoundBorder(
            new LineBorder(new Color(60, 60, 60), 1, true),
            new EmptyBorder(15, 20, 15, 20)
        ));

        JLabel guideTitle = new JLabel("⌨ FINGER PLACEMENT GUIDE");
        guideTitle.setFont(new Font("JetBrains Mono", Font.BOLD, 16));
        guideTitle.setForeground(LightGray);
        guideTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        keyboardPanel.add(guideTitle);
        keyboardPanel.add(Box.createVerticalStrut(10));

        // Add guide lines
        addGuideLine("LEFT HAND", " A S D F  •  Pinky: Q A Z");
        addGuideLine(" RIGHT HAND", "J K L  •  Pinky:  ;  /  P ");
        addGuideLine(" THUMBS ", "Spacebar");

        headerPanel.add(keyboardPanel, BorderLayout.CENTER);
        return headerPanel;
    }

    // Adds a single line to the keyboard guide
    private void addGuideLine(String label, String keys) {
        JPanel linePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 5));
        linePanel.setBackground(BG_GRAY);

        JLabel labelText = new JLabel(label + ":");
        labelText.setFont(new Font("JetBrains Mono", Font.BOLD, 14));
        labelText.setForeground(CYAN);

        JLabel keysText = new JLabel(keys);
        keysText.setFont(new Font("JetBrains Mono", Font.PLAIN, 14));
        keysText.setForeground(CYAN);

        linePanel.add(labelText);
        linePanel.add(keysText);
        keyboardPanel.add(linePanel);
    }
    //Starts the test 
    private void startTest() {
        // Mode selection dialog
        Object[] options = {"Easy (1 min)", "Hard (3 min)"};
        int choice = JOptionPane.showOptionDialog(this, "Choose Mode:", "Mode Selection",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0] );
        if (choice == JOptionPane.CLOSED_OPTION) return;

        // Set time limit based on mode
        timeLimit = (choice == 0) ? 60000 : 180000;

        // Randomly select 100 words
        Random rand = new Random();
        testWords = new String[100];
        for (int i = 0; i < 100; i++) testWords[i] = words[rand.nextInt(words.length)];

        // Reset UI and counters
        display.setText("Mode selected: " + ((choice==0)?"Easy (1 min)":"Hard (3 min)") + "\n");
        display.append("Typing test started!\n\n");

        currentIndex = 0;
        correctWords = 0;
        totalWords = 0;

        inputField.setEnabled(true);//enables input field 
        inputField.requestFocusInWindow();

        showNextWord();
        startTime = System.currentTimeMillis();

        // Timer starts
        timer = new Timer(timeLimit, e -> endTest());
        timer.setRepeats(false);
        timer.start();

        startButton.setEnabled(false);
    }

    //Displays next word to type 
    private void showNextWord() {
        if (currentIndex < testWords.length) {
            display.append("Type: " + testWords[currentIndex] + "\n");
            display.setCaretPosition(display.getDocument().getLength());
        } else {
            endTest();
        }
    }

    //Checks user input correctness 
    private void checkInput() {
        String input = inputField.getText().trim();
             inputField.setText("");
       
    if (!input.isEmpty()){
             totalWords++;
        
        if (currentIndex < testWords.length) {
            if (input.equals(testWords[currentIndex])) {
                correctWords++;  
            }
            currentIndex++;  
        }       
        if (currentIndex >= testWords.length) endTest();
        else showNextWord();
    }
}
    //end test and show result
    private void endTest() {
        if (timer != null) timer.stop();
        inputField.setEnabled(false);
    
        double timeTakenMinutes = (System.currentTimeMillis() - startTime) / 60000.0;
        double wpm = (timeTakenMinutes > 0) ? (correctWords / timeTakenMinutes) : 0.0;
        double accuracy = (totalWords > 0) ? (correctWords * 100.0 / totalWords) : 0.0;
    
        display.setFont(new Font("JetBrains Mono", Font.PLAIN, 20));
        display.setForeground(Color.LIGHT_GRAY);       
        display.append("========================================\n");
        display.append("                     TYPING TEST RESULTS\n");
        display.append("========================================\n");
        display.append(String.format("%-28s: %8.0f\n", "Words per minute (WPM)", wpm));
        display.append(String.format("%-38s: %8.2f%%\n", "Accuracy", accuracy));
        display.append(String.format("%-32s: %8d\n", "Words typed correctly", correctWords));
        display.append(String.format("%-34s: %8d\n", "Total words typed", totalWords));
        display.append(String.format("%-37s: %8.2f minutes\n", "Time taken", timeTakenMinutes));      
        display.append("========================================\n");
              
        
        startButton.setEnabled(true);
    } 
    
    //Main Method
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TypingSpeedTesterGUI().setVisible(true));
    }
}
