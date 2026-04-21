import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class TicketDAO {

    private static final String INSERT_SQL =
        "INSERT INTO tickets (ticket_id, vehicle_number, slot_number, " +
        "entry_time, exit_time, amount) VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SELECT_ALL =
        "SELECT * FROM tickets ORDER BY exit_time DESC LIMIT 200";

    public void insertTicket(Ticket ticket) {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(INSERT_SQL);
            ps.setLong     (1, ticket.getTicketId());
            ps.setString   (2, ticket.getVehicleNumber());
            ps.setInt      (3, ticket.getSlotNumber());
            ps.setTimestamp(4, Timestamp.valueOf(ticket.getEntryTime()));
            ps.setTimestamp(5, Timestamp.valueOf(ticket.getExitTime()));
            ps.setDouble   (6, ticket.getAmount());
            ps.executeUpdate();
            ps.close();
            System.out.println("Ticket saved to DB: " + ticket.getTicketId());
        } catch (SQLException e) {
            System.err.println("DB insert failed: " + e.getMessage());
        }
    }

    public ArrayList<Ticket> getAllCompletedTickets() {
        ArrayList<Ticket> list = new ArrayList<>();
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(SELECT_ALL);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                long          id     = rs.getLong     ("ticket_id");
                String        vn     = rs.getString   ("vehicle_number");
                int           slot   = rs.getInt      ("slot_number");
                LocalDateTime entry  = rs.getTimestamp("entry_time").toLocalDateTime();
                LocalDateTime exit   = rs.getTimestamp("exit_time").toLocalDateTime();
                double        amount = rs.getDouble   ("amount");
                Ticket t = new Ticket(id, vn, slot, entry, exit, amount);
                list.add(t);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.err.println("DB load failed: " + e.getMessage());
        }
        return list;
    }
}
