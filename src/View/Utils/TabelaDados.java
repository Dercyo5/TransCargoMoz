package View.Utils;

import javax.swing.*;
import javax.swing.border.MatteBorder;
import java.awt.*;

// Tabela desenhada com painéis: cabeçalho, linhas e rodapé com paginação.
public class TabelaDados extends PainelArredondado {
    private final double[] pesos;
    private final int alturaLinha;
    private final JPanel corpo = new JPanel();

    public TabelaDados(String[] cabecalhos, double[] pesos, int alturaLinha) {
        super(10, Tema.BRANCO, Tema.BORDA);
        this.pesos = pesos;
        this.alturaLinha = alturaLinha;
        setLayout(new BorderLayout());

        JPanel cab = new JPanel(new LinhasColunas(pesos, 16, 8));
        cab.setBackground(Tema.SUPERFICIE);
        cab.setBorder(new MatteBorder(0, 0, 1, 0, Tema.BORDA));
        cab.setPreferredSize(new Dimension(100, 34));
        for (String c : cabecalhos){
            cab.add(Tema.texto(c, 9.5f, Font.BOLD, Tema.SUAVE));
        }
        add(cab, BorderLayout.NORTH);

        corpo.setOpaque(false);
        corpo.setLayout(new BoxLayout(corpo, BoxLayout.Y_AXIS));
        add(corpo, BorderLayout.CENTER);
    }

    public TabelaDados linha(JComponent... celulas) {
        JPanel r = new JPanel(new LinhasColunas(pesos, 16, 8));
        r.setOpaque(false);
        r.setBorder(new MatteBorder(0, 0, 1, 0, Tema.BORDA));
        r.setPreferredSize(new Dimension(100, alturaLinha));
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, alturaLinha));
        for (JComponent c : celulas){
            r.add(c);
        }
        corpo.add(r);
        return this;
    }

    public TabelaDados rodape(String texto, int totalPaginas) {
        JPanel base = Tema.transparente(new BorderLayout());
        base.setBorder(Tema.margem(12, 16, 12, 16));
        base.add(Tema.texto(texto, 10.5f, Font.PLAIN, Tema.SUAVE), BorderLayout.WEST);

        JPanel pag = Tema.transparente(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pag.add(new JLabel(new Icone(Icone.Tipo.SETA_ESQ, 12, Tema.SUAVE)));
        PainelArredondado atual = new PainelArredondado(6, Color.WHITE, Tema.VERDE);
        atual.setLayout(new GridBagLayout());
        atual.setPreferredSize(new Dimension(22, 22));
        atual.add(Tema.texto("1", 10.5f, Font.BOLD, Tema.VERDE_TEXTO));
        pag.add(atual);
        pag.add(new JLabel(new Icone(Icone.Tipo.SETA_DIR, 12, Tema.SUAVE)));
        pag.add(Tema.texto("de " + totalPaginas, 10.5f, Font.PLAIN, Tema.SUAVE));
        base.add(pag, BorderLayout.EAST);

        add(base, BorderLayout.SOUTH);
        return this;
    }
    
    public void limparLinhas() {
        corpo.removeAll();
        revalidate();
        repaint();
    }
    
}
