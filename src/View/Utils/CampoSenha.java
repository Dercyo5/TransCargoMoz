package View.Utils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Campo de palavra-passe com o ícone de olho para mostrar/ocultar.
public class CampoSenha extends JPasswordField {
    private final String placeholder;
    private boolean visivel;

    public CampoSenha(String placeholder) {
        this.placeholder = placeholder;
        setOpaque(false);
        setFont(Tema.fonte(Font.PLAIN, 12.5f));
        setForeground(Tema.TEXTO);
        setCaretColor(Tema.TEXTO);
        setBorder(new EmptyBorder(0, 12, 0, 40));
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { repaint(); }
            @Override public void focusLost(FocusEvent e) { repaint(); }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                if (e.getX() > getWidth() - 38) {
                    visivel = !visivel;
                    setEchoChar(visivel ? (char) 0 : '\u2022');
                    repaint();
                }
            }
        });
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
        CampoTexto.pintarFundo(g, this, false, hasFocus());
        g.dispose();
        super.paintComponent(g0);
        Graphics2D g2 = (Graphics2D) g0.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        CampoTexto.pintarExtras(g2, this, getPassword().length == 0 ? placeholder : null, null, null);
        new Icone(visivel ? Icone.Tipo.OLHO : Icone.Tipo.OLHO_RISCADO, 16, Tema.SUAVE)
                .paintIcon(this, g2, getWidth() - 28, (getHeight() - 16) / 2);
        g2.dispose();
    }
}
