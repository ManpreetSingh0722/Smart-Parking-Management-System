import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

@SuppressWarnings({"unchecked","serial"})
public class HistoryPanel extends JPanel {

    private DefaultTableModel tableModel;
    private ParkingLot        lot;
    private ArrayList<Ticket> completed;

    public HistoryPanel(ParkingLot lot, ArrayList<Ticket> completed) {
        this.lot       = lot;
        this.completed = completed;
        setLayout(new BorderLayout(0, 10));
        setBackground(Theme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setBackground(Theme.BG_MAIN);

        JLabel title = new JLabel("Ticket History");
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        title.setForeground(Theme.C_TEXT);

        JTextField srch = new JTextField();
        srch.setFont(Theme.F_BODY);
        srch.setPreferredSize(new Dimension(200, 30));
        srch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.C_BORDER, 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)));

        JButton srchBtn = plainButton("Search",  Theme.C_BLUE);
        JButton refBtn  = plainButton("Refresh", new Color(100, 116, 139));
        srchBtn.setPreferredSize(new Dimension(70, 30));
        refBtn.setPreferredSize(new Dimension(75, 30));
        srchBtn.addActionListener(e -> filter(srch.getText().trim()));
        refBtn.addActionListener(e -> { srch.setText(""); refresh(); });

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btns.setBackground(Theme.BG_MAIN);
        btns.add(new JLabel("Search:"));
        btns.add(srch);
        btns.add(srchBtn);
        btns.add(refBtn);

        top.add(title, BorderLayout.WEST);
        top.add(btns,  BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        String[] cols = {"Ticket ID", "Vehicle No.", "Slot", "Entry Time", "Exit Time", "Duration", "Amount", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(tableModel);
        table.setFont(Theme.F_BODY);
        table.setRowHeight(30);
        table.setGridColor(new Color(235, 237, 240));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.getTableHeader().setFont(Theme.F_BOLD);
        table.getTableHeader().setBackground(new Color(248, 249, 250));
        table.getTableHeader().setForeground(Theme.C_TEXT);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,1,0,Theme.C_BORDER));
        table.setSelectionBackground(new Color(213, 232, 250));
        table.setSelectionForeground(Theme.C_TEXT);

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(
                    JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                setFont(Theme.F_BODY);
                setBackground(sel ? new Color(213,232,250) : row%2==0 ? Color.WHITE : new Color(250,251,252));
                setForeground(Theme.C_TEXT);
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                if (col == 7 && val != null) {
                    setForeground(val.toString().equals("Parked") ? Theme.C_GREEN : Theme.C_BLUE);
                    setFont(Theme.F_BOLD);
                }
                return this;
            }
        });

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(Theme.C_BORDER, 1));
        sp.getViewport().setBackground(Color.WHITE);
        add(sp, BorderLayout.CENTER);
    }

    public void refresh() {
        tableModel.setRowCount(0);
        for (ParkingSlot s : lot.getAllSlots())
            if (s.isOccupied() && s.getTicket() != null) addRow(s.getTicket(), "Parked");
        for (Ticket t : completed) addRow(t, "Completed");
    }

    private void filter(String q) {
        tableModel.setRowCount(0);
        if (q.isEmpty()) { refresh(); return; }
        String uq = q.toUpperCase();
        for (ParkingSlot s : lot.getAllSlots())
            if (s.isOccupied() && s.getTicket() != null) {
                Ticket t = s.getTicket();
                if (t.getVehicleNumber().contains(uq) || String.valueOf(t.getTicketId()).contains(uq))
                    addRow(t, "Parked");
            }
        for (Ticket t : completed)
            if (t.getVehicleNumber().contains(uq) || String.valueOf(t.getTicketId()).contains(uq))
                addRow(t, "Completed");
    }

    private void addRow(Ticket t, String status) {
        boolean p = status.equals("Parked");
        tableModel.addRow(new Object[]{
            t.getTicketId(), t.getVehicleNumber(), "P" + t.getSlotNumber(),
            t.getFormattedEntryTime(),
            p ? "-" : t.getFormattedExitTime(),
            p ? "-" : t.getDurationString(),
            p ? "-" : "Rs." + String.format("%.0f", t.getAmount()),
            status
        });
    }

    private JButton plainButton(String text, Color color) {
        JButton b = new JButton(text);
        b.setFont(Theme.F_BOLD);
        b.setForeground(Color.WHITE);
        b.setBackground(color);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){ b.setBackground(color.darker()); }
            public void mouseExited (MouseEvent e){ b.setBackground(color); }
        });
        return b;
    }
}
