package View.Utils;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Lista pendente (select) desenhada à medida, com menu ao clicar.
public class CampoSelecao extends JComponent {
    private final String placeholder;
    private final String[] opcoes;
    private String valor;
    private int largura = -1;
    private java.util.function.Consumer<String> aoMudar; 

    public CampoSelecao(String placeholder, String valor, String... opcoes) {
        this.placeholder = placeholder;
        this.valor = valor;
        this.opcoes = opcoes;
        setFont(Tema.fonte(Font.PLAIN, 12.5f));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { abrirMenu(); }
        });
    }

    public CampoSelecao largura(int px) { 
        largura = px; return this; 
    }
    
    // Chamado quando o utilizador escolhe uma opção diferente.
    public CampoSelecao aoMudar(java.util.function.Consumer<String> cb) { 
        this.aoMudar = cb;
        return this;
    }

    private void abrirMenu() {
        if (opcoes.length == 0) return;
        JPopupMenu menu = new JPopupMenu();
        menu.setBackground(Color.WHITE);
        menu.setBorder(BorderFactory.createLineBorder(Tema.BORDA));
        for (String o : opcoes) {
            JMenuItem item = new JMenuItem(o);
            item.setFont(getFont());
            item.setBackground(Color.WHITE);
            item.setForeground(Tema.TEXTO);
            item.setBorder(Tema.margem(6, 12, 6, 24));
            item.addActionListener(e -> { 
                boolean mudou = !o.equals(valor);
                valor = o; 
                repaint();
            if(mudou && aoMudar != null)
                aoMudar.accept(o);
            });
            menu.add(item);
        }
        menu.show(this, 0, getHeight() + 2);
    }

    @Override public Dimension getPreferredSize() { 
        return new Dimension(largura > 0 ? largura : 200, 36); 
    }

    @Override public Dimension getMinimumSize() { 
        return new Dimension(largura > 0 ? largura : 60, 36);
    }

    @Override public Dimension getMaximumSize() { 
        return new Dimension(largura > 0 ? largura : Integer.MAX_VALUE, 36);
    }

    @Override
    protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        CampoTexto.pintarFundo(g, this, false, false);
        g.setFont(getFont());
        FontMetrics fm = g.getFontMetrics();
        g.setColor(valor != null ? Tema.TEXTO : Tema.PLACEHOLDER);
        g.drawString(valor != null ? valor : placeholder, 12, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
        new Icone(Icone.Tipo.CHEVRON, 14, Tema.SUAVE).paintIcon(this, g, getWidth() - 26, (getHeight() - 14) / 2);
        g.dispose();
    }
    
    public String getValor() {
        return valor;
    }
}
