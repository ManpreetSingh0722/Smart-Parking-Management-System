import javax.swing.*;
import java.awt.*;

@SuppressWarnings("serial")
public class StatsPanel extends JPanel {

    private JLabel valTotal, valAvail, valOccup, valRevenue;

    public StatsPanel() {
        setLayout(new GridLayout(1, 4, 10, 0));
        setBackground(Theme.BG_MAIN);
        setPreferredSize(new Dimension(0, 100));

        valTotal   = numLabel("25",   Theme.C_BLUE);
        valAvail   = numLabel("25",   Theme.C_GREEN);
        valOccup   = numLabel("0",    Theme.C_RED);
        valRevenue = numLabel("Rs.0", Theme.C_PURPLE);

        add(card("Total Slots",     valTotal,   Theme.C_BLUE));
        add(card("Available",       valAvail,   Theme.C_GREEN));
        add(card("Occupied",        valOccup,   Theme.C_RED));
        add(card("Today's Revenue", valRevenue, Theme.C_PURPLE));
    }

    public void update(int total, int avail, int occup, double revenue) {
        valTotal.setText(String.valueOf(total));
        valAvail.setText(String.valueOf(avail));
        valOccup.setText(String.valueOf(occup));
        valRevenue.setText("Rs." + String.format("%.0f", revenue));
    }

    private JLabel numLabel(String text, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(Theme.F_LARGE);
        l.setForeground(color);
        return l;
    }

    private JPanel card(String title, JLabel val, Color accent) {
        JPanel c = new JPanel(new BorderLayout());
        c.setBackground(Theme.BG_CARD);
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.C_BORDER, 1),
            BorderFactory.createEmptyBorder(0, 0, 0, 0)));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(4, 0));

        JPanel body = new JPanel(new BorderLayout(0, 4));
        body.setBackground(Theme.BG_CARD);
        body.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel t = new JLabel(title);
        t.setFont(Theme.F_SMALL);
        t.setForeground(Theme.C_MUTED);

        body.add(t,   BorderLayout.NORTH);
        body.add(val, BorderLayout.CENTER);

        c.add(accentBar, BorderLayout.WEST);
        c.add(body,      BorderLayout.CENTER);
        return c;
    }
}
