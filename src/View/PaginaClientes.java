package View;

import Controller.Servicos;
import Model.Cliente;
import Model.Carregamento;
import View.Utils.PainelArredondado;
import View.Utils.Ui;
import View.Utils.Celula;
import View.Utils.TabelaDados;
import View.Utils.CampoSelecao;
import View.Utils.Tema;
import View.Utils.Botao;
import View.Utils.CampoTexto;
import View.Utils.Icone;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

// Ecrãs de Clientes: listagem, novo, detalhe e edição. 
public final class PaginaClientes {
    private PaginaClientes() { }

    public static JComponent lista() {
        List<Cliente> lista = Servicos.clientes.listar();

        TabelaDados t = new TabelaDados(
                new String[]{"CLIENTE", "CONTACTO", "LOCALIZAÇÃO", "CARREGAMENTOS", "ACÇÃO"},
                new double[]{2.2, 1.6, 2.4, 1.2, 0.9}, 52);

        for (Cliente c : lista) {
            int id = c.getId();
            long nCargas = Servicos.carregamentos.listar().stream()
                    .filter(g -> g.getIdCliente() == id).count();

            t.linha(
                    Celula.linkDuplo(c.getNome(), "CLI-" + String.format("%03d", id), () -> {
                        Contexto.idCliente = id;
                        Rotas.ir("cliente-detalhe");
                    }),
                    Celula.texto(c.getContacto()),
                    Celula.duplo(c.getLocalizacao(), ""),
                    Celula.texto(nCargas == 0 ? "—" : String.valueOf(nCargas)),
                    Celula.acao("Ver detalhe", () -> {
                        Contexto.idCliente = id;
                        Rotas.ir("cliente-detalhe");
                    })
            );
        }

        int total = lista.size();
        t.rodape(total == 0
                ? "Nenhum cliente registado"
                : "A mostrar 1–" + total + " de " + total + " clientes", 1);

        return Ui.pilha(16,
                Ui.cabecalho("Clientes", "Gerencie os contactos e as localizações dos clientes da TransCarga.",
                        new Botao("Novo cliente", Botao.Estilo.PRIMARIO, Icone.Tipo.MAIS).para("cliente-novo")),
                Ui.estatisticas(
                        new String[]{"Clientes registados", String.valueOf(total), "Total na base de dados"},
                        new String[]{"Com carregamentos", contarComCargas(), "Clientes com pelo menos um carregamento"},
                        new String[]{"Mercadoria registada", totalQuantidade() + " t", "Quantidade total nos carregamentos"}),
                Ui.filtros("Pesquisar por nome, contacto ou localização...",
                        new CampoSelecao("Todas as localizações", "Todas as localizações", "Todas as localizações",
                                "Maputo", "Matola", "Beira", "Nampula")),
                t,
                Ui.aviso(Icone.Tipo.INFO, "O cliente em cada carregamento",
                        "Cada carregamento identifica o cliente, o veículo, a quantidade de mercadoria, a origem e o destino."));
    }

    private static String contarComCargas() {
        int n = 0;
        for (Cliente c : Servicos.clientes.listar()) {
            boolean tem = Servicos.carregamentos.listar().stream()
                    .anyMatch(g -> g.getIdCliente() == c.getId());
            if (tem){ 
                n++;
            }
        }
        return String.valueOf(n);
    }

    private static String totalQuantidade() {
        double t = 0;
        for (Carregamento g : Servicos.carregamentos.listar()) t += g.getQuantidade();
        return String.format("%.1f", t);
    }

    public static JComponent novo() {
        CampoTexto campoNome = new CampoTexto("Ex.: Comercial Baía");
        CampoTexto campoContacto = new CampoTexto("+258 84 000 0000");
        CampoTexto campoCidade = new CampoTexto("Ex.: Maputo");
        CampoTexto campoEndereco = new CampoTexto("Ex.: Av. 25 de Setembro, Baía, Maputo");

        PainelArredondado f = Ui.cartaoForm("Dados do cliente", "Preencha os campos abaixo para fazer o registo. Todos são obrigatórios.");
        Ui.empilhar(f, 0, Ui.campo("Nome do cliente *", campoNome, null));
        Ui.empilhar(f, 16, Ui.campo("Contacto *", campoContacto, "Número de contacto principal do cliente"));
        Ui.empilhar(f, 16, Ui.campo("Cidade / localidade *", campoCidade, null));
        Ui.empilhar(f, 16, Ui.campo("Localização / endereço *", campoEndereco,
                "Indique a rua, o bairro ou uma referência da localidade"));
        Ui.empilhar(f, 14, Tema.texto("Antes de guardar, confirme se o cliente já existe na listagem.", 10.5f, Font.PLAIN, Tema.SUAVE));

        Ui.rodapeForm(f, "Guardar cliente", "clientes", () -> {
            try {
                // Modelo actual: localizacao é um único campo
                String localizacao = campoCidade.getText().trim();
                String endereco = campoEndereco.getText().trim();
                if (!endereco.isEmpty()) {
                    localizacao = localizacao + (localizacao.isEmpty() ? "" : ", ") + endereco;
                }

                Servicos.clientes.cadastrar(
                        campoNome.getText().trim(),
                        campoContacto.getText().trim(),
                        localizacao
                );
                JOptionPane.showMessageDialog(null, "Cliente registado com sucesso.", "Sucesso",
                        JOptionPane.INFORMATION_MESSAGE);
                Rotas.ir("clientes");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(), "Dados inválidos",
                        JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Erro ao registar: " + ex.getMessage(), "Erro",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel lateral = Ui.pilha(16,
                Ui.cartaoLateral("Dados claros, entregas organizadas",
                        Ui.rotulado("Nome", "Utilize o nome completo ou a denominação comercial do cliente."),
                        Ui.rotulado("Contacto", "Indique um número válido com o indicativo +258."),
                        Ui.rotulado("Localização", "Indique cidade, bairro ou uma referência do destino.")),
                Ui.aviso(Icone.Tipo.PIN, "Localização do cliente",
                        "A localização identifica o cliente. A origem e o destino de cada carregamento são preenchidos no respectivo registo.", 220));

        return Ui.pilha(16,
                Ui.cabecalho("Novo cliente", "Registe os dados do cliente para o associar aos seus carregamentos.",
                        new Botao("Voltar à listagem", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("clientes")),
                Ui.duasColunas(f, lateral));
    }

    public static JComponent editar() {
        Integer id = Contexto.idCliente;
        Cliente c = id == null ? null : Servicos.clientes.pesquisar(id);

        if (c == null) {
            return Ui.pilha(16,
                    Ui.cabecalho("Editar cliente", "Registo não encontrado.",
                            new Botao("Voltar", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("clientes")),
                    Ui.aviso(Icone.Tipo.INFO, "Sem registo", "Seleccione um cliente na listagem."));
        }

        CampoTexto campoNome = new CampoTexto("").valor(c.getNome());
        CampoTexto campoContacto = new CampoTexto("").valor(c.getContacto());
        CampoTexto campoLocalizacao = new CampoTexto("").valor(c.getLocalizacao());

        PainelArredondado f = Ui.cartaoForm("Dados do cliente", "Confira os campos abaixo antes de guardar. Todos são obrigatórios.");
        Ui.empilhar(f, 0, Ui.campo("Nome do cliente *", campoNome, null));
        Ui.empilhar(f, 16, Ui.campo("Contacto *", campoContacto, "Número de contacto principal do cliente"));
        Ui.empilhar(f, 16, Ui.campo("Localização / endereço *", campoLocalizacao,
                "Indique a rua, o bairro ou uma referência da localidade"));

        Ui.rodapeForm(f, "Guardar alterações", "cliente-detalhe", () -> {
            try {
                Servicos.clientes.actualizar(c.getId(),
                        campoNome.getText().trim(),
                        campoContacto.getText().trim(),
                        campoLocalizacao.getText().trim());
                JOptionPane.showMessageDialog(null, "Dados actualizados com sucesso.", "Sucesso",
                        JOptionPane.INFORMATION_MESSAGE);
                Rotas.ir("cliente-detalhe");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(), "Dados inválidos",
                        JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Erro ao actualizar: " + ex.getMessage(), "Erro",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel lateral = Ui.pilha(16,
                Ui.cartaoLateral("Registo em edição",
                        Ui.rotulado("Referência", "CLI-" + String.format("%03d", c.getId())),
                        Ui.rotulado("Cliente", c.getNome())),
                Ui.aviso(Icone.Tipo.LINK, "Carregamentos preservados",
                        "A actualização do contacto e da localização não altera o registo dos carregamentos associados.", 220));

        return Ui.pilha(16,
                Ui.cabecalho("Editar cliente", "Actualize os dados de contacto e a localização de " + c.getNome() + ".",
                        new Botao("Voltar ao detalhe", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("cliente-detalhe")),
                Ui.duasColunas(f, lateral));
    }

    public static JComponent detalhe() {
        Integer id = Contexto.idCliente;
        Cliente c = id == null ? null : Servicos.clientes.pesquisar(id);

        if (c == null) {
            return Ui.pilha(16,
                    Ui.cabecalho("Cliente", "Registo não encontrado.",
                            new Botao("Voltar", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("clientes")),
                    Ui.aviso(Icone.Tipo.INFO, "Sem registo", "Seleccione um cliente na listagem."));
        }

        PainelArredondado dados = Ui.cartao();
        Ui.empilhar(dados, 0, Tema.texto("Dados do cliente", 14, Font.BOLD, Tema.TEXTO));
        Ui.empilhar(dados, 14, Ui.grelha(3, 16,
                Ui.rotulado("Nome", c.getNome()),
                Ui.rotulado("Contacto", c.getContacto()),
                Ui.rotulado("Localização", c.getLocalizacao())));

        List<Carregamento> cargas = Servicos.carregamentos.listar().stream()
                .filter(g -> g.getIdCliente() == c.getId())
                .collect(Collectors.toList());

        TabelaDados t = new TabelaDados(
                new String[]{"REGISTO", "ORIGEM", "DESTINO", "CLIENTE", "VEÍCULO", "QUANTIDADE", "ACÇÃO"},
                new double[]{1.0, 1.5, 1.5, 1.5, 1.6, 1.0, 0.9}, 52);

        double totalQtd = 0;
        for (Carregamento g : cargas) {
            totalQtd += g.getQuantidade();
            int gid = g.getId();
            t.linha(
                    Celula.link("CRG-" + String.format("%04d", gid), () -> {
                        Contexto.idCarregamento = gid;
                        Rotas.ir("carregamento-detalhe");
                    }),
                    Celula.duplo(g.getOrigem(), ""),
                    Celula.duplo(g.getDestino(), ""),
                    Celula.duplo(c.getNome(), c.getLocalizacao()),
                    Celula.duplo(g.getMatricula(), ""),
                    Celula.texto(g.getQuantidade() + " t"),
                    Celula.acao("Ver detalhe", () -> {
                        Contexto.idCarregamento = gid;
                        Rotas.ir("carregamento-detalhe");
                    })
            );
        }
        t.rodape(cargas.isEmpty()
                ? "Nenhum carregamento associado"
                : cargas.size() + " carregamento(s) associado(s) a este cliente", 1);

        Botao btnRemover = new Botao("Remover cliente", Botao.Estilo.SECUNDARIO);
        final int idRemover = c.getId();
        final String nomeRemover = c.getNome();
        final int nCargas = cargas.size();
        btnRemover.addActionListener(e -> {
            if (nCargas > 0) {
                JOptionPane.showMessageDialog(null,
                        "Este cliente tem " + nCargas + " carregamento(s) associado(s).\n"
                                + "Remova ou reassocie os carregamentos antes de eliminar o cliente.",
                        "Não é possível remover",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            int conf = JOptionPane.showConfirmDialog(null,
                    "Tem a certeza de que pretende remover o cliente \"" + nomeRemover + "\"?",
                    "Confirmar remoção",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (conf != JOptionPane.YES_OPTION) return;
            try {
                boolean ok = Servicos.clientes.remover(idRemover);
                if (ok) {
                    JOptionPane.showMessageDialog(null, "Cliente removido com sucesso.", "Sucesso",
                            JOptionPane.INFORMATION_MESSAGE);
                    Contexto.idCliente = null;
                    Rotas.ir("clientes");
                } else {
                    JOptionPane.showMessageDialog(null, "Não foi possível remover o cliente.", "Erro",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Erro ao remover: " + ex.getMessage(), "Erro",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        return Ui.pilha(16,
                Ui.cabecalho(c.getNome(), "CLI-" + String.format("%03d", c.getId()) + " · Dados do cliente e carregamentos associados.",
                        new Botao("Voltar", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("clientes"),
                        btnRemover,
                        new Botao("Editar cliente", Botao.Estilo.PRIMARIO, Icone.Tipo.EDITAR).para("cliente-editar")),
                dados,
                Ui.estatisticas(
                        new String[]{"Carregamentos associados", String.valueOf(cargas.size()), "Registos deste cliente"},
                        new String[]{"Quantidade de mercadoria", String.format("%.1f t", totalQtd), "Total em carregamentos deste cliente"},
                        new String[]{"Contacto", c.getContacto(), "Principal"}),
                Ui.tituloSecao("Carregamentos associados", cargas.size() + " registo(s)",
                        new Botao("Novo carregamento", Botao.Estilo.SECUNDARIO, Icone.Tipo.MAIS).para("carregamento-novo")),
                t,
                Ui.aviso(Icone.Tipo.PIN, "Contacto e localização",
                        "Mantenha os dados do cliente actualizados para facilitar a organização dos carregamentos."));
    }
}