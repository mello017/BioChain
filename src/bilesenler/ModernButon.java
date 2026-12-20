package bilesenler;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// Standart gri buton yerine modern renkli buton bileşeni
public class ModernButon extends JButton {
    private Color butonRengi;

    public ModernButon(String yazi, Color butonRengi) {
        super(yazi);
        this.butonRengi = butonRengi;
        setForeground(Color.WHITE);
        setFont(Tema.KALIN_FONT);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (getModel().isPressed()) {
            g2.setColor(butonRengi.darker());
        } else {
            g2.setColor(butonRengi);
        }
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.dispose();
        super.paintComponent(g);
    }
}