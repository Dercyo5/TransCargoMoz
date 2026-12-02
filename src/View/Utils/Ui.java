package View.Utils;

import View.Rotas;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Blocos de interface reutilizados pelos ecrãs (cabeçalhos, cartões, campos, avisos...).
public final class Ui {
    private Ui() { }

    private static final Color AVISO_TEXTO = new Color(0x3C7F68);

    // ------------------- estrutura

    public static Component espaco(int altura) {
        JComponent f = (JComponent) Box.createVerticalStrut(altura);
        f.setAlignmentX(Component.LEFT_ALIGNMENT);
        return f;
    }

    public static void empilhar(JPanel painel, int espacoAntes, JComponent c) {
        if (espacoAntes > 0) {
            painel.add(espaco(espacoAntes));
        }
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        painel.add(c);
    }

    public static JPanel pilha(int espaco, JComponent... filhos) {
        JPanel p = Tema.caixa(BoxLayout.Y_AXIS);
        for (int i = 0; i < filhos.length; i++){
            empilhar(p, i == 0 ? 0 : espaco, filhos[i]);
        }
        return p;
    }

    public static PainelArredondado cartao() {
        PainelArredondado c = new PainelArredondado(12, Tema.BRANCO, Tema.BORDA);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBorder(Tema.margem(20, 22, 20, 22));
        return c;
    }

    public static JComponent linha() {
        JPanel l = new JPanel();
        l.setBackground(Tema.BORDA);
        l.setPreferredSize(new Dimension(10, 1));
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return l;
    }

    private static final class ColunaFixa extends JPanel {
        private final int largura;

        ColunaFixa(int largura, JComponent conteudo) {
            super(new BorderLayout());
            this.largura = largura;
            setOpaque(false);
            add(conteudo, BorderLayout.NORTH);
        }

        @Override public Dimension getPreferredSize() { 
            return new Dimension(largura, super.getPreferredSize().height); 
        }
    }

    // Coluna principal à esquerda e coluna lateral de largura fixa à direita.
    public static JComponent duasColunas(JComponent esquerda, JComponent direita) {
        JPanel p = Tema.transparente(new BorderLayout(16, 0));
        JPanel e = Tema.transparente(new BorderLayout());
        e.add(esquerda, BorderLayout.NORTH);
        p.add(e, BorderLayout.CENTER);
        p.add(new ColunaFixa(310, direita), BorderLayout.EAST);
        return p;
    }

    public static JComponent grelha(int colunas, int espaco, JComponent... filhos) {
        JPanel p = Tema.transparente(new GridLayout(0, colunas, espaco, 8));
        for (JComponent c : filhos){
            p.add(c);
        }
        return p;
    }

    // ---------------------- cabeçalhos

    public static JComponent cabecalho(String titulo, String subtitulo, JComponent... acoes) {
        JPanel p = Tema.transparente(new BorderLayout());
        JPanel esq = Tema.caixa(BoxLayout.Y_AXIS);
        empilhar(esq, 0, Tema.texto(titulo, 26, Font.BOLD, Tema.TEXTO));
        empilhar(esq, 4, Tema.texto(subtitulo, 12.5f, Font.PLAIN, Tema.SUAVE));
        p.add(esq, BorderLayout.WEST);
        if (acoes.length > 0) {
            JPanel dir = Tema.transparente(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            for (JComponent a : acoes){
                dir.add(a);
            }
            JPanel envolve = Tema.transparente(new BorderLayout());
            envolve.setBorder(Tema.margem(4, 0, 0, 0));
            envolve.add(dir, BorderLayout.NORTH);
            p.add(envolve, BorderLayout.EAST);
        }
        return p;
    }

    public static JComponent tituloSecao(String titulo, String pilula, JComponent... acoes) {
        JPanel p = Tema.transparente(new BorderLayout());
        JPanel esq = Tema.transparente(new FlowLayout(FlowLayout.LEFT, 10, 0));
        esq.add(Tema.texto(titulo, 15, Font.BOLD, Tema.TEXTO));
        if (pilula != null){
            esq.add(pilula(pilula));
        }
        p.add(esq, BorderLayout.WEST);
        if (acoes.length > 0) {
            JPanel dir = Tema.transparente(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            for (JComponent a : acoes){
                dir.add(a);
            }
            p.add(dir, BorderLayout.EAST);
        }
        return p;
    }

    // ------------------------------------------------------------------ listagens

    public static JComponent estatisticas(String[]... dados) {
        JPanel g = Tema.transparente(new GridLayout(1, dados.length, 16, 0));
        for (String[] d : dados) {
            PainelArredondado c = new PainelArredondado(10, Tema.BRANCO, Tema.BORDA);
            c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
            c.setBorder(Tema.margem(16, 18, 16, 18));
            empilhar(c, 0, Tema.texto(d[0], 11.5f, Font.PLAIN, Tema.SUAVE));
            empilhar(c, 6, Tema.texto(d[1], 26, Font.BOLD, Tema.TEXTO));
            empilhar(c, 6, Tema.texto(d[2], 11, Font.PLAIN, Tema.SUAVE));
            g.add(c);
        }
        return g;
    }

    public static JComponent filtros(String placeholder, CampoSelecao... selecoes) {
        JPanel p = Tema.transparente(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        p.add(new CampoTexto(placeholder).icone(new Icone(Icone.Tipo.PESQUISA, 14, Tema.SUAVE)), gc);
        gc.weightx = 0;
        gc.insets = new Insets(0, 12, 0, 0);
        for (CampoSelecao s : selecoes){
            p.add(s.largura(160), gc);
        }
        return p;
    }

    public static JComponent separadores(int ativo, String... nomes) {
        JPanel p = Tema.transparente(new FlowLayout(FlowLayout.LEFT, 8, 0));
        for (int i = 0; i < nomes.length; i++) {
            boolean a = i == ativo;
            PainelArredondado t = new PainelArredondado(8, a ? Tema.VERDE_CLARO : Tema.BRANCO, a ? null : Tema.BORDA);
            t.setLayout(new BorderLayout());
            t.setBorder(Tema.margem(6, 12, 6, 12));
            t.add(Tema.texto(nomes[i], 11.5f, a ? Font.BOLD : Font.PLAIN, a ? Tema.VERDE_TEXTO : Tema.SUAVE));
            p.add(t);
        }
        return p;
    }

    // -----------------formulários

    public static JComponent campo(String rotulo, JComponent campo, String ajuda) {
        JPanel p = Tema.caixa(BoxLayout.Y_AXIS);
        empilhar(p, 0, Tema.texto(rotulo, 12, Font.BOLD, Tema.TEXTO));
        empilhar(p, 6, campo);
        if (ajuda != null){
            empilhar(p, 6, Tema.texto(ajuda, 10.5f, Font.PLAIN, Tema.SUAVE));
        }
        return p;
    }

    public static JComponent linha2(JComponent a, JComponent b) {
        JPanel p = Tema.transparente(new GridLayout(1, 2, 16, 0));
        p.add(a);
        p.add(b);
        return p;
    }

    // Cartão de formulário já com título e descrição; os campos são acrescentados com {@link #empilhar}.
    public static PainelArredondado cartaoForm(String titulo, String descricao) {
        PainelArredondado c = cartao();
        empilhar(c, 0, Tema.texto(titulo, 15, Font.BOLD, Tema.TEXTO));
        empilhar(c, 4, Tema.texto(descricao, 11.5f, Font.PLAIN, Tema.SUAVE));
        c.add(espaco(18));
        return c;
    }

    // Rodapé clássico: Cancelar e Guardar apenas navegam.
    public static void rodapeForm(JPanel cartao, String textoGuardar, String rotaCancelar) {
        rodapeForm(cartao, textoGuardar, rotaCancelar, null);
    }

    /**
     * Rodapé com acção de guardar.
     * @param aoGuardar se não for null, é executado no botão Guardar (em vez de navegar).
     */
    public static void rodapeForm(JPanel cartao, String textoGuardar, String rotaCancelar, Runnable aoGuardar) {
        empilhar(cartao, 20, linha());
        cartao.add(espaco(14));
        JPanel r = Tema.transparente(new BorderLayout());
        r.add(Tema.texto("* Campos obrigatórios", 10.5f, Font.PLAIN, Tema.SUAVE), BorderLayout.WEST);
        JPanel bt = Tema.transparente(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bt.add(new Botao("Cancelar", Botao.Estilo.SECUNDARIO).para(rotaCancelar));
        Botao btnGuardar = new Botao(textoGuardar, Botao.Estilo.PRIMARIO, Icone.Tipo.CHECK);
        if (aoGuardar != null) {
            btnGuardar.addActionListener(e -> aoGuardar.run());
        } else {
            btnGuardar.para(rotaCancelar);
        }
        bt.add(btnGuardar);
        r.add(bt, BorderLayout.EAST);
        cartao.add(alinhado(r));
    }
    
    

    private static JComponent alinhado(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    // ------------cartões laterais e dados

    public static JComponent cartaoLateral(String titulo, JComponent... itens) {
        PainelArredondado c = cartao();
        empilhar(c, 0, Tema.texto(titulo, 14, Font.BOLD, Tema.TEXTO));
        for (JComponent i : itens) empilhar(c, 12, i);
        return c;
    }

    public static JComponent rotulado(String rotulo, String valor) {
        JPanel p = Tema.caixa(BoxLayout.Y_AXIS);
        empilhar(p, 0, Tema.texto(rotulo, 10.5f, Font.PLAIN, Tema.SUAVE));
        empilhar(p, 3, Tema.paragrafo("<b>" + valor + "</b>", 240, 12, Tema.TEXTO));
        return p;
    }

    public static JComponent rotuladoLink(String rotulo, String valor, String rota) {
        JPanel p = Tema.caixa(BoxLayout.Y_AXIS);
        empilhar(p, 0, Tema.texto(rotulo, 10.5f, Font.PLAIN, Tema.SUAVE));
        empilhar(p, 3, link(valor, rota, 12));
        return p;
    }

    public static JComponent texto(String t, int largura) {
        return Tema.paragrafo(t, largura, 11.5f, Tema.SUAVE);
    }

    public static JLabel link(String texto, String rota, float tamanho) {
        JLabel l = Tema.texto(texto, tamanho, Font.BOLD, Tema.VERDE_TEXTO);
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (rota != null) l.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { Rotas.ir(rota); }
        });
        return l;
    }

    // Caixa verde de aviso; com largura &gt; 0 o texto quebra linha nessa largura.
    public static JComponent aviso(Icone.Tipo icone, String titulo, String texto, int larguraTexto) {
        PainelArredondado a = new PainelArredondado(8, Tema.VERDE_CLARO, null);
        a.setLayout(new BorderLayout(10, 0));
        a.setBorder(Tema.margem(12, 14, 12, 14));
        JPanel ic = Tema.transparente(new BorderLayout());
        ic.add(new JLabel(new Icone(icone, 14, Tema.VERDE_TEXTO)), BorderLayout.NORTH);
        a.add(ic, BorderLayout.WEST);
        JPanel t = Tema.caixa(BoxLayout.Y_AXIS);
        empilhar(t, 0, Tema.texto(titulo, 11.5f, Font.BOLD, Tema.VERDE_TEXTO));
        empilhar(t, 3, larguraTexto > 0 ? Tema.paragrafo(texto, larguraTexto, 11.5f, AVISO_TEXTO)
                : Tema.texto(texto, 11.5f, Font.PLAIN, AVISO_TEXTO));
        a.add(t, BorderLayout.CENTER);
        return a;
    }

    public static JComponent aviso(Icone.Tipo icone, String titulo, String texto) {
        return aviso(icone, titulo, texto, 0);
    }

    // --------pequenos elementos

    private static final class Pilula extends PainelArredondado {
        Pilula(String t) {
            super(20, Tema.VERDE_CLARO, null);
            setLayout(new BorderLayout());
            setBorder(Tema.margem(3, 9, 3, 9));
            add(Tema.texto(t, 10, Font.BOLD, Tema.VERDE_TEXTO));
        }

        @Override public Dimension getMaximumSize() { 
            return getPreferredSize();
        }
    }

    public static JComponent pilula(String texto) { 
        return new Pilula(texto);
    }

    private static final class Quadro extends PainelArredondado {
        private final int tam;

        Quadro(Icone.Tipo tipo, int tam, Color fundo, Color icone) {
            super(10, fundo, null);
            this.tam = tam;
            setLayout(new GridBagLayout());
            add(new JLabel(new Icone(tipo, tam / 2, icone)));
        }

        @Override public Dimension getPreferredSize() {
            return new Dimension(tam, tam);
        }

        @Override public Dimension getMaximumSize() { 
            return getPreferredSize(); 
        }
    }

    public static JComponent quadroIcone(Icone.Tipo tipo, int tamanho) {
        return new Quadro(tipo, tamanho, Tema.VERDE_CLARO, Tema.VERDE_TEXTO);
    }

    private static final class Barra extends JComponent {
        private final double fracao;

        Barra(double fracao) { this.fracao = fracao; }

        @Override public Dimension getPreferredSize() { 
            return new Dimension(100, 8); 
        }

        @Override public Dimension getMaximumSize() { 
            return new Dimension(Integer.MAX_VALUE, 8);
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(0xE4EBE8));
            g.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            g.setColor(Tema.VERDE);
            g.fillRoundRect(0, 0, (int) (getWidth() * fracao), getHeight(), 8, 8);
            g.dispose();
        }
    }

    public static JComponent barra(double fracao) { 
        return new Barra(fracao); 
    }
}
