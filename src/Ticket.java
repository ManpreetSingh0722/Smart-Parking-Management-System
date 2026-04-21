import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Ticket {

    private long ticketId;
    private String vehicleNumber;
    private int slotNumber;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private double amount;

    private static final double RATE_PER_HOUR = 20.0;
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public Ticket(String vehicleNumber, int slotNumber) {
        this.ticketId      = System.currentTimeMillis();
        this.vehicleNumber = vehicleNumber;
        this.slotNumber    = slotNumber;
        this.entryTime     = LocalDateTime.now();
        this.exitTime      = null;
        this.amount        = 0.0;
    }

    public Ticket(long ticketId, String vehicleNumber, int slotNumber,
                  LocalDateTime entryTime, LocalDateTime exitTime, double amount) {
        this.ticketId      = ticketId;
        this.vehicleNumber = vehicleNumber;
        this.slotNumber    = slotNumber;
        this.entryTime     = entryTime;
        this.exitTime      = exitTime;
        this.amount        = amount;
    }

    public void finalise() {
        this.exitTime = LocalDateTime.now();
        Duration duration = Duration.between(entryTime, exitTime);
        long hours = Math.max(1, (long) Math.ceil(duration.toMinutes() / 60.0));
        this.amount = hours * RATE_PER_HOUR;
    }

    public long getTicketId()           { return ticketId;      }
    public String getVehicleNumber()    { return vehicleNumber; }
    public int getSlotNumber()          { return slotNumber;    }
    public LocalDateTime getEntryTime() { return entryTime;     }
    public LocalDateTime getExitTime()  { return exitTime;      }
    public double getAmount()           { return amount;         }

    public String getFormattedEntryTime() {
        return entryTime != null ? entryTime.format(FORMATTER) : "-";
    }

    public String getFormattedExitTime() {
        return exitTime != null ? exitTime.format(FORMATTER) : "-";
    }

    public String getDurationString() {
        if (exitTime == null) return "N/A";
        Duration d = Duration.between(entryTime, exitTime);
        long hrs  = d.toHours();
        long mins = d.toMinutes() % 60;
        return hrs + " hr " + mins + " min";
    }

    @Override
    public String toString() {
        return "========== PARKING TICKET ==========\n" +
               "Ticket ID    : " + ticketId       + "\n" +
               "Vehicle No.  : " + vehicleNumber  + "\n" +
               "Slot Number  : " + slotNumber     + "\n" +
               "Entry Time   : " + getFormattedEntryTime() + "\n" +
               "Exit Time    : " + getFormattedExitTime()  + "\n" +
               "Duration     : " + getDurationString()     + "\n" +
               "Amount Due   : \u20B9" + String.format("%.2f", amount) + "\n" +
               "====================================";
    }
}
