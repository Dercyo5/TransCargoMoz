package View;

import View.Utils.PainelArredondado;
import View.Utils.Ui;
import View.Utils.Tema;
import View.Utils.Botao;
import View.Utils.CampoTexto;
import View.Utils.CampoSenha;
import View.Utils.Icone;
import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;

// Ecrãs de autenticação: login, recuperar palavra-passe e definir nova palavra-passe. 
public class TelaLogin extends JPanel {
    private static final String[] ROTAS = {"login", "recuperar", "nova-senha"};
    private static final int LARGURA_FORM = 367;

    private final CardLayout cartas = new CardLayout();
    private final JPanel formularios = new JPanel(cartas);

    public TelaLogin() {
        setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;
        gc.weightx = 0.445;
        add(ladoMarca(), gc);
        gc.weightx = 0.555;
        add(ladoFormulario(), gc);

        formularios.setOpaque(false);
        formularios.add(centrar(formLogin()), "login");
        formularios.add(centrar(formRecuperar()), "recuperar");
        formularios.add(centrar(formNovaSenha()), "nova-senha");
    }

    public boolean temEcra(String rota) {
        for (String r : ROTAS){
            if (r.equals(rota)){
                return true;
            }
        }
        return false;
    }

    public void mostrar(String rota) { 
        cartas.show(formularios, rota);
    }

    // -------- lado esquerdo (marca)

    private JComponent ladoMarca() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Tema.VERDE_ESCURO);
        p.setBorder(Tema.margem(40, 46, 32, 46));
        p.setPreferredSize(new Dimension(445, 100));

        JPanel logo = Tema.transparente(new FlowLayout(FlowLayout.LEFT, 10, 0));
        PainelArredondado q = new PainelArredondado(8, Tema.VERDE, null);
        q.setLayout(new GridBagLayout());
        q.setPreferredSize(new Dimension(30, 30));
        logo.add(q);
        JPanel nome = Tema.caixa(BoxLayout.Y_AXIS);
        nome.add(Tema.texto("TransCarga", 16, Font.BOLD, Color.WHITE));
        nome.add(Tema.texto("MOÇAMBIQUE", 7.5f, Font.PLAIN, Tema.SOBRE_ESCURO));
        logo.add(nome);
        p.add(logo, BorderLayout.NORTH);

        JLabel titulo = new JLabel("<html>A sua operação,<br>num só lugar.</html>");
        titulo.setFont(Tema.fonte(Font.BOLD, 34));
        titulo.setForeground(Color.WHITE);

        JPanel bloco = Tema.caixa(BoxLayout.Y_AXIS);
        Ui.empilhar(bloco, 14, titulo);
        Ui.empilhar(bloco, 16, Tema.paragrafo("Ligue proprietários, veículos e clientes. Organize cada carregamento "
                + "com clareza.", 340, 12.5f, Tema.SOBRE_ESCURO));
        Ui.empilhar(bloco, 26, new Imagem());
        JPanel legenda = Tema.transparente(new FlowLayout(FlowLayout.LEFT, 8, 0));
        legenda.setBorder(Tema.margem(0, -8, 0, 0));
        Ui.empilhar(bloco, 14, legenda);

        JPanel centro = Tema.transparente(new GridBagLayout());
        centro.add(bloco);
        p.add(centro, BorderLayout.CENTER);
        return p;
    }

    private static final class Imagem extends JComponent {
        private final BufferedImage img = carregar();

        private static BufferedImage carregar() {
            try {
                URL u = TelaLogin.class.getResource("/recursos/porto.png");
                if (u != null) return ImageIO.read(u);
                File f = new File("recursos/porto.png");
                if (f.exists()) return ImageIO.read(f);
            } catch (IOException e) {
                // sem imagem: usa-se o gradiente
            }
            return null;
        }

        @Override public Dimension getPreferredSize() { 
            return new Dimension(340, 190);
        }

        @Override public Dimension getMaximumSize() { 
            return getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g0) {
            Graphics2D g = (Graphics2D) g0.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.clip(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 14, 14));
            if (img != null) {
                double s = Math.max(getWidth() / (double) img.getWidth(), getHeight() / (double) img.getHeight());
                int w = (int) Math.ceil(img.getWidth() * s), h = (int) Math.ceil(img.getHeight() * s);
                g.drawImage(img, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, null);
            } else {
                g.setPaint(new GradientPaint(0, 0, new Color(0x2A5E52), 0, getHeight(), new Color(0x0E2523)));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
            g.dispose();
        }
    }

    // --------lado direito (formulários)

    private JComponent ladoFormulario() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setPreferredSize(new Dimension(555, 100));

        p.add(formularios, BorderLayout.CENTER);

        JPanel rodape = Tema.transparente(new BorderLayout());
        rodape.setBorder(Tema.margem(0, 46, 26, 46));
        p.add(rodape, BorderLayout.SOUTH);
        return p;
    }

    private static JPanel centrar(JComponent form) {
        JPanel p = Tema.transparente(new GridBagLayout());
        p.add(form);
        return p;
    }

    private static JPanel coluna() {
        JPanel p = new JPanel() {
            @Override public Dimension getPreferredSize() { 
                return new Dimension(LARGURA_FORM, super.getPreferredSize().height);
            }

            @Override public Dimension getMaximumSize() { 
                return getPreferredSize();
            }
        };
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setOpaque(false);
        return p;
    }

    private static JLabel centrado(String texto, float tam, int estilo, Color cor) {
        JLabel l = Tema.texto(texto, tam, estilo, cor);
        l.setHorizontalAlignment(SwingConstants.CENTER);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        return l;
    }

    private static JComponent caixaInfo(String titulo, String... paragrafos) {
        PainelArredondado c = new PainelArredondado(8, Tema.SUPERFICIE, null);
        c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
        c.setBorder(Tema.margem(14, 16, 14, 16));
        Ui.empilhar(c, 0, Tema.texto(titulo, 11.5f, Font.BOLD, Tema.TEXTO));
        for (String t : paragrafos){
            Ui.empilhar(c, 6, Tema.paragrafo(t, 320, 11, Tema.SUAVE));
        }
        return c;
    }

    private static JComponent nota(String texto) {
        return Tema.texto(texto, 10, Font.PLAIN, Tema.SUAVE);
    }

    private JComponent formLogin() {
        JPanel c = coluna();
        Ui.empilhar(c, 0, Ui.quadroIcone(Icone.Tipo.ENTRAR, 36));
        Ui.empilhar(c, 16, Tema.texto("Bem-vindo de volta", 22, Font.BOLD, Tema.TEXTO));
        Ui.empilhar(c, 6, Tema.paragrafo("Entre na sua conta para gerir a operação da TransCarga Moçambique.", 360, 12, Tema.SUAVE));
        Ui.empilhar(c, 22, Ui.campo("E-mail", new CampoTexto("nome@transcarga.co.mz"), null));
        Ui.empilhar(c, 14, Ui.campo("Palavra-passe", new CampoSenha("Introduza a sua palavra-passe"), null));

        JCheckBox manter = new JCheckBox("Manter sessão iniciada");
        manter.setOpaque(false);
        manter.setFont(Tema.fonte(Font.PLAIN, 11.5f));
        manter.setForeground(Tema.SUAVE);
        manter.setFocusPainted(false);
        manter.setIcon(caixaMarcar(false));
        manter.setSelectedIcon(caixaMarcar(true));
        JPanel linha = Tema.transparente(new BorderLayout());
        linha.add(manter, BorderLayout.WEST);
        linha.add(Ui.link("Esqueceu a palavra-passe?", "recuperar", 11), BorderLayout.EAST);
        Ui.empilhar(c, 12, linha);

        Ui.empilhar(c, 14, new Botao("Entrar na plataforma", Botao.Estilo.PRIMARIO, Icone.Tipo.SETA_DIR).largo().para("entrar"));
        Ui.empilhar(c, 20, caixaInfo("Acesso reservado à equipa",
                "Ainda não tem conta? Contacte o administrador da TransCarga para solicitar acesso."));
        return c;
    }

    private JComponent formRecuperar() {
        JPanel c = coluna();
        Ui.empilhar(c, 0, Ui.quadroIcone(Icone.Tipo.CHAVE, 36));
        Ui.empilhar(c, 16, Tema.texto("Recuperar palavra-passe", 22, Font.BOLD, Tema.TEXTO));
        Ui.empilhar(c, 6, Tema.paragrafo("Indique o e-mail associado à sua conta para solicitar as instruções de recuperação.", 360, 12, Tema.SUAVE));
        Ui.empilhar(c, 22, Ui.campo("E-mail da conta", new CampoTexto("nome@transcarga.co.mz"),
                "Utilize o mesmo e-mail com que acede à plataforma."));
        Ui.empilhar(c, 14, new Botao("Enviar instruções", Botao.Estilo.PRIMARIO, Icone.Tipo.EMAIL).largo());
        Ui.empilhar(c, 20, caixaInfo("Verifique a sua caixa de entrada",
                "Se o e-mail estiver associado a uma conta, receberá as instruções. Consulte também a pasta de spam.",
                "Já não tem acesso ao e-mail? Contacte o administrador."));
        Ui.empilhar(c, 18, voltar());
        return c;
    }

    private JComponent formNovaSenha() {
        JPanel c = coluna();
        Ui.empilhar(c, 0, Ui.quadroIcone(Icone.Tipo.CADEADO, 36));
        Ui.empilhar(c, 16, Tema.texto("Defina uma nova palavra-passe", 22, Font.BOLD, Tema.TEXTO));
        Ui.empilhar(c, 6, Tema.paragrafo("Escolha uma palavra-passe forte e diferente da anterior para proteger a sua conta.", 360, 12, Tema.SUAVE));
        Ui.empilhar(c, 22, Ui.campo("Nova palavra-passe", new CampoSenha("Introduza a nova palavra-passe"), null));
        Ui.empilhar(c, 14, Ui.campo("Confirmar palavra-passe", new CampoSenha("Repita a nova palavra-passe"), null));
        Ui.empilhar(c, 16, Tema.texto("Para uma palavra-passe segura:", 11, Font.BOLD, Tema.TEXTO));
        for (String r : new String[]{"Utilize pelo menos 8 caracteres.", "Combine letras maiúsculas e minúsculas.",
                "Inclua números e símbolos."}) {
            JPanel l = Tema.transparente(new FlowLayout(FlowLayout.LEFT, 8, 0));
            l.setBorder(Tema.margem(0, -8, 0, 0));
            l.add(new JLabel(new Icone(Icone.Tipo.CHECK_CIRCULO, 13, Tema.SUAVE)));
            l.add(Tema.texto(r, 11, Font.PLAIN, Tema.SUAVE));
            Ui.empilhar(c, 6, l);
        }
        Ui.empilhar(c, 18, new Botao("Guardar nova palavra-passe", Botao.Estilo.PRIMARIO).largo().para("login"));
        Ui.empilhar(c, 18, voltar());
        return c;
    }

    private JComponent voltar() {
        JPanel p = Tema.transparente(new FlowLayout(FlowLayout.CENTER, 6, 0));
        p.add(new JLabel(new Icone(Icone.Tipo.SETA_ESQ, 12, Tema.VERDE_TEXTO)));
        p.add(Ui.link("Voltar ao login", "login", 11.5f));
        return p;
    }

    private static Icon caixaMarcar(boolean marcada) {
        return new Icon() {
            @Override public int getIconWidth() { return 16; }

            @Override public int getIconHeight() { return 16; }

            @Override public void paintIcon(Component c, Graphics g0, int x, int y) {
                Graphics2D g = (Graphics2D) g0.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g.setColor(marcada ? Tema.VERDE : Color.WHITE);
                g.fillRoundRect(x, y, 14, 14, 4, 4);
                g.setColor(marcada ? Tema.VERDE : new Color(0xC9D3CF));
                g.drawRoundRect(x, y, 14, 14, 4, 4);
                if (marcada){
                    new Icone(Icone.Tipo.CHECK, 12, Color.WHITE).paintIcon(c, g, x + 1, y + 1);
                }
                g.dispose();
            }
        };
    }
}
