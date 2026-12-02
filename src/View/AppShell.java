package View;

import View.Utils.Pagina;
import View.Utils.BarraTopo;
import View.Utils.BarraLateral;
import View.Utils.Tema;
import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 *
 * @author Dercio C Custodio
 */

// Estrutura da área de gestão: menu lateral, barra superior e o ecrã actual. 
public class AppShell extends JPanel {
    
    private static final class Entrada {
        final String caminho;
        final String menu;
        final Supplier<JComponent> fabrica;
        boolean criada;

        Entrada(String caminho, String menu, Supplier<JComponent> fabrica) {
            this.caminho = caminho;
            this.menu = menu;
            this.fabrica = fabrica;
        }
    }

    private final BarraLateral lateral = new BarraLateral();
    private final BarraTopo topo = new BarraTopo();
    private final CardLayout cartas = new CardLayout();
    private final JPanel centro = new JPanel(cartas);
    private final Map<String, Entrada> paginas = new HashMap<>();

    public AppShell() {
        setLayout(new BorderLayout());
        centro.setBackground(Tema.FUNDO);
        JPanel direita = new JPanel(new BorderLayout());
        direita.add(topo, BorderLayout.NORTH);
        direita.add(centro, BorderLayout.CENTER);
        add(lateral, BorderLayout.WEST);
        add(direita, BorderLayout.CENTER);

        registar("painel", "Painel operacional", "painel", PaginaConta::painel);

        registar("proprietarios", "Proprietários", "proprietarios", PaginaProprietarios::lista);
        registar("proprietario-novo", "Proprietários / Novo", "proprietarios", PaginaProprietarios::novo);
        registar("proprietario-detalhe", "Proprietários / PROP-001", "proprietarios", PaginaProprietarios::detalhe);
        registar("proprietario-editar", "Proprietários / PROP-001 / Editar", "proprietarios", PaginaProprietarios::editar);

        registar("veiculos", "Veículos", "veiculos", PaginaVeiculos::lista);
        registar("veiculo-novo", "Veículos / Novo", "veiculos", PaginaVeiculos::novo);
        registar("veiculo-detalhe", "Veículos / AAA-247-MC", "veiculos", PaginaVeiculos::detalhe);
        registar("veiculo-editar", "Veículos / AAA-247-MC / Editar", "veiculos", PaginaVeiculos::editar);

        registar("clientes", "Clientes", "clientes", PaginaClientes::lista);
        registar("cliente-novo", "Clientes / Novo", "clientes", PaginaClientes::novo);
        registar("cliente-detalhe", "Clientes / CLI-001", "clientes", PaginaClientes::detalhe);
        registar("cliente-editar", "Clientes / CLI-001 / Editar", "clientes", PaginaClientes::editar);

        registar("carregamentos", "Carregamentos", "carregamentos", PaginaCarregamentos::lista);
        registar("carregamento-novo", "Carregamentos / Novo", "carregamentos", PaginaCarregamentos::novo);
        registar("carregamento-detalhe", "Carregamentos / CRG-0006", "carregamentos", PaginaCarregamentos::detalhe);
        registar("carregamento-editar", "Carregamentos / CRG-0006 / Editar", "carregamentos", PaginaCarregamentos::editar);

        registar("perfil", "Meu perfil", "perfil", PaginaConta::perfil);
        registar("definicoes", "Conta / Definições e segurança", "definicoes", PaginaConta::definicoes);
    }

    private void registar(String id, String caminho, String menu, Supplier<JComponent> fabrica) {
        paginas.put(id, new Entrada(caminho, menu, fabrica));
    }

    public boolean temPagina(String id) { return paginas.containsKey(id); }

    public void mostrar(String id) {
        Entrada e = paginas.get(id);
        // Recria sempre o conteúdo para reflectir dados actualizados dos controllers
        if (e.criada) {
            for (Component c : centro.getComponents()) {
                if (id.equals(c.getName())) {
                    centro.remove(c);
                    break;
                }
            }
        }
        JComponent pagina = Pagina.envolver(e.fabrica.get());
        pagina.setName(id);
        centro.add(pagina, id);
        e.criada = true;
        cartas.show(centro, id);
        topo.definirCaminho(e.caminho);
        lateral.definirAtivo(e.menu);
        centro.revalidate();
        centro.repaint();
    }
}
