import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;

/**
 * ParkingManagementUI.java
 * ─────────────────────────────────────────────────────────────────────────────
 * Main class — entry point for the Parking Management System.
 *
 * Demonstrates:
 *   • Swing GUI  (JFrame, JPanel, JButton, JLabel, JOptionPane)
 *   • OOP        (uses Vehicle, Ticket, ParkingSlot, ParkingLot)
 *   • Collections (ArrayList via ParkingLot)
 *   • JDBC       (inserts ticket on vehicle exit via DBConnection)
 *   • File I/O   (logs ticket to text file via FileLogger)
 *   • Multithreading (background thread refreshes status bar every 10 s)
 *   • Exception Handling (try-catch blocks for input & DB errors)
 * ─────────────────────────────────────────────────────────────────────────────
 */
public class ParkingManagementUI extends JFrame {

    // ── Layout constants ─────────────────────────────────────────────────────
    private static final int ROWS        = 5;
    private static final int COLS        = 5;
    private static final int TOTAL_SLOTS = ROWS * COLS;   // 25 slots

    // ── Colors ────────────────────────────────────────────────────────────────
    private static final Color COLOR_AVAILABLE = new Color(34, 197, 94);   // Green
    private static final Color COLOR_OCCUPIED  = new Color(239, 68, 68);   // Red
    private static final Color BUTTON_TEXT_COLOR = Color.WHITE;

    // ── Data model ───────────────────────────────────────────────────────────
    private ParkingLot parkingLot;

    // ── UI components ────────────────────────────────────────────────────────
    private JButton[] slotButtons;
    private JLabel statusLabel;

    // ── SQL ──────────────────────────────────────────────────────────────────
    private static final String INSERT_SQL =
        "INSERT INTO tickets (ticket_id, vehicle_number, slot_number, " +
        "entry_time, exit_time, amount) VALUES (?, ?, ?, ?, ?, ?)";

    // ─────────────────────────────────────────────────────────────────────────
    //  Constructor
    // ─────────────────────────────────────────────────────────────────────────
    public ParkingManagementUI() {
        parkingLot  = new ParkingLot(TOTAL_SLOTS);
        slotButtons = new JButton[TOTAL_SLOTS];

        initFrame();
        buildUI();
        startRefreshThread();   // Optional: background status refresh
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Frame configuration
    // ─────────────────────────────────────────────────────────────────────────
    private void initFrame() {
        setTitle("🚗 Parking Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 600);
        setLocationRelativeTo(null);                // Centre on screen
        setResizable(false);
        getContentPane().setBackground(new Color(15, 23, 42));  // Dark navy bg
        setLayout(new BorderLayout(10, 10));
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Build all UI panels
    // ─────────────────────────────────────────────────────────────────────────
    private void buildUI() {
        // ── Top header ──────────────────────────────────────────────────────
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);

        // ── Centre: slot grid ───────────────────────────────────────────────
        JPanel gridPanel = createGridPanel();
        add(gridPanel, BorderLayout.CENTER);

        // ── Bottom: legend + status ─────────────────────────────────────────
        JPanel footerPanel = createFooterPanel();
        add(footerPanel, BorderLayout.SOUTH);
    }

    // -- Header ---------------------------------------------------------------
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(30, 41, 59));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("🏢  SMART PARKING MANAGEMENT SYSTEM", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(new Color(248, 250, 252));

        JLabel subtitle = new JLabel(
            "Total Slots: " + TOTAL_SLOTS + "  |  Click GREEN to park, RED to exit",
            SwingConstants.CENTER);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(148, 163, 184));

        panel.add(title,    BorderLayout.CENTER);
        panel.add(subtitle, BorderLayout.SOUTH);
        return panel;
    }

    // -- Slot Grid ------------------------------------------------------------
    private JPanel createGridPanel() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(new Color(15, 23, 42));
        wrapper.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel grid = new JPanel(new GridLayout(ROWS, COLS, 8, 8));
        grid.setBackground(new Color(15, 23, 42));

        ArrayList<ParkingSlot> slots = parkingLot.getAllSlots();
        for (int i = 0; i < TOTAL_SLOTS; i++) {
            final int slotIndex = i;          // effectively final for lambda
            JButton btn = createSlotButton(slots.get(i));
            btn.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    handleSlotClick(slotIndex + 1);   // slot numbers are 1-based
                }
            });
            slotButtons[i] = btn;
            grid.add(btn);
        }

        wrapper.add(grid, BorderLayout.CENTER);
        return wrapper;
    }

    private JButton createSlotButton(ParkingSlot slot) {
        JButton btn = new JButton("<html><center>Slot " + slot.getSlotNumber() +
                                  "</center></html>");
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(BUTTON_TEXT_COLOR);
        btn.setBackground(COLOR_AVAILABLE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
        return btn;
    }

    // -- Footer ---------------------------------------------------------------
    private JPanel createFooterPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(30, 41, 59));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

        // Legend
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        legend.setBackground(new Color(30, 41, 59));
        legend.add(makeLegendDot(COLOR_AVAILABLE));
        legend.add(makeLabel("Available", Color.WHITE));
        legend.add(Box.createHorizontalStrut(10));
        legend.add(makeLegendDot(COLOR_OCCUPIED));
        legend.add(makeLabel("Occupied",  Color.WHITE));

        // Status
        statusLabel = new JLabel(getStatusText(), SwingConstants.RIGHT);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        statusLabel.setForeground(new Color(94, 234, 212));

        panel.add(legend,      BorderLayout.WEST);
        panel.add(statusLabel, BorderLayout.EAST);
        return panel;
    }

    private JLabel makeLegendDot(Color c) {
        JLabel dot = new JLabel("●");
        dot.setForeground(c);
        dot.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        return dot;
    }

    private JLabel makeLabel(String text, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lbl.setForeground(color);
        return lbl;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Slot click handler — core business logic
    // ─────────────────────────────────────────────────────────────────────────
    private void handleSlotClick(int slotNumber) {
        ParkingSlot slot = parkingLot.getSlot(slotNumber);

        if (!slot.isOccupied()) {
            handleVehicleEntry(slot);
        } else {
            handleVehicleExit(slot);
        }
        updateStatusBar();
    }

    // -- Entry flow -----------------------------------------------------------
    private void handleVehicleEntry(ParkingSlot slot) {
        // Show input dialog for vehicle number
        String vehicleNumber = JOptionPane.showInputDialog(
            this,
            "<html><b>Slot " + slot.getSlotNumber() + "</b><br>Enter Vehicle Number:</html>",
            "Vehicle Entry",
            JOptionPane.PLAIN_MESSAGE
        );

        // Validate input
        if (vehicleNumber == null) return;   // user cancelled
        vehicleNumber = vehicleNumber.trim().toUpperCase();

        if (vehicleNumber.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Vehicle number cannot be empty!", "Invalid Input",
                JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Park the vehicle
        try {
            Vehicle vehicle = new Vehicle(vehicleNumber);
            Ticket  ticket  = slot.park(vehicle.getVehicleNumber());

            // Update button → RED
            slotButtons[slot.getSlotNumber() - 1].setBackground(COLOR_OCCUPIED);
            slotButtons[slot.getSlotNumber() - 1].setText(
                "<html><center>Slot " + slot.getSlotNumber() +
                "<br><small>" + vehicle.getVehicleNumber() + "</small></center></html>"
            );

            // Confirm dialog
            JOptionPane.showMessageDialog(this,
                "✅  Vehicle Parked Successfully!\n\n" +
                "Vehicle  : " + ticket.getVehicleNumber() + "\n" +
                "Slot     : " + ticket.getSlotNumber()    + "\n" +
                "Entry    : " + ticket.getFormattedEntryTime() + "\n" +
                "Ticket ID: " + ticket.getTicketId(),
                "Parking Confirmed", JOptionPane.INFORMATION_MESSAGE);

        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this,
                "Error: " + ex.getMessage(), "Slot Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    // -- Exit flow ------------------------------------------------------------
    private void handleVehicleExit(ParkingSlot slot) {
        int confirm = JOptionPane.showConfirmDialog(this,
            "<html><b>Slot " + slot.getSlotNumber() + "</b> — " +
            slot.getTicket().getVehicleNumber() +
            "<br>Process exit and generate bill?</html>",
            "Vehicle Exit", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            Ticket ticket = slot.release();     // finalises ticket (sets exitTime + amount)

            // Update button → GREEN
            slotButtons[slot.getSlotNumber() - 1].setBackground(COLOR_AVAILABLE);
            slotButtons[slot.getSlotNumber() - 1].setText(
                "<html><center>Slot " + slot.getSlotNumber() + "</center></html>"
            );

            // Show bill
            JOptionPane.showMessageDialog(this,
                ticket.toString() + "\n\nThank you! Please visit again. 😊",
                "Exit Ticket — Slot " + ticket.getSlotNumber(),
                JOptionPane.INFORMATION_MESSAGE);

            // Save to DB
            saveTicketToDB(ticket);

            // Save to file
            FileLogger.logTicket(ticket);

        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this,
                "Error: " + ex.getMessage(), "Exit Error",
                JOptionPane.ERROR_MESSAGE);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  JDBC — Save ticket to MySQL (Exception Handling demo)
    // ─────────────────────────────────────────────────────────────────────────
    private void saveTicketToDB(Ticket ticket) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(INSERT_SQL);

            ps.setLong  (1, ticket.getTicketId());
            ps.setString(2, ticket.getVehicleNumber());
            ps.setInt   (3, ticket.getSlotNumber());
            // Convert LocalDateTime → java.sql.Timestamp
            ps.setTimestamp(4,
                java.sql.Timestamp.valueOf(ticket.getEntryTime()));
            ps.setTimestamp(5,
                java.sql.Timestamp.valueOf(ticket.getExitTime()));
            ps.setDouble(6, ticket.getAmount());

            ps.executeUpdate();
            ps.close();
            System.out.println("Ticket saved to DB: " + ticket.getTicketId());

        } catch (SQLException ex) {
            // Show error but do NOT crash the application
            JOptionPane.showMessageDialog(this,
                "⚠️  Database Error (ticket saved to file instead):\n" + ex.getMessage(),
                "DB Warning", JOptionPane.WARNING_MESSAGE);
            System.err.println("DB Error: " + ex.getMessage());
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Background Thread — refreshes status bar every 10 seconds
    //  Demonstrates: Multithreading (Runnable, Thread)
    // ─────────────────────────────────────────────────────────────────────────
    private void startRefreshThread() {
        Thread refreshThread = new Thread(new Runnable() {
            @Override
            public void run() {
                while (true) {
                    // SwingUtilities.invokeLater keeps GUI updates on EDT
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            updateStatusBar();
                        }
                    });
                    try {
                        Thread.sleep(10_000);   // sleep 10 seconds
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        });
        refreshThread.setDaemon(true);   // dies when JVM exits
        refreshThread.start();
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Helpers
    // ─────────────────────────────────────────────────────────────────────────
    private String getStatusText() {
        return "Available: " + parkingLot.availableCount() +
               "  |  Occupied: " + parkingLot.occupiedCount() +
               "  |  Total: "    + parkingLot.getTotalSlots();
    }

    private void updateStatusBar() {
        statusLabel.setText(getStatusText());
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Main entry point
    // ─────────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        // Use system Look & Feel for a native appearance
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Fall back to default L&F silently
        }

        // Must create/modify Swing components on the Event Dispatch Thread
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new ParkingManagementUI().setVisible(true);
            }
        });
    }
}
