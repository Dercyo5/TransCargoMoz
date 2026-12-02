package View.Utils;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Arrays;
import java.util.List;

// Cores, tipos de letra e pequenas fábricas de componentes.
public final class Tema {
    private Tema() { }

    public static final Color VERDE_ESCURO = new Color(0x112A28);
    public static final Color BARRA = new Color(0x12302C);
    public static final Color BARRA_ATIVO = new Color(0x1F4A41);
    public static final Color BARRA_CARTAO = new Color(0x1A3E38);
    public static final Color VERDE = new Color(0x17745A);
    public static final Color VERDE_HOVER = new Color(0x125E49);
    public static final Color VERDE_CLARO = new Color(0xE7F3EE);
    public static final Color VERDE_TEXTO = new Color(0x1B6B50);
    public static final Color FUNDO = new Color(0xF6F8F7);
    public static final Color BRANCO = Color.WHITE;
    public static final Color BORDA = new Color(0xE1E7E4);
    public static final Color TEXTO = new Color(0x14221F);
    public static final Color SUAVE = new Color(0x6B7B77);
    public static final Color PLACEHOLDER = new Color(0x9AA6A3);
    public static final Color SUPERFICIE = new Color(0xF4F6F5);
    public static final Color SOBRE_ESCURO = new Color(0xA9BDB8);

    private static final String FAMILIA = escolherFamilia();

    private static String escolherFamilia() {
        List<String> nomes = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        for (String f : new String[]{"Inter", "Segoe UI", "Helvetica Neue", "Arial"}) {
            if (nomes.contains(f)) return f;
        }
        return Font.SANS_SERIF;
    }

    public static Font fonte(int estilo, float tamanho) {
        return new Font(FAMILIA, Font.PLAIN, 12).deriveFont(estilo, tamanho);
    }

    public static JLabel texto(String t, float tamanho, int estilo, Color cor) {
        JLabel l = new JLabel(t);
        l.setFont(fonte(estilo, tamanho));
        l.setForeground(cor);
        return l;
    }

    // Texto com quebra de linha numa largura fixa (em pixéis). Aceita "<b>" no início e "<br>" para nova linha. 
    public static JComponent paragrafo(String t, int largura, float tamanho, Color cor) {
        boolean negrito = t.startsWith("<b>");
        String limpo = t.replace("<b>", "").replace("</b>", "").replace("<br>", "\n");
        return new TextoQuebra(limpo, largura, fonte(negrito ? Font.BOLD : Font.PLAIN, tamanho), cor);
    }

    public static JPanel caixa(int eixo) {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, eixo));
        p.setOpaque(false);
        return p;
    }

    public static JPanel transparente(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setOpaque(false);
        return p;
    }

    public static Border margem(int topo, int esq, int base, int dir) {
        return new EmptyBorder(topo, esq, base, dir);
    }
}
