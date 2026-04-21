import javax.swing.*;
import java.awt.*;

@SuppressWarnings("serial")
public class SettingsPanel extends JPanel {

    public SettingsPanel() {
        setLayout(new BorderLayout());
        setBackground(Theme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Theme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.C_BORDER, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel title = new JLabel("System Settings");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Theme.C_TEXT);
        title.setAlignmentX(LEFT_ALIGNMENT);
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        JSeparator sep = new JSeparator();
        sep.setForeground(Theme.C_BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sep.setAlignmentX(LEFT_ALIGNMENT);
        card.add(sep);
        card.add(Box.createVerticalStrut(16));

        String[][] rows = {
            {"Total Parking Slots",  "25 slots"},
            {"Parking Rate",         "Rs.20 per hour"},
            {"Minimum Charge",       "1 hour minimum"},
            {"Database",             "MySQL  (parking_db)"},
            {"Log File",             "parking_log.txt"}
        };

        for (String[] r : rows) {
            JPanel row = new JPanel(new BorderLayout());
            row.setBackground(new Color(248, 249, 250));
            row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.C_BORDER),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            row.setAlignmentX(LEFT_ALIGNMENT);

            JLabel key = new JLabel(r[0]); key.setFont(Theme.F_BODY);  key.setForeground(Theme.C_MUTED);
            JLabel val = new JLabel(r[1]); val.setFont(Theme.F_BOLD);  val.setForeground(Theme.C_TEXT);
            row.add(key, BorderLayout.WEST);
            row.add(val, BorderLayout.EAST);
            card.add(row);
        }

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(Theme.BG_MAIN);
        wrap.setMaximumSize(new Dimension(560, Integer.MAX_VALUE));
        wrap.add(card, BorderLayout.NORTH);
        add(wrap, BorderLayout.NORTH);
    }
}
