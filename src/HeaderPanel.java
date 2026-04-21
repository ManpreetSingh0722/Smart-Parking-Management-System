import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@SuppressWarnings("serial")
public class HeaderPanel extends JPanel {

    private JLabel clockLabel;

    public HeaderPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_CARD);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.C_BORDER),
            BorderFactory.createEmptyBorder(12, 20, 12, 20)));
        setPreferredSize(new Dimension(0, 54));

        JLabel title = new JLabel("Parking Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Theme.C_TEXT);

        clockLabel = new JLabel();
        clockLabel.setFont(Theme.F_BODY);
        clockLabel.setForeground(Theme.C_MUTED);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        right.setBackground(Theme.BG_CARD);

        JLabel adminLabel = new JLabel("Administrator");
        adminLabel.setFont(Theme.F_SMALL);
        adminLabel.setForeground(Theme.C_MUTED);
        adminLabel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.C_BORDER, 1),
            BorderFactory.createEmptyBorder(3, 10, 3, 10)));

        right.add(clockLabel);
        right.add(adminLabel);

        add(title, BorderLayout.WEST);
        add(right, BorderLayout.EAST);

        startClock();
    }

    private void startClock() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy   HH:mm:ss");
        new javax.swing.Timer(1000, (ActionEvent e) ->
            clockLabel.setText(LocalDateTime.now().format(fmt))
        ).start();
    }
}
