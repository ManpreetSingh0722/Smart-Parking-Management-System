import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@SuppressWarnings({"unchecked","serial"})
public class QuickActionsPanel extends JPanel {

    private ParkingLot        lot;
    private JComboBox<String> slotDropdown;

    public QuickActionsPanel(ParkingLot lot,
                             BiConsumer<Integer, String> onPark,
                             Consumer<Integer>           onExit) {
        this.lot = lot;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.BG_CARD);
        setPreferredSize(new Dimension(240, 0));
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.C_BORDER, 1),
            BorderFactory.createEmptyBorder(14, 14, 14, 14)));

        JLabel hdr = new JLabel("Quick Actions");
        hdr.setFont(new Font("Segoe UI", Font.BOLD, 14));
        hdr.setForeground(Theme.C_TEXT);
        hdr.setAlignmentX(LEFT_ALIGNMENT);
        add(hdr);
        add(gap(12));
        add(separator());
        add(gap(12));

        add(sectionLabel("Park Vehicle"));
        add(gap(6));

        JTextField vField = inputField("Vehicle Number");
        add(vField);
        add(gap(6));

        slotDropdown = new JComboBox<>(freeSlots());
        slotDropdown.setFont(Theme.F_BODY);
        slotDropdown.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        slotDropdown.setAlignmentX(LEFT_ALIGNMENT);
        add(slotDropdown);
        add(gap(8));

        JButton parkBtn = actionButton("Park", Theme.C_GREEN);
        parkBtn.addActionListener(e -> {
            String vn  = vField.getText().trim().toUpperCase();
            if (vn.isEmpty()) { error("Enter a vehicle number."); return; }
            String sel = (String) slotDropdown.getSelectedItem();
            if (sel == null || sel.startsWith("--")) { error("No slots available."); return; }
            int sn = Integer.parseInt(sel.replaceAll("\\D+", ""));
            onPark.accept(sn, vn);
            vField.setText("");
            refreshDropdown();
        });
        add(parkBtn);
        add(gap(18));
        add(separator());
        add(gap(12));

        add(sectionLabel("Process Exit"));
        add(gap(6));

        JTextField eField = inputField("Slot Number (1-25)");
        add(eField);
        add(gap(8));

        JButton exitBtn = actionButton("Exit & Bill", Theme.C_RED);
        exitBtn.addActionListener(e -> {
            try {
                int sn = Integer.parseInt(eField.getText().trim());
                onExit.accept(sn);
                eField.setText("");
                refreshDropdown();
            } catch (NumberFormatException ex) {
                error("Enter a valid slot number.");
            }
        });
        add(exitBtn);
        add(Box.createVerticalGlue());
    }

    public void refreshDropdown() {
        slotDropdown.setModel(new DefaultComboBoxModel<>(freeSlots()));
    }

    private String[] freeSlots() {
        ArrayList<String> opts = new ArrayList<>();
        for (ParkingSlot s : lot.getAllSlots())
            if (!s.isOccupied()) opts.add("Slot " + s.getSlotNumber());
        if (opts.isEmpty()) opts.add("-- All slots occupied --");
        return opts.toArray(new String[0]);
    }

    private JTextField inputField(String hint) {
        JTextField f = new JTextField(hint);
        f.setFont(Theme.F_BODY);
        f.setForeground(Theme.C_MUTED);
        f.setBackground(Color.WHITE);
        f.setCaretColor(Theme.C_TEXT);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.C_BORDER, 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        f.setAlignmentX(LEFT_ALIGNMENT);
        f.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (f.getText().equals(hint)) { f.setText(""); f.setForeground(Theme.C_TEXT); }
            }
            public void focusLost(FocusEvent e) {
                if (f.getText().isEmpty()) { f.setText(hint); f.setForeground(Theme.C_MUTED); }
            }
        });
        return f;
    }

    private JButton actionButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(Theme.F_BOLD);
        b.setForeground(Color.WHITE);
        b.setBackground(color);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        b.setAlignmentX(LEFT_ALIGNMENT);
        b.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){ b.setBackground(color.darker()); }
            public void mouseExited (MouseEvent e){ b.setBackground(color); }
        });
        return b;
    }

    private JLabel sectionLabel(String t) {
        JLabel l = new JLabel(t);
        l.setFont(Theme.F_BOLD);
        l.setForeground(Theme.C_TEXT);
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private JSeparator separator() {
        JSeparator s = new JSeparator(JSeparator.HORIZONTAL);
        s.setForeground(Theme.C_BORDER);
        s.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        s.setAlignmentX(LEFT_ALIGNMENT);
        return s;
    }

    private Component gap(int h) { return Box.createVerticalStrut(h); }

    private void error(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Input Error", JOptionPane.WARNING_MESSAGE);
    }
}
