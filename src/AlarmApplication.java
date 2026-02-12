import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AlarmApplication extends JFrame {
    private JTextField input;
    private JTextField extraInput;
    private JButton exitButton;
    private JButton alarmButton;
    private JButton timerButton;
    private JButton setButton;
    private JButton backButton;
    private ScheduledExecutorService ses = Executors.newSingleThreadScheduledExecutor();
    private JPanel mainPanel;
    private CardLayout cardLayout;

    public AlarmApplication() {
        // Setup GUI
        setTitle("Alarm Application");
        setSize(300, 150);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        //Card-style panel management
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        // Creating selection panel
        JPanel selectionPanel = new JPanel();
        // Vertical design and center alignment
        selectionPanel.setLayout(new BoxLayout(selectionPanel, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Select Mode:");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        selectionPanel.add(title);
        // New panel for buttons with FlowLayout
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        alarmButton = new JButton(("Alarm"));
        alarmButton.addActionListener(e -> createAlarmPanel());
        buttonPanel.add(alarmButton);

        timerButton = new JButton("Timer");
        timerButton.addActionListener(e -> createTimerPanel());
        buttonPanel.add(timerButton);

        exitButton = new JButton("Exit");
        exitButton.addActionListener(e -> {
            ses.shutdown();
            System.exit(0);});
        buttonPanel.add(exitButton);

        selectionPanel.add(buttonPanel);

        mainPanel.add(selectionPanel, "Selection");
        // Adding mainPanel to frame(JFrame)
        add(mainPanel);
        // Card selection
        cardLayout.show(mainPanel, "Selection");

        setVisible(true);
    }

    private void createAlarmPanel() {
        JPanel alarmPanel = new JPanel(new FlowLayout());

        alarmPanel.add(new JLabel("Use HH:MM:SS format. Enter Hour: "));
        input = new JTextField(8);
        alarmPanel.add(input);

        setButton = new JButton("Set Alarm");
        setButton.addActionListener(e -> setAlarm()); // Call logic method
        alarmPanel.add(setButton);

        backButton = new JButton("Back");
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "Selection"));
        alarmPanel.add(backButton);

        mainPanel.add(alarmPanel, "Alarm");
        cardLayout.show(mainPanel, "Alarm");
    }

    private void setAlarm(){
        // Alarm setting logic
        try {
            // Variables
            String timeText = input.getText();
            LocalTime alarmHour = LocalTime.parse(timeText);
            LocalTime now = LocalTime.now();

            // Calculate time difference
            long delay = Duration.between(now, alarmHour).toSeconds();

            // Avoiding negative delay
            if (delay < 0) {
                delay += 24 * 3600;
            }

            // Set alarm and choose sound
            ses.schedule(() -> {
                Toolkit.getDefaultToolkit().beep();
                JOptionPane.showMessageDialog(null, "It's TIME!!");
            }, delay, TimeUnit.SECONDS);

            // Display confirmation message
            JOptionPane.showMessageDialog(this, "Alarm set in " + delay + " seconds");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid time format. Use HH:MM:SS");
        }
    }

    private void createTimerPanel(){
        JPanel timerPanel = new JPanel(new FlowLayout());

        timerPanel.add(new JLabel("Enter work time: "));
        input = new JTextField(2);
        timerPanel.add(input);

        timerPanel.add(new JLabel("Enter break time: "));
        extraInput = new JTextField(2);
        timerPanel.add(extraInput);

        setButton = new JButton("Set");
        setButton.addActionListener(e -> setTimer()); // Call logic method
        timerPanel.add(setButton);

        backButton = new JButton("Back");
        backButton.addActionListener(e -> cardLayout.show(mainPanel, "Selection"));
        timerPanel.add(backButton);

        JButton stopButton = new JButton("Stop Pomodoro");

        stopButton.addActionListener(e -> {
            // Stop process
            ses.shutdownNow();
            // Initialize again
            ses = Executors.newSingleThreadScheduledExecutor();

            JOptionPane.showMessageDialog(this, "Pomodoro correctly stopped");
        });

        timerPanel.add(stopButton);

        mainPanel.add(timerPanel, "Timer");
        cardLayout.show(mainPanel, "Timer");
    }

    private void setTimer(){
        try {
            // Recollecting data
            int workTime = Integer.parseInt(input.getText());
            int relaxTime = Integer.parseInt(extraInput.getText());

            // Run work cycle
            workLogic(workTime, relaxTime);

            JOptionPane.showMessageDialog(this, "Starting Pomodoro!");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Insert only numbers");
        }
    }

    private void workLogic(int workTime, int relaxTime) {
        // Setting work time
        ses.schedule(() -> {
            Toolkit.getDefaultToolkit().beep();
            JOptionPane.showMessageDialog(null, "Stop working! Break starts");

            // Call break method
            breakLogic(workTime, relaxTime);

        }, workTime, TimeUnit.MINUTES);
    }

    private void breakLogic(int workTime, int relaxTime) {
        // Setting break time
        ses.schedule(() -> {
            Toolkit.getDefaultToolkit().beep();
            JOptionPane.showMessageDialog(null, "Break is finish! Back ti work");

            // Call work method
            workLogic(workTime, relaxTime);

        }, relaxTime, TimeUnit.MINUTES);
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(AlarmApplication::new);
    }
}
