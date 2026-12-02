package View.Utils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

// Campo de texto com cantos arredondados, texto de ajuda (placeholder), ícone e sufixo opcionais.
public class CampoTexto extends JTextField {
    private final String placeholder;
    private Icon iconeEsq;
    private String sufixo;
    private boolean suave;

    public CampoTexto(String placeholder) {
        this.placeholder = placeholder;
        setOpaque(false);
        setFont(Tema.fonte(Font.PLAIN, 12.5f));
        setForeground(Tema.TEXTO);
        setCaretColor(Tema.TEXTO);
        setSelectionColor(new Color(0xBFE3D4));
        setSelectedTextColor(Tema.TEXTO);
        atualizarMargens();
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
    }

    public CampoTexto valor(String v) { 
        setText(v); 
        return this; 
    }

    public CampoTexto icone(Icon i) { 
        iconeEsq = i; 
        atualizarMargens(); 
        return this; 
    }

    public CampoTexto sufixo(String s) { 
        sufixo = s; 
        atualizarMargens(); 
        return this; 
    }

    public CampoTexto suave() { 
        suave = true; 
        return this; 
    }

    private void atualizarMargens() {
        setBorder(new EmptyBorder(0, iconeEsq == null ? 12 : 34, 0, sufixo == null ? 12 : 34));
    }

    @Override public Dimension getPreferredSize() { 
        return new Dimension(200, 36); 
    }

    @Override public Dimension getMinimumSize() {
        return new Dimension(60, 36); 
    }

    @Override public Dimension getMaximumSize() { 
        return new Dimension(Integer.MAX_VALUE, 36); 
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        pintarFundo(g, this, suave, hasFocus());
        g.dispose();
        super.paintComponent(g0);
        Graphics2D g2 = (Graphics2D) g0.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        pintarExtras(g2, this, getText().isEmpty() ? placeholder : null, iconeEsq, sufixo);
        g2.dispose();
    }

    static void pintarFundo(Graphics2D g, JComponent c, boolean suave, boolean foco) {
        g.setColor(suave ? Tema.SUPERFICIE : Color.WHITE);
        g.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
        g.setColor(foco ? Tema.VERDE : Tema.BORDA);
        g.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
    }

    static void pintarExtras(Graphics2D g, JTextComponent c, String ph, Icon icone, String sufixo) {
        g.setFont(c.getFont());
        FontMetrics fm = g.getFontMetrics();
        int base = (c.getHeight() - fm.getHeight()) / 2 + fm.getAscent();
        if (ph != null) {
            g.setColor(Tema.PLACEHOLDER);
            g.drawString(ph, c.getInsets().left, base);
        }
        if (icone != null){ 
            icone.paintIcon(c, g, 12, (c.getHeight() - icone.getIconHeight()) / 2);
        }
        
        if (sufixo != null) {
            g.setColor(Tema.SUAVE);
            g.drawString(sufixo, c.getWidth() - 12 - fm.stringWidth(sufixo), base);
        }
    }
}
