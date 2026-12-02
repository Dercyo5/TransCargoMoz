package View.Utils;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// Texto com quebra automática de linha numa largura fixa (desenhado com Java2D, sem HTML).
public class TextoQuebra extends JComponent {
    private final String texto;
    private final int largura;
    private final Font fonte;
    private final List<String> linhas = new ArrayList<>();
    private final int alturaLinha;

    public TextoQuebra(String texto, int largura, Font fonte, Color cor) {
        this.texto = texto;
        this.largura = largura;
        this.fonte = fonte;
        setForeground(cor);
        setFont(fonte);
        FontMetrics fm = getFontMetrics(fonte);
        alturaLinha = Math.round(fm.getHeight() * 1.22f);
        double folga = 0.9; // margem de segurança entre medir e desenhar
        for (String paragrafo : texto.split("\n")) {
            StringBuilder atual = new StringBuilder();
            for (String palavra : paragrafo.split(" ")) {
                String teste = atual.length() == 0 ? palavra : atual + " " + palavra;
                if (atual.length() > 0 && fm.stringWidth(teste) > largura * folga) {
                    linhas.add(atual.toString());
                    atual = new StringBuilder(palavra);
                } else {
                    atual = new StringBuilder(teste);
                }
            }
            linhas.add(atual.toString());
        }
    }

    @Override public Dimension getPreferredSize() { 
        return new Dimension(largura, linhas.size() * alturaLinha); 
    }

    @Override public Dimension getMinimumSize() { 
        return getPreferredSize(); 
    }

    @Override public Dimension getMaximumSize() { 
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setFont(fonte);
        g.setColor(getForeground());
        FontMetrics fm = g.getFontMetrics();
        int y = (alturaLinha - fm.getHeight()) / 2 + fm.getAscent();
        for (String l : linhas) {
            g.drawString(l, 0, y);
            y += alturaLinha;
        }
        g.dispose();
    }
}
