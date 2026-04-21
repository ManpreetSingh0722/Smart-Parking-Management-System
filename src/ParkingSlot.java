public class ParkingSlot {

    private int slotNumber;
    private boolean isOccupied;
    private Ticket ticket;

    public ParkingSlot(int slotNumber) {
        this.slotNumber = slotNumber;
        this.isOccupied = false;
        this.ticket     = null;
    }

    public Ticket park(String vehicleNumber) {
        if (isOccupied) {
            throw new IllegalStateException("Slot " + slotNumber + " is already occupied.");
        }
        this.ticket     = new Ticket(vehicleNumber, slotNumber);
        this.isOccupied = true;
        return this.ticket;
    }

    public Ticket release() {
        if (!isOccupied) {
            throw new IllegalStateException("Slot " + slotNumber + " is already empty.");
        }
        ticket.finalise();
        isOccupied = false;
        Ticket completed = this.ticket;
        this.ticket = null;
        return completed;
    }

    public int     getSlotNumber() { return slotNumber; }
    public boolean isOccupied()    { return isOccupied; }
    public Ticket  getTicket()     { return ticket;     }

    @Override
    public String toString() {
        return "ParkingSlot{slot=" + slotNumber + ", occupied=" + isOccupied + "}";
    }
}
