package View;

import Controller.Servicos;
import Model.Carregamento;
import Model.Cliente;
import Model.Proprietario;
import Model.Veiculo;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Ecrãs de Carregamentos: listagem, novo, detalhe e edição. 
public final class PaginaCarregamentos {
    private PaginaCarregamentos() { }

    // Filtro da alínea k: documento do proprietário (null = todos, alínea j). 
    private static String filtroProprietario = null;

    public static JComponent lista() {
        // Alínea j: todos | alínea k: por proprietário (documento)
        List<Carregamento> lista;
        String tituloFiltro = "Todos os carregamentos";

        if (filtroProprietario != null && !filtroProprietario.isEmpty()) {
            try {
                lista = Servicos.carregamentos.listarDoProprietario(filtroProprietario);
                Proprietario pp = Servicos.proprietarios.pesquisar(filtroProprietario);
                tituloFiltro = "Proprietário: " + (pp != null ? pp.getNome() : filtroProprietario);
            } catch (IllegalArgumentException ex) {
                lista = new ArrayList<>();
                tituloFiltro = "Proprietário não encontrado";
            }
        } else {
            lista = Servicos.carregamentos.listar();
        }

        TabelaDados t = new TabelaDados(
                new String[]{"REGISTO", "ORIGEM", "DESTINO", "CLIENTE", "VEÍCULO", "QUANTIDADE", "ACÇÃO"},
                new double[]{1.0, 1.5, 1.5, 1.6, 1.6, 1.0, 0.9}, 52);

        for (Carregamento g : lista) {
            int id = g.getId();
            Cliente cli = Servicos.clientes.pesquisar(g.getIdCliente());
            String nomeCli = cli != null ? cli.getNome() : String.valueOf(g.getIdCliente());
            String locCli = cli != null ? cli.getLocalizacao() : "";

            t.linha(Celula.link("CRG-" + String.format("%04d", id), () -> {
                        Contexto.idCarregamento = id;
                        Rotas.ir("carregamento-detalhe");
                    }),
                    Celula.duplo(g.getOrigem(), ""),
                    Celula.duplo(g.getDestino(), ""),
                    Celula.duplo(nomeCli, locCli),
                    Celula.duplo(g.getMatricula(), ""),
                    Celula.texto(g.getQuantidade() + " t"),
                    Celula.acao("Ver detalhe", () -> {
                        Contexto.idCarregamento = id;
                        Rotas.ir("carregamento-detalhe");
                    })
            );
        }

        int total = lista.size();
        double qtdTotal = lista.stream().mapToDouble(Carregamento::getQuantidade).sum();
        long clientesDistintos = lista.stream().map(Carregamento::getIdCliente).distinct().count();

        t.rodape(total == 0
                ? "Nenhum carregamento registado"
                : "A mostrar 1–" + total + " de " + total + " carregamentos · " + tituloFiltro, 1);

        // Opções de proprietários para o filtro (alínea k)
        List<Proprietario> props = Servicos.proprietarios.listar();
            // Select de proprietários, já com o valor actual
        List<String> opProp = new ArrayList<>();
        opProp.add("Todos os proprietários");
        String valorProp = "Todos os proprietários";
        for (Proprietario p : Servicos.proprietarios.listar()) {
            String o = p.getDocumento() + " · " + p.getNome();
            opProp.add(o);
            if (p.getDocumento().equals(filtroProprietario)){
                valorProp = o;
            }
        }
        CampoSelecao selProp = new CampoSelecao("Filtrar por proprietário", valorProp,
                opProp.toArray(new String[0]));

        Botao btnFiltrar = new Botao("Aplicar filtro", Botao.Estilo.PRIMARIO);
        btnFiltrar.addActionListener(e -> {
            String v = selProp.getValor();
            filtroProprietario = (v == null || v.startsWith("Todos"))
                    ? null
                    : v.split(" · ")[0].trim();
            Rotas.ir("carregamentos");
        });

        Botao btnLimpar = new Botao("Ver todos", Botao.Estilo.SECUNDARIO);
        btnLimpar.addActionListener(e -> {
            filtroProprietario = null;
            Rotas.ir("carregamentos");
        });


        JPanel barraFiltro = Tema.transparente(new BorderLayout(12, 0));
        JPanel esq = Tema.transparente(new BorderLayout());
        esq.add(selProp, BorderLayout.CENTER);
        barraFiltro.add(esq, BorderLayout.CENTER);
        JPanel dir = Tema.transparente(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        dir.add(btnLimpar);
        dir.add(btnFiltrar);
        barraFiltro.add(dir, BorderLayout.EAST);

        return Ui.pilha(16,
                Ui.cabecalho("Carregamentos", "Consulte a mercadoria, os percursos e as associações de cada carregamento.",
                        new Botao("Novo carregamento", Botao.Estilo.PRIMARIO, Icone.Tipo.MAIS).para("carregamento-novo")),
                Ui.estatisticas(
                        new String[]{"Carregamentos", String.valueOf(total), tituloFiltro},
                        new String[]{"Quantidade total", String.format("%.1f t", qtdTotal), "Mercadoria transportada"},
                        new String[]{"Clientes envolvidos", String.valueOf(clientesDistintos), "Clientes distintos"}),
                Ui.cartaoLateral("Filtro por proprietário (alínea k)",
                        Ui.texto("Seleccione um proprietário para listar apenas os seus carregamentos. "
                                + "\"Ver todos\" mostra a listagem completa (alínea j).", 250),
                        barraFiltro),
                t,
                Ui.aviso(Icone.Tipo.INFO, "Unidades consistentes",
                        "Todas as quantidades são apresentadas em toneladas (t), a mesma unidade utilizada para a capacidade de carga dos veículos."));
    }

    public static JComponent novo() {
        // Clientes
        List<Cliente> clientes = Servicos.clientes.listar();
        List<String> opCli = new ArrayList<>();
        for (Cliente c : clientes) {
            opCli.add(c.getId() + " · " + c.getNome());
        }
        CampoSelecao campoCliente = new CampoSelecao("Pesquisar e seleccionar cliente", null,
                opCli.toArray(new String[0]));

        // Veículos
        List<Veiculo> veiculos = Servicos.veiculos.listar();
        List<String> opVei = new ArrayList<>();
        for (Veiculo v : veiculos) {
            opVei.add(v.getMatricula() + " · " + v.getMarca() + " " + v.getModelo() + " (" + v.getCapacidade() + " t)");
        }
        CampoSelecao campoVeiculo = new CampoSelecao("Pesquisar por matrícula ou modelo...", null,
                opVei.toArray(new String[0]));

        CampoTexto campoQtd = new CampoTexto("Ex.: 12,0").sufixo("t");
        CampoTexto campoOrigem = new CampoTexto("Ex.: Maputo");
        CampoTexto campoDestino = new CampoTexto("Ex.: Matola");
        CampoTexto campoValor = new CampoTexto("Ex.: 15000").sufixo("MZn");

        PainelArredondado a = Ui.cartaoForm("Cliente, veículo e mercadoria", "Seleccione os registos que pretende associar a este carregamento.");
        Ui.empilhar(a, 0, Ui.campo("Cliente *", campoCliente, null));
        Ui.empilhar(a, 16, Ui.campo("Veículo *", campoVeiculo,
                "Consulte a lista de veículos e a capacidade antes de seleccionar."));
        Ui.empilhar(a, 16, Ui.campo("Quantidade de mercadoria *", campoQtd,
                "Valor superior a zero e compatível com a capacidade do veículo."));
        Ui.empilhar(a, 16, Ui.campo("Valor cobrado *", campoValor, "Valor em Meticais (MZn)."));

        PainelArredondado b = Ui.cartaoForm("Origem e destino", "Indique a localidade de origem e de destino.");
        Ui.empilhar(b, 0, Ui.linha2(
                Ui.campo("Origem *", campoOrigem, null),
                Ui.campo("Destino *", campoDestino, null)));

        Ui.rodapeForm(b, "Guardar carregamento", "carregamentos", () -> {
            try {
                String cliSel = campoCliente.getValor();
                if (cliSel == null){
                    throw new IllegalArgumentException("Seleccione o cliente.");
                }
                int idCliente = Integer.parseInt(cliSel.split(" · ")[0].trim());

                String veiSel = campoVeiculo.getValor();
                if (veiSel == null){
                    throw new IllegalArgumentException("Seleccione o veículo.");
                }
                String matricula = veiSel.split(" · ")[0].trim();

                double quantidade = Double.parseDouble(campoQtd.getText().trim().replace(',', '.'));
                double valor = Double.parseDouble(campoValor.getText().trim().replace(',', '.'));

                String origem = campoOrigem.getText().trim();
                String destino = campoDestino.getText().trim();

                Servicos.carregamentos.registar(idCliente, matricula, quantidade,
                        origem, destino, LocalDate.now(), valor);

                JOptionPane.showMessageDialog(null, "Carregamento registado com sucesso.", "Sucesso",
                        JOptionPane.INFORMATION_MESSAGE);
                Rotas.ir("carregamentos");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Quantidade ou valor inválido. Use números (ex.: 12,5).",
                        "Dados inválidos", JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(), "Dados inválidos",
                        JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Erro ao registar: " + ex.getMessage(), "Erro",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel lateral = Ui.pilha(16,
                Ui.cartaoLateral("Resumo do carregamento",
                        Ui.rotulado("Cliente", "Por seleccionar"),
                        Ui.rotulado("Veículo", "Por seleccionar"),
                        Ui.rotulado("Quantidade", "Por preencher · toneladas (t)"),
                        Ui.rotulado("Percurso", "Origem → Destino"),
                        Ui.aviso(Icone.Tipo.CARREGAMENTOS, "Respeite a capacidade",
                                "A quantidade de mercadoria não deve exceder a capacidade do veículo seleccionado.", 210)),
                Ui.cartaoLateral("Antes de registar",
                        Ui.texto("Confirme que o cliente e o veículo já estão registados.", 250),
                        Ui.texto("O proprietário é identificado através do veículo seleccionado.", 250)));

        return Ui.pilha(16,
                Ui.cabecalho("Novo carregamento", "Associe o cliente e o veículo e indique a mercadoria e o percurso.",
                        new Botao("Voltar à listagem", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("carregamentos")),
                Ui.duasColunas(Ui.pilha(16, a, b), lateral));
    }

    public static JComponent editar() {
        // O modelo Carregamento é imutável (campos final). Edição completa não está suportada no controller.
        // Redirecionamos para o detalhe com aviso.
        return Ui.pilha(16,
                Ui.cabecalho("Editar carregamento", "A edição de carregamentos não está disponível nesta versão.",
                        new Botao("Voltar", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("carregamento-detalhe")),
                Ui.aviso(Icone.Tipo.INFO, "Registo imutável",
                        "Os carregamentos são registos históricos e não podem ser alterados após a criação. "
                                + "Se necessário, registe um novo carregamento."));
    }

    private static JComponent extremo(String rotulo, String cidade, String ponto) {
        JPanel p = Tema.caixa(BoxLayout.Y_AXIS);
        JPanel r = Tema.transparente(new FlowLayout(FlowLayout.LEFT, 6, 0));
        r.add(new JLabel(new Icone(Icone.Tipo.PIN, 12, Tema.VERDE_TEXTO)));
        r.add(Tema.texto(rotulo, 9.5f, Font.BOLD, Tema.SUAVE));
        Ui.empilhar(p, 0, r);
        Ui.empilhar(p, 6, Tema.texto(cidade, 22, Font.BOLD, Tema.TEXTO));
        if (ponto != null && !ponto.isEmpty()) {
            Ui.empilhar(p, 2, Tema.texto(ponto, 11, Font.PLAIN, Tema.SUAVE));
        }
        return p;
    }

    public static JComponent detalhe() {
        Integer id = Contexto.idCarregamento;
        Carregamento g = null;
        if (id != null) {
            for (Carregamento c : Servicos.carregamentos.listar()) {
                if (c.getId() == id) { 
                    g = c; 
                    break;
                }
            }
        }

        if (g == null) {
            return Ui.pilha(16,
                    Ui.cabecalho("Carregamento", "Registo não encontrado.",
                            new Botao("Voltar", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("carregamentos")),
                    Ui.aviso(Icone.Tipo.INFO, "Sem registo", "Seleccione um carregamento na listagem."));
        }

        Cliente cli = Servicos.clientes.pesquisar(g.getIdCliente());
        Veiculo vei = Servicos.veiculos.pesquisar(g.getMatricula());
        Proprietario prop = Servicos.proprietarios.pesquisar(g.getDocumentoProprietario());

        String origem = g.getOrigem();
        String destino = g.getDestino();

        PainelArredondado percurso = Ui.cartao();
        Ui.empilhar(percurso, 0, Tema.texto("Origem e destino", 14, Font.BOLD, Tema.TEXTO));
        JPanel linha = Tema.transparente(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.weightx = 1; gc.anchor = GridBagConstraints.WEST;
        linha.add(extremo("ORIGEM", origem, ""), gc);
        gc.weightx = 0; gc.anchor = GridBagConstraints.CENTER; gc.insets = new Insets(0, 16, 0, 16);
        linha.add(Ui.quadroIcone(Icone.Tipo.SETA_DIR, 32), gc);
        gc.weightx = 1; gc.anchor = GridBagConstraints.WEST; gc.insets = new Insets(0, 0, 0, 0);
        linha.add(extremo("DESTINO", destino, ""), gc);
        Ui.empilhar(percurso, 16, linha);

        PainelArredondado qtd = Ui.cartao();
        Ui.empilhar(qtd, 0, Tema.texto("Quantidade de mercadoria", 14, Font.BOLD, Tema.TEXTO));
        Ui.empilhar(qtd, 10, Tema.texto(g.getQuantidade() + " t", 28, Font.BOLD, Tema.TEXTO));
        if (vei != null) {
            double frac = g.getQuantidade() / vei.getCapacidade();
            boolean ok = frac <= 1.0;
            Ui.empilhar(qtd, 8, Ui.pilula(ok ? "Dentro da capacidade" : "Acima da capacidade"));
            Ui.empilhar(qtd, 8, Ui.texto("Veículo " + vei.getMatricula() + " com " + vei.getCapacidade()
                    + " t de capacidade neste carregamento.", 250));
        }
        Ui.empilhar(qtd, 10, Tema.texto("Valor: " + g.getValor() + " MZn", 13, Font.BOLD, Tema.TEXTO));
        Ui.empilhar(qtd, 4, Tema.texto("Data: " + g.getData(), 12, Font.PLAIN, Tema.SUAVE));

        PainelArredondado cliCard = Ui.cartao();
        Ui.empilhar(cliCard, 0, Tema.texto("Cliente", 14, Font.BOLD, Tema.TEXTO));
        if (cli != null) {
            Ui.empilhar(cliCard, 12, Ui.grelha(2, 16,
                    Ui.rotulado("Nome", cli.getNome()),
                    Ui.rotulado("Contacto", cli.getContacto()),
                    Ui.rotulado("Localização", cli.getLocalizacao()),
                    Ui.rotulado("Referência", "CLI-" + String.format("%03d", cli.getId()))));
            Ui.empilhar(cliCard, 14, new Botao("Ver cliente", Botao.Estilo.SECUNDARIO, Icone.Tipo.CLIENTES) {
                {
                    addActionListener(e -> {
                        Contexto.idCliente = cli.getId();
                        Rotas.ir("cliente-detalhe");
                    });
                }
            });
        } else {
            Ui.empilhar(cliCard, 12, Tema.texto("Cliente #" + g.getIdCliente(), 12, Font.PLAIN, Tema.SUAVE));
        }

        PainelArredondado veiCard = Ui.cartao();
        Ui.empilhar(veiCard, 0, Tema.texto("Veículo e proprietário", 14, Font.BOLD, Tema.TEXTO));
        if (vei != null) {
            Ui.empilhar(veiCard, 12, Ui.grelha(2, 16,
                    Ui.rotulado("Matrícula", vei.getMatricula()),
                    Ui.rotulado("Tipo / capacidade", vei.getTipo() + " · " + vei.getCapacidade() + " t"),
                    Ui.rotulado("Marca e modelo", vei.getMarca() + " " + vei.getModelo()),
                    Ui.rotulado("Proprietário", prop != null ? prop.getNome() : g.getDocumentoProprietario())));
            Ui.empilhar(veiCard, 14, new Botao("Ver veículo", Botao.Estilo.SECUNDARIO, Icone.Tipo.VEICULOS) {
                {
                    addActionListener(e -> {
                        Contexto.matriculaVeiculo = vei.getMatricula();
                        Rotas.ir("veiculo-detalhe");
                    });
                }
            });
        } else {
            Ui.empilhar(veiCard, 12, Tema.texto(g.getMatricula(), 12, Font.PLAIN, Tema.SUAVE));
        }

        return Ui.pilha(16,
                Ui.cabecalho("Carregamento CRG-" + String.format("%04d", g.getId()),
                        "Consulte o percurso, a mercadoria e os registos associados.",
                        new Botao("Voltar", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("carregamentos")),
                Ui.duasColunas(percurso, qtd),
                Ui.grelha(2, 16, cliCard, veiCard),
                Ui.aviso(Icone.Tipo.LINK, "Informação do carregamento",
                        "Este registo associa um cliente a um veículo. O proprietário é identificado através do veículo associado."));
    }
}