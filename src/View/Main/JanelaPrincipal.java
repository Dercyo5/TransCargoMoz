package View.Main;

import View.AppShell;
import View.Rotas;
import View.TelaLogin;
import javax.swing.*;
import java.awt.*;

public class JanelaPrincipal extends JFrame {
    private final CardLayout raiz = new CardLayout();
    private final JPanel conteudo = new JPanel(raiz);
    private final TelaLogin login = new TelaLogin();
    private final AppShell app = new AppShell();

    private static final String[][] MENU = {
        {"Autenticação", null},
        {"Login", "login"}, {"Recuperar palavra-passe", "recuperar"}, {"Nova palavra-passe", "nova-senha"},
        {"Proprietários", null},
        {"Listagem", "proprietarios"}, {"Novo", "proprietario-novo"}, {"Detalhe", "proprietario-detalhe"}, {"Editar", "proprietario-editar"},
        {"Veículos", null},
        {"Listagem", "veiculos"}, {"Novo", "veiculo-novo"}, {"Detalhe", "veiculo-detalhe"}, {"Editar", "veiculo-editar"},
        {"Clientes", null},
        {"Listagem", "clientes"}, {"Novo", "cliente-novo"}, {"Detalhe", "cliente-detalhe"}, {"Editar", "cliente-editar"},
        {"Carregamentos", null},
        {"Listagem", "carregamentos"}, {"Novo", "carregamento-novo"}, {"Detalhe", "carregamento-detalhe"}, {"Editar", "carregamento-editar"},
        {"Conta", null},
        {"Meu perfil", "perfil"}, {"Definições e segurança", "definicoes"},
    };

    public JanelaPrincipal() {
        super("TransCarga Moçambique");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        conteudo.add(login, "auth");
        conteudo.add(app, "app");
        setContentPane(conteudo);
        setJMenuBar(criarMenu());
        Rotas.definir(this::navegar);
        setMinimumSize(new Dimension(1100, 720));
        setSize(1360, 860);
        setLocationRelativeTo(null);
        navegar("login");
    }

    private void navegar(String rota) {
        if ("entrar".equals(rota)){
            rota = "proprietarios";
        }
        if (login.temEcra(rota)) {
            login.mostrar(rota);
            raiz.show(conteudo, "auth");
        } else if (app.temPagina(rota)) {
            app.mostrar(rota);
            raiz.show(conteudo, "app");
        }
    }

    // Menu "Ecrãs": atalho para rever qualquer um dos ecrãs desenhados. 
    private JMenuBar criarMenu() {
        JMenuBar barra = new JMenuBar();
        for (String[] m : MENU) {
            if (m[1] == null) {
                JMenuItem t = new JMenuItem(m[0]);
                t.setEnabled(false);
            } else {
                JMenuItem i = new JMenuItem("   " + m[0]);
                String rota = m[1];
                i.addActionListener(e -> navegar(rota));
            }
        }
        return barra;
    }

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> new JanelaPrincipal().setVisible(true));
    }
}
