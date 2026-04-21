import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class SlotCell extends JPanel {

    private ParkingSlot slot;
    private boolean     hovered;

    SlotCell(ParkingSlot slot) {
        this.slot = slot;
        setOpaque(false);
        setPreferredSize(new Dimension(90, 70));
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { hovered = true;  repaint(); }
            public void mouseExited (MouseEvent e) { hovered = false; repaint(); }
        });
    }

    public void refresh(ParkingSlot s) { this.slot = s; repaint(); }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth(), h = getHeight();
        boolean occ = slot.isOccupied();

        Color bgColor  = occ ? new Color(253, 237, 236) : new Color(232, 245, 233);
        Color border   = occ ? Theme.C_RED   : Theme.C_GREEN;
        Color txtColor = occ ? Theme.C_RED   : new Color(27, 120, 60);

        if (hovered) bgColor = occ ? new Color(250, 220, 218) : new Color(212, 237, 214);

        g2.setColor(bgColor);
        g2.fillRoundRect(0, 0, w, h, 8, 8);
        g2.setColor(border);
        g2.setStroke(new BasicStroke(hovered ? 2f : 1.5f));
        g2.drawRoundRect(1, 1, w-2, h-2, 8, 8);

        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        g2.setColor(txtColor);
        String lbl = "P" + slot.getSlotNumber();
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(lbl, (w - fm.stringWidth(lbl)) / 2, 14);

        if (occ) {
            g2.setColor(new Color(200, 60, 50, 210));
            g2.fillRoundRect(w/2-14, 22, 28, 16, 5, 5);
            g2.fillRoundRect(w/2-9,  17, 18, 11, 4, 4);
            g2.setColor(new Color(40, 40, 40));
            g2.fillOval(w/2-12, 34, 7, 6);
            g2.fillOval(w/2+5,  34, 7, 6);
            g2.setColor(new Color(160, 210, 240, 180));
            g2.fillRoundRect(w/2-6, 18, 12, 7, 3, 3);
            if (slot.getTicket() != null) {
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 8));
                g2.setColor(new Color(80, 20, 20));
                String vn = slot.getTicket().getVehicleNumber();
                if (vn.length() > 9) vn = vn.substring(0, 9);
                FontMetrics fm2 = g2.getFontMetrics();
                g2.drawString(vn, (w - fm2.stringWidth(vn)) / 2, h - 4);
            }
        } else {
            g2.setFont(new Font("Segoe UI", Font.BOLD, 18));
            g2.setColor(new Color(39, 174, 96, 130));
            FontMetrics fm2 = g2.getFontMetrics();
            g2.drawString("P", (w - fm2.stringWidth("P")) / 2, h - 12);
        }
        g2.dispose();
    }
}
