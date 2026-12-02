package View.Utils;

import View.Rotas;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

// Menu lateral escuro da área de gestão.
public class BarraLateral extends JPanel {
    private final Map<String, ItemMenu> itens = new LinkedHashMap<>();

    public BarraLateral() {
        setBackground(Tema.BARRA);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setPreferredSize(new Dimension(232, 10));
        setBorder(Tema.margem(22, 14, 16, 14));

        Ui.empilhar(this, 26, seccao("GESTAO OPERACIONAL"));
        adicionar("painel", "Painel operacional", Icone.Tipo.PAINEL);
        adicionar("proprietarios", "Proprietarios", Icone.Tipo.PROPRIETARIOS);
        adicionar("veiculos", "Veiculos", Icone.Tipo.VEICULOS);
        adicionar("clientes", "Clientes", Icone.Tipo.CLIENTES);
        adicionar("carregamentos", "Carregamentos", Icone.Tipo.CARREGAMENTOS);
        Ui.empilhar(this, 18, seccao("A MINHA CONTA"));
        adicionar("perfil", "Meu perfil", Icone.Tipo.UTILIZADOR);
        adicionar("definicoes", "Definicoes", Icone.Tipo.DEFINICOES);
    }

    private void adicionar(String id, String texto, Icone.Tipo icone) {
        ItemMenu i = new ItemMenu(id, texto, icone);
        itens.put(id, i);
        Ui.empilhar(this, 2, i);
    }

    public void definirAtivo(String id) {
        for (Map.Entry<String, ItemMenu> e : itens.entrySet()){
            e.getValue().definirAtivo(e.getKey().equals(id));
        }
    }

    private JComponent logotipo() {
        JPanel p = Tema.transparente(new FlowLayout(FlowLayout.LEFT, 10, 0));
        p.setBorder(Tema.margem(0, 6, 0, 0));
        PainelArredondado q = new PainelArredondado(8, Tema.VERDE, null);
        q.setLayout(new GridBagLayout());
        q.setPreferredSize(new Dimension(30, 30));
        q.add(new JLabel(new Icone(Icone.Tipo.SETA_CIMA_DIR, 16, Color.WHITE)));
        p.add(q);
        JPanel t = Tema.caixa(BoxLayout.Y_AXIS);
        t.add(Tema.texto("TransCarga", 16, Font.BOLD, Color.WHITE));
        t.add(Tema.texto("MOÇAMBIQUE", 7.5f, Font.PLAIN, Tema.SOBRE_ESCURO));
        p.add(t);
        return p;
    }

    private JComponent seccao(String t) {
        JLabel l = Tema.texto(t, 9.5f, Font.BOLD, new Color(0x7F9892));
        l.setBorder(Tema.margem(0, 8, 8, 0));
        return l;
    }

    private JComponent separador() {
        JPanel l = new JPanel();
        l.setBackground(new Color(0x214540));
        l.setPreferredSize(new Dimension(10, 1));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return l;
    }

    // Linha de menu com ícone e texto.
    private static final class ItemMenu extends JComponent {
        private final String id;
        private final String texto;
        private final Icone.Tipo icone;
        private boolean ativo;
        private boolean sobre;

        ItemMenu(String id, String texto, Icone.Tipo icone) {
            this.id = id;
            this.texto = texto;
            this.icone = icone;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseClicked(MouseEvent e) { 
                    if (!"ajuda".equals(id)){
                        Rotas.ir(id);
                    } 
                }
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

        void definirAtivo(boolean a) { 
            ativo = a; 
            repaint(); 
        }

        @Override public Dimension getPreferredSize() { 
            return new Dimension(200, 36); 
        }

        @Override public Dimension getMaximumSize() { 
            return new Dimension(Integer.MAX_VALUE, 36);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (ativo || sobre) {
                g.setColor(ativo ? Tema.BARRA_ATIVO : new Color(0x183832));
                g.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
            }
            Color cor = ativo ? Color.WHITE : Tema.SOBRE_ESCURO;
            new Icone(icone, 16, cor).paintIcon(this, g, 12, (getHeight() - 16) / 2);
            g.setFont(Tema.fonte(ativo ? Font.BOLD : Font.PLAIN, 12.5f));
            g.setColor(cor);
            FontMetrics fm = g.getFontMetrics();
            g.drawString(texto, 38, (getHeight() - fm.getHeight()) / 2 + fm.getAscent());
            g.dispose();
        }
    }
}
