package bilesenler;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

// Özet bilgi kartları için yuvarlak köşeli özel panel
public class YuvarlakPanel extends JPanel {
    private int koseYaricapi;

    public YuvarlakPanel(int koseYaricapi, Color arkaPlan) {
        this.koseYaricapi = koseYaricapi;
        setBackground(arkaPlan);
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), koseYaricapi, koseYaricapi);
        g2.dispose();
        super.paintComponent(g);
    }
}