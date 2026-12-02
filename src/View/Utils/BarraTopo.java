package View.Utils;

import javax.swing.*;
import java.awt.*;

//Barra superior: caminho de navegação, pesquisa, notificações e utilizador. 
public class BarraTopo extends JPanel {
    private final JLabel caminho = Tema.texto("", 11.5f, Font.BOLD, Tema.TEXTO);

    public BarraTopo() {
        setBackground(Color.WHITE);
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(10, 58));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.BORDA), Tema.margem(0, 32, 0, 32)));

        JPanel esq = Tema.transparente(new FlowLayout(FlowLayout.LEFT, 0, 20));
        esq.add(Tema.texto("Area de gestao", 11.5f, Font.PLAIN, Tema.SUAVE));
        esq.add(Box.createHorizontalStrut(8));
        esq.add(Tema.texto("\u203a", 13, Font.PLAIN, Tema.SUAVE));
        esq.add(Box.createHorizontalStrut(8));
        esq.add(caminho);
        add(esq, BorderLayout.WEST);

        JPanel dir = Tema.caixa(BoxLayout.X_AXIS);
        CampoTexto pesquisa = new CampoTexto("Pesquisar na plataforma...")
                .icone(new Icone(Icone.Tipo.PESQUISA, 14, Tema.SUAVE)).suave();
        pesquisa.setPreferredSize(new Dimension(270, 34));
        pesquisa.setMaximumSize(new Dimension(270, 34));
        dir.add(pesquisa);
        dir.add(Box.createHorizontalStrut(18));
        dir.add(Box.createHorizontalStrut(16));
        JPanel div = new JPanel();
        div.setBackground(Tema.BORDA);
        div.setPreferredSize(new Dimension(1, 24));
        div.setMaximumSize(new Dimension(1, 24));
        dir.add(div);
        dir.add(Box.createHorizontalStrut(16));
        dir.add(avatar());
        dir.add(Box.createHorizontalStrut(8));
        JPanel nome = Tema.caixa(BoxLayout.Y_AXIS);
        nome.add(Tema.texto("Operacoes", 11.5f, Font.BOLD, Tema.TEXTO));
        nome.add(Tema.texto("Administrador", 9.5f, Font.PLAIN, Tema.SUAVE));
        dir.add(nome);
        dir.add(Box.createHorizontalStrut(10));
        dir.add(new JLabel(new Icone(Icone.Tipo.CHEVRON, 12, Tema.SUAVE)));
        add(dir, BorderLayout.EAST);
    }

    private JComponent avatar() {
        PainelArredondado a = new PainelArredondado(40, Tema.VERDE_CLARO, null) {
            @Override public Dimension getMaximumSize() { 
                return new Dimension(30, 30);
            }
        };
        a.setLayout(new GridBagLayout());
        a.setPreferredSize(new Dimension(30, 30));
        a.add(Tema.texto(" ", 10, Font.BOLD, Tema.VERDE_TEXTO));
        return a;
    }

    public void definirCaminho(String texto) {
        caminho.setText(texto);
        caminho.setPreferredSize(new Dimension(caminho.getFontMetrics(caminho.getFont()).stringWidth(texto) + 6, 20));
        revalidate();
        repaint();
    }
}
