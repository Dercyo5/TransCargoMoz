package View.Utils;

import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;

// Envolve o conteúdo de cada ecrã: aviso de demonstração, margens, rodapé e barra de deslocação.
public final class Pagina {
    private Pagina() { }

    private static final class Rolavel extends JPanel implements Scrollable {
        @Override public Dimension getPreferredScrollableViewportSize() { 
            return getPreferredSize(); 
        }

        @Override public int getScrollableUnitIncrement(Rectangle r, int o, int d) { 
            return 16; 
        }

        @Override public int getScrollableBlockIncrement(Rectangle r, int o, int d) { 
            return 80; 
        }

        @Override public boolean getScrollableTracksViewportWidth() { 
            return true; 
        }

        @Override public boolean getScrollableTracksViewportHeight() { 
            return false; 
        }
    }

    public static JComponent envolver(JComponent conteudo) {
        Rolavel raiz = new Rolavel();
        raiz.setLayout(new BoxLayout(raiz, BoxLayout.Y_AXIS));
        raiz.setBackground(Tema.FUNDO);
        raiz.setBorder(Tema.margem(20, 32, 20, 32));
        Ui.empilhar(raiz, 22, conteudo);
        
        JScrollPane sp = new JScrollPane(raiz, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.getViewport().setBackground(Tema.FUNDO);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getVerticalScrollBar().setPreferredSize(new Dimension(10, 10));
        sp.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() { 
                thumbColor = new Color(0xC9D3CF); 
                trackColor = Tema.FUNDO; 
            }

            @Override protected JButton createDecreaseButton(int o) { 
                return zero(); 
            }

            @Override protected JButton createIncreaseButton(int o) { 
                return zero(); 
            }

            private JButton zero() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }

            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(thumbColor);
                g2.fillRoundRect(r.x + 2, r.y, r.width - 4, r.height, 6, 6);
                g2.dispose();
            }

            @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(trackColor);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
        });
        return sp;
    }
}
