package view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import util.Theme;

/** Tombol datar bersudut membulat dengan efek hover. */
public class RoundedButton extends JButton {

    private final Color normal;
    private final Color hover;
    private boolean sedangHover;
    private boolean aktif;

    public RoundedButton(String teks, Color normal, Color hover, Color teksWarna) {
        super(teks);
        this.normal = normal;
        this.hover = hover;
        setForeground(teksWarna);
        setFont(Theme.FONT_BOLD);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { sedangHover = true; repaint(); }
            @Override public void mouseExited(MouseEvent e) { sedangHover = false; repaint(); }
        });
    }

    /** Tandai tombol sebagai menu yang sedang aktif. */
    public void setAktif(boolean aktif) {
        this.aktif = aktif;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(aktif ? Theme.AMBER : (sedangHover ? hover : normal));
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.dispose();
        super.paintComponent(g);
    }
}
