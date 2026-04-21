import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.function.Consumer;

@SuppressWarnings("serial")
public class ParkingLotPanel extends JPanel {

    private SlotCell[] cells = new SlotCell[25];

    public ParkingLotPanel(ParkingLot lot, Consumer<Integer> onSlotClick) {
        setLayout(new BorderLayout(0, 10));
        setBackground(Theme.BG_CARD);
        setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.C_BORDER, 1),
            BorderFactory.createEmptyBorder(12, 14, 14, 14)));

        JPanel hdr = new JPanel(new BorderLayout());
        hdr.setBackground(Theme.BG_CARD);

        JLabel t = new JLabel("Parking Layout  —  Floor 1");
        t.setFont(Theme.F_TITLE);
        t.setForeground(Theme.C_TEXT);

        JPanel leg = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        leg.setBackground(Theme.BG_CARD);
        leg.add(legendItem("Available", Theme.C_GREEN));
        leg.add(legendItem("Occupied",  Theme.C_RED));

        hdr.add(t,   BorderLayout.WEST);
        hdr.add(leg, BorderLayout.EAST);
        add(hdr, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(5, 5, 6, 8));
        grid.setBackground(Theme.BG_CARD);
        ArrayList<ParkingSlot> slots = lot.getAllSlots();
        for (int i = 0; i < 25; i++) {
            final int sn = i + 1;
            SlotCell cell = new SlotCell(slots.get(i));
            cell.addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) { onSlotClick.accept(sn); }
            });
            cells[i] = cell;
            grid.add(cell);
        }
        add(grid, BorderLayout.CENTER);
    }

    public void refreshSlot(int slotNumber, ParkingSlot slot) {
        cells[slotNumber - 1].refresh(slot);
    }

    private JPanel legendItem(String text, Color color) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        p.setBackground(Theme.BG_CARD);
        JPanel dot = new JPanel();
        dot.setBackground(color);
        dot.setPreferredSize(new Dimension(10, 10));
        JLabel l = new JLabel(text);
        l.setFont(Theme.F_SMALL);
        l.setForeground(Theme.C_MUTED);
        p.add(dot); p.add(l);
        return p;
    }
}
