import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AlarmApplication extends JFrame {
    private JTextField inputHour;
    private JButton setButton;
    private JButton exitButton;
    private ScheduledExecutorService ses = Executors.newSingleThreadScheduledExecutor();

    public AlarmApplication() {
        setTitle("Alarm Application");
        setSize(300, 150);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new FlowLayout());

        add(new JLabel("Use HH:MM:SS format. Enter Hour: "));
        inputHour = new JTextField(8);
        add(inputHour);

        setButton = new JButton("Set Alarm");
        add(setButton);

        setButton.addActionListener(e -> setAlarm());

        exitButton = new JButton("Exit");
        add(exitButton);

        exitButton.addActionListener(e -> {
                ses.shutdown();
                System.exit(0);});
        setVisible(true);
    }

    private void setAlarm(){
        try {
            LocalTime alarmHour = LocalTime.parse(inputHour.getText());
            LocalTime now = LocalTime.now();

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

    public static void main(String[] args){
        SwingUtilities.invokeLater(AlarmApplication::new);
    }
}
