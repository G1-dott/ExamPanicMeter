import javax.swing.*;
import java.time.LocalDate;

/** Entry point: builds the window on the Swing event thread. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {   // same look on every computer, so the meter colours always show
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) { }
            PanicMeterPanel panel = new PanicMeterPanel(LocalDate.now());
            panel.loadSampleData();
            JFrame frame = new JFrame("Exam Panic Meter");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setContentPane(panel);
            frame.setSize(900, 620);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
