import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

@SuppressWarnings("serial")
public class MainDashboard extends JFrame {

    private final ParkingLot        parkingLot       = new ParkingLot(25);
    private final TicketDAO         ticketDAO        = new TicketDAO();
    private final ArrayList<Ticket> completedTickets = new ArrayList<>();
    private double                  todayRevenue     = 0.0;

    private StatsPanel        statsPanel;
    private ParkingLotPanel   parkingLotPanel;
    private QuickActionsPanel quickActionsPanel;
    private HistoryPanel      historyPanel;
    private SidebarPanel      sidebarPanel;
    private CardLayout        cardLayout;
    private JPanel            contentPanel;

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new MainDashboard().setVisible(true));
    }

    public MainDashboard() {
        setTitle("Smart Parking Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1100, 680));
        getContentPane().setBackground(Theme.BG_MAIN);
        setLayout(new BorderLayout());

        sidebarPanel = new SidebarPanel(this::onMenuSwitch);
        add(sidebarPanel, BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Theme.BG_MAIN);
        main.add(new HeaderPanel(), BorderLayout.NORTH);

        cardLayout   = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(Theme.BG_MAIN);
        contentPanel.add(buildDashboardView(), "Dashboard");
        contentPanel.add(buildHistoryView(),   "Ticket History");
        contentPanel.add(new SettingsPanel(),  "Settings");
        main.add(contentPanel, BorderLayout.CENTER);
        add(main, BorderLayout.CENTER);

        loadHistoryFromDB();
        updateStats();
    }

    private JPanel buildDashboardView() {
        statsPanel       = new StatsPanel();
        parkingLotPanel  = new ParkingLotPanel(parkingLot, this::handleSlotClick);
        quickActionsPanel= new QuickActionsPanel(parkingLot, this::parkVehicle, this::exitVehicle);

        JPanel centre = new JPanel(new BorderLayout(12,0));
        centre.setBackground(Theme.BG_MAIN);
        centre.add(parkingLotPanel,   BorderLayout.CENTER);
        centre.add(quickActionsPanel, BorderLayout.EAST);

        JPanel dashboard = new JPanel(new BorderLayout(0,12));
        dashboard.setBackground(Theme.BG_MAIN);
        dashboard.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        dashboard.add(statsPanel, BorderLayout.NORTH);
        dashboard.add(centre,     BorderLayout.CENTER);
        return dashboard;
    }

    private JPanel buildHistoryView() {
        historyPanel = new HistoryPanel(parkingLot, completedTickets);
        return historyPanel;
    }

    private void onMenuSwitch(String name) {
        cardLayout.show(contentPanel, name);
        if (name.equals("Ticket History")) historyPanel.refresh();
    }

    private void handleSlotClick(int slotNumber) {
        ParkingSlot slot = parkingLot.getSlot(slotNumber);
        if (!slot.isOccupied()) {
            String vn = JOptionPane.showInputDialog(this,
                "<html><b>Slot "+slotNumber+"</b> — Enter Vehicle Number:</html>",
                "Park Vehicle", JOptionPane.PLAIN_MESSAGE);
            if (vn == null || vn.trim().isEmpty()) return;
            parkVehicle(slotNumber, vn.trim().toUpperCase());
        } else {
            exitVehicle(slotNumber);
        }
    }

    private void parkVehicle(int sn, String vn) {
        try {
            Ticket ticket = parkingLot.getSlot(sn).park(new Vehicle(vn).getVehicleNumber());
            parkingLotPanel.refreshSlot(sn, parkingLot.getSlot(sn));
            quickActionsPanel.refreshDropdown();
            updateStats();
            JOptionPane.showMessageDialog(this,
                "\u2705  Parked!\n\nVehicle : "+ticket.getVehicleNumber()+
                "\nSlot    : "+ticket.getSlotNumber()+
                "\nEntry   : "+ticket.getFormattedEntryTime()+
                "\nTicket  : "+ticket.getTicketId(),
                "Parking Confirmed", JOptionPane.INFORMATION_MESSAGE);
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exitVehicle(int sn) {
        ParkingSlot slot = parkingLot.getSlot(sn);
        if (!slot.isOccupied()) {
            JOptionPane.showMessageDialog(this, "Slot "+sn+" is not occupied.", "Error",
                JOptionPane.ERROR_MESSAGE);
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this,
            "<html><b>Slot "+sn+"</b> — "+slot.getTicket().getVehicleNumber()+
            "<br>Process exit and generate bill?</html>",
            "Vehicle Exit", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        try {
            Ticket t = slot.release();
            completedTickets.add(t);
            todayRevenue += t.getAmount();
            parkingLotPanel.refreshSlot(sn, slot);
            quickActionsPanel.refreshDropdown();
            updateStats();
            ticketDAO.insertTicket(t);
            FileLogger.logTicket(t);
            JOptionPane.showMessageDialog(this, t+"\n\nThank you! \uD83D\uDE0A",
                "Exit Receipt", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStats() {
        statsPanel.update(
            parkingLot.getTotalSlots(),
            parkingLot.availableCount(),
            parkingLot.occupiedCount(),
            todayRevenue);
    }

    private void loadHistoryFromDB() {
        for (Ticket t : ticketDAO.getAllCompletedTickets()) {
            completedTickets.add(t);
            todayRevenue += t.getAmount();
        }
    }
}
