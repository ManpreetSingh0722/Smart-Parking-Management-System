import java.util.ArrayList;

public class ParkingLot {

    private ArrayList<ParkingSlot> slots;
    private int totalSlots;

    public ParkingLot(int totalSlots) {
        this.totalSlots = totalSlots;
        this.slots = new ArrayList<>();
        for (int i = 1; i <= totalSlots; i++) {
            slots.add(new ParkingSlot(i));
        }
    }

    public ParkingSlot getSlot(int slotNumber) {
        if (slotNumber < 1 || slotNumber > totalSlots) {
            throw new IllegalArgumentException("Invalid slot number: " + slotNumber);
        }
        return slots.get(slotNumber - 1);
    }

    public int availableCount() {
        int count = 0;
        for (ParkingSlot slot : slots) {
            if (!slot.isOccupied()) count++;
        }
        return count;
    }

    public int occupiedCount() {
        return totalSlots - availableCount();
    }

    public ArrayList<ParkingSlot> getAllSlots() {
        return slots;
    }

    public int getTotalSlots() {
        return totalSlots;
    }
}
