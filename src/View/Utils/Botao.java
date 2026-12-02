package View.Utils;

import View.Rotas;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Botão arredondado com três estilos: primário (verde), secundário (branco) e texto.
public class Botao extends JButton {
    public enum Estilo { PRIMARIO, SECUNDARIO, TEXTO }

    private final Estilo estilo;
    private boolean sobre;
    private boolean largo;

    public Botao(String texto, Estilo estilo, Icone.Tipo icone) {
        super(texto);
        this.estilo = estilo;
        Color cor = estilo == Estilo.PRIMARIO ? Color.WHITE : (estilo == Estilo.TEXTO ? Tema.VERDE_TEXTO : Tema.TEXTO);
        setForeground(cor);
        setFont(Tema.fonte(estilo == Estilo.SECUNDARIO ? Font.PLAIN : Font.BOLD, 12.5f));
        if (icone != null){
            setIcon(new Icone(icone, 14, cor));
        }
        setIconTextGap(8);
        setBorder(Tema.margem(0, 16, 0, 16));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { 
                sobre = true; 
                repaint();
            }
            @Override public void mouseExited(MouseEvent e) { 
                sobre = false; 
                repaint(); 
            }
        });
    }

    public Botao(String texto, Estilo estilo) { 
        this(texto, estilo, null);
    }

    // Faz o botão ocupar toda a largura disponível. 
    public Botao largo() { 
        largo = true; return this;
    }

    // Liga o botão a uma rota de navegação. 
    public Botao para(String rota) {
        addActionListener(e -> Rotas.ir(rota));
        return this;
    }

    @Override public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        return new Dimension(d.width, 36);
    }

    @Override public Dimension getMaximumSize() {
        return largo ? new Dimension(Integer.MAX_VALUE, 40) : getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth() - 1, h = getHeight() - 1;
        if (estilo == Estilo.PRIMARIO) {
            g.setColor(sobre ? Tema.VERDE_HOVER : Tema.VERDE);
            g.fillRoundRect(0, 0, w, h, 8, 8);
        } else if (estilo == Estilo.SECUNDARIO) {
            g.setColor(sobre ? Tema.SUPERFICIE : Color.WHITE);
            g.fillRoundRect(0, 0, w, h, 8, 8);
            g.setColor(Tema.BORDA);
            g.drawRoundRect(0, 0, w, h, 8, 8);
        }
        g.dispose();
        super.paintComponent(g0);
    }
}
