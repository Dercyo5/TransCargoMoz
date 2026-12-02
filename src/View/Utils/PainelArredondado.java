package View.Utils;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

// Painel com cantos arredondados, fundo e contorno opcional.
public class PainelArredondado extends JPanel {
    private final int raio;
    private final Color contorno;

    public PainelArredondado(int raio, Color fundo, Color contorno) {
        this.raio = raio;
        this.contorno = contorno;
        setOpaque(false);
        setBackground(fundo);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(getBackground());
        g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, raio, raio);
        g.dispose();
    }

    @Override
    protected void paintChildren(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.clip(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), raio, raio));
        super.paintChildren(g);
        g.dispose();
    }

    @Override
    public void paint(Graphics g0) {
        super.paint(g0);
        if (contorno != null) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(contorno);
            g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, raio, raio);
            g.dispose();
        }
    }
}
