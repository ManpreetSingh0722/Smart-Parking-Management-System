import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.function.Consumer;

@SuppressWarnings("serial")
public class SidebarPanel extends JPanel {

    private static final String[] NAMES = {"Dashboard", "Ticket History", "Settings"};

    private String           activeMenu = "Dashboard";
    private Consumer<String> onSwitch;

    public SidebarPanel(Consumer<String> onSwitch) {
        this.onSwitch = onSwitch;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.BG_SIDEBAR);
        setPreferredSize(new Dimension(200, 0));
        setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));
        populate();
    }

    private void populate() {
        removeAll();

        JPanel logoPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        logoPanel.setBackground(Theme.BG_SIDEBAR);
        logoPanel.setMaximumSize(new Dimension(200, 64));
        logoPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
        JLabel logo = new JLabel("SMART PARK");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 15));
        logo.setForeground(Color.WHITE);
        logoPanel.add(logo);
        add(logoPanel);

        JSeparator sep = new JSeparator(JSeparator.HORIZONTAL);
        sep.setForeground(new Color(50, 65, 90));
        sep.setMaximumSize(new Dimension(200, 1));
        add(sep);

        add(Box.createVerticalStrut(10));
        JLabel section = new JLabel("  MENU");
        section.setFont(new Font("Segoe UI", Font.BOLD, 10));
        section.setForeground(new Color(100, 120, 145));
        section.setBorder(BorderFactory.createEmptyBorder(8, 14, 6, 0));
        section.setMaximumSize(new Dimension(200, 26));
        add(section);

        for (String name : NAMES) {
            add(menuItem(name));
        }

        add(Box.createVerticalGlue());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        bottom.setBackground(Theme.BG_SIDEBAR);
        bottom.setMaximumSize(new Dimension(200, 44));
        JLabel ver = new JLabel("v1.0  |  Parking System");
        ver.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        ver.setForeground(new Color(80, 100, 125));
        bottom.add(ver);
        add(bottom);

        revalidate();
        repaint();
    }

    private JPanel menuItem(String name) {
        boolean active = name.equals(activeMenu);
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        item.setMaximumSize(new Dimension(200, 42));
        item.setCursor(new Cursor(Cursor.HAND_CURSOR));
        item.setBackground(active ? new Color(44, 62, 90) : Theme.BG_SIDEBAR);
        item.setBorder(BorderFactory.createMatteBorder(0, active ? 3 : 0, 0, 0, Theme.C_SIDEBAR_A));

        JLabel lbl = new JLabel(name);
        lbl.setFont(active ? Theme.F_BOLD : Theme.F_BODY);
        lbl.setForeground(active ? Color.WHITE : Theme.C_SIDEBAR_T);
        item.add(lbl);

        item.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { setActive(name); onSwitch.accept(name); }
            public void mouseEntered(MouseEvent e) { if (!active) item.setBackground(new Color(38, 52, 75)); }
            public void mouseExited (MouseEvent e) { if (!active) item.setBackground(Theme.BG_SIDEBAR); }
        });
        return item;
    }

    public void setActive(String name) { activeMenu = name; populate(); }
}
