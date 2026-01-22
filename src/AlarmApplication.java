import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AlarmApplication extends JFrame {
    private JTextField input;
    private JButton setButton;
    private JButton exitButton;
    private JButton alarmButton;
    private JButton timerButton;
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
        alarmButton.addActionListener(e -> setAlarm());
        buttonPanel.add(alarmButton);

        timerButton = new JButton("Timer");
        timerButton.addActionListener(e -> setTimer());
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

    private void setAlarm(){
        // Alarm setting logic
        try {
            LocalTime alarmHour = LocalTime.parse(input.getText());
            LocalTime now = LocalTime.now();

            add(new JLabel("Use HH:MM:SS format. Enter Hour: "));
            input = new JTextField(8);
            add(input);

            setButton = new JButton("Set Alarm");
            add(setButton);

            //setButton.addActionListener(e -> setAlarm());

            exitButton = new JButton("Exit");
            add(exitButton);

            exitButton.addActionListener(e -> {
                ses.shutdown();
                System.exit(0);});
            setVisible(true);

            long delay = Duration.between(now, alarmHour).toSeconds();

            if (delay < 0) {
                delay += 24 * 3600;
            }

            ses.schedule(() -> {
                Toolkit.getDefaultToolkit().beep();
                JOptionPane.showMessageDialog(null, "It's TIME!!");
            }, delay, TimeUnit.SECONDS);

            JOptionPane.showMessageDialog(this, "Alarm set in " + delay + " seconds");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Invalid time format. Use HH:MM:SS.");
        }
    }

    private void setTimer(){
        add(new JLabel("Use HH:MM:SS format. Enter time: "));
        input = new JTextField(8);
        add(input);
    }

    public static void main(String[] args){
        SwingUtilities.invokeLater(AlarmApplication::new);
    }
}
