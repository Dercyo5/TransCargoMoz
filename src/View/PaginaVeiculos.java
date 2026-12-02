package View;

import Controller.Servicos;
import Model.Proprietario;
import Model.Veiculo;
import Model.Camiao;
import Model.CarrinhaCarga;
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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

// Ecrãs de Veículos: listagem, novo, detalhe e edição. 
public final class PaginaVeiculos {
    private PaginaVeiculos() { }

//    public static JComponent lista() {
//        List<Veiculo> lista = Servicos.veiculos.listar();
//        lista.sort(Comparator.comparingDouble(Veiculo::getCapacidade));
//        //decrescente
//        //lista.sort(Comparator.comparingDouble(Veiculo::getCapacidade).reversed());
//
//        TabelaDados t = new TabelaDados(
//                new String[]{"MATRÍCULA", "MARCA E MODELO", "TIPO", "PROPRIETÁRIO", "CAPACIDADE", "ACÇÃO"},
//                new double[]{1.3, 2.0, 1.0, 2.2, 1.0, 0.9}, 40);
//
//        for (Veiculo v : lista) {
//            String mat = v.getMatricula();
//            Proprietario prop = Servicos.proprietarios.pesquisar(v.getDocumentoProprietario());
//            String nomeProp = prop != null ? prop.getNome() : v.getDocumentoProprietario();
//
//            t.linha(
//                    Celula.link(mat, () -> {
//                        Contexto.matriculaVeiculo = mat;
//                        Rotas.ir("veiculo-detalhe");
//                    }),
//                    Celula.texto(v.getMarca() + " " + v.getModelo()),
//                    Celula.texto(v.getTipo()),
//                    Celula.texto(nomeProp),
//                    Celula.texto(v.getCapacidade() + " t"),
//                    Celula.acao("Ver detalhe", () -> {
//                        Contexto.matriculaVeiculo = mat;
//                        Rotas.ir("veiculo-detalhe");
//                    })
//            );
//        }
//
//        int total = lista.size();
//        long camioes = lista.stream().filter(v -> v instanceof Camiao).count();
//        long carrinhas = lista.stream().filter(v -> v instanceof CarrinhaCarga).count();
//
//        t.rodape(total == 0
//                ? "Nenhum veículo registado"
//                : "A mostrar 1–" + total + " de " + total + " veículos", 1);
//
//        return Ui.pilha(16,
//                Ui.cabecalho("Veículos", "Consulte a frota de camiões e carrinhas e os respectivos proprietários.",
//                        new Botao("Novo veículo", Botao.Estilo.PRIMARIO, Icone.Tipo.MAIS).para("veiculo-novo")),
//                Ui.estatisticas(
//                        new String[]{"Veículos registados", String.valueOf(total), "Frota total"},
//                        new String[]{"Camiões", String.valueOf(camioes), "Transporte de grandes quantidades"},
//                        new String[]{"Carrinhas de carga", String.valueOf(carrinhas), "Cargas menores e percursos urbanos"}),
//                Ui.filtros("Pesquisar matrícula, marca ou modelo...",
//                        new CampoSelecao(" ", "Todos os proprietários","Todos veiculos", "Carrinha de Carga","Camiao"),
//                        new CampoSelecao("Todas as capacidades", "Todas as capacidades", "Todas as capacidades", "Até 5 t", "5 a 15 t", "Mais de 15 t")),
//                t);
//    }
    // Filtros guardados entre recarregamentos do ecrã
    private static String filtroTipo = "Todos os veículos";
    private static String filtroCapacidade = "Todas as capacidades";

    // true = crescente, false = decrescente
    private static final boolean ORDEM_CRESCENTE = true;

    public static JComponent lista() {
        // 1. Dados
        List<Veiculo> todos = new ArrayList<>(Servicos.veiculos.listar());

        // 2. Filtrar
        List<Veiculo> lista = new ArrayList<>();
        for (Veiculo v : todos) {
            boolean okTipo = filtroTipo.equals("Todos os veículos")
                    || (filtroTipo.equals("Camião") && v instanceof Camiao)
                    || (filtroTipo.equals("Carrinha de carga") && v instanceof CarrinhaCarga);

            double c = v.getCapacidade();
            boolean okCap = filtroCapacidade.equals("Todas as capacidades")
                    || (filtroCapacidade.equals("Até 5 t") && c <= 5)
                    || (filtroCapacidade.equals("5 a 15 t") && c > 5 && c <= 15)
                    || (filtroCapacidade.equals("Mais de 15 t") && c > 15);

            if (okTipo && okCap) 
                lista.add(v);
        }

        // 3. Ordenar por capacidade
        Comparator<Veiculo> porCapacidade = Comparator.comparingDouble(Veiculo::getCapacidade);
        lista.sort(ORDEM_CRESCENTE ? porCapacidade : porCapacidade.reversed());

        // 4. Estatísticas (frota completa) e rodapé (filtrada)
        int total = todos.size();
        long camioes = todos.stream().filter(v -> v instanceof Camiao).count();
        long carrinhas = todos.stream().filter(v -> v instanceof CarrinhaCarga).count();
        int mostrados = lista.size();

        // 5. Tabela
        TabelaDados t = new TabelaDados(
                new String[]{"MATRÍCULA", "MARCA E MODELO", "TIPO", "PROPRIETÁRIO", "CAPACIDADE", "ACÇÃO"},
                new double[]{1.3, 2.0, 1.0, 2.2, 1.0, 0.9}, 40);

        for (Veiculo v : lista) {
            String mat = v.getMatricula();
            Proprietario prop = Servicos.proprietarios.pesquisar(v.getDocumentoProprietario());
            String nomeProp = prop != null ? prop.getNome() : v.getDocumentoProprietario();

            t.linha(
                    Celula.link(mat, () -> {
                        Contexto.matriculaVeiculo = mat;
                        Rotas.ir("veiculo-detalhe");
                    }),
                    Celula.texto(v.getMarca() + " " + v.getModelo()),
                    Celula.texto(v.getTipo()),
                    Celula.texto(nomeProp),
                    Celula.texto(v.getCapacidade() + " t"),
                    Celula.acao("Ver detalhe", () -> {
                        Contexto.matriculaVeiculo = mat;
                        Rotas.ir("veiculo-detalhe");
                    })
            );
        }

        t.rodape(mostrados == 0
                ? "Nenhum veículo encontrado"
                : "A mostrar 1–" + mostrados + " de " + total + " veículos", 1);
        
        CampoSelecao selTipo = new CampoSelecao("Todos os veículos", filtroTipo,
        "Todos os veículos", "Camião", "Carrinha de carga")
        .aoMudar(v -> { filtroTipo = v; Rotas.ir("veiculos"); });

        CampoSelecao selCap = new CampoSelecao("Todas as capacidades", filtroCapacidade,
            "Todas as capacidades", "Até 5 t", "5 a 15 t", "Mais de 15 t")
            .aoMudar(v -> { filtroCapacidade = v; Rotas.ir("veiculos"); });


        // 6. Ecrã
        return Ui.pilha(16,
                Ui.cabecalho("Veículos", "Consulte a frota de camiões e carrinhas e os respectivos proprietários.",
                        new Botao("Novo veículo", Botao.Estilo.PRIMARIO, Icone.Tipo.MAIS).para("veiculo-novo")),
                Ui.estatisticas(
                        new String[]{"Veículos registados", String.valueOf(total), "Frota total"},
                        new String[]{"Camiões", String.valueOf(camioes), "Transporte de grandes quantidades"},
                        new String[]{"Carrinhas de carga", String.valueOf(carrinhas), "Cargas menores e percursos urbanos"}),
                Ui.filtros("Pesquisar matrícula, marca ou modelo...", selTipo, selCap),
            t);
    }

    public static JComponent novo() {
        CampoTexto campoMatricula = new CampoTexto("Ex.: AAA-247-MC");
        CampoSelecao campoTipo = new CampoSelecao("Seleccionar tipo", null, "Camião", "Carrinha");
        CampoTexto campoMarca = new CampoTexto("Ex.: Toyota");
        CampoTexto campoModelo = new CampoTexto("Ex.: Hino 500");
        CampoTexto campoCapacidade = new CampoTexto("Ex.: 15").sufixo("t");

        // Opções de proprietários a partir dos dados reais
        List<Proprietario> props = Servicos.proprietarios.listar();
        List<String> opcoesProp = new ArrayList<>();
        for (Proprietario p : props) {
            opcoesProp.add(p.getDocumento() + " · " + p.getNome());
        }
        CampoSelecao campoProp = new CampoSelecao("Pesquisar e seleccionar proprietário", null,
                opcoesProp.toArray(new String[0]));

        PainelArredondado f = Ui.cartaoForm("Identificação do veículo", "Preencha os dados da matrícula e as características de carga.");
        Ui.empilhar(f, 0, Ui.linha2(
                Ui.campo("Matrícula *", campoMatricula, null),
                Ui.campo("Tipo de veículo *", campoTipo, null)));
        Ui.empilhar(f, 16, Ui.linha2(
                Ui.campo("Marca *", campoMarca, null),
                Ui.campo("Modelo *", campoModelo, null)));
        Ui.empilhar(f, 16, Ui.campo("Capacidade de carga *", campoCapacidade,
                "Valor superior a zero, em toneladas. Utilize vírgula ou ponto para casas decimais."));
        Ui.empilhar(f, 16, Ui.campo("Proprietário *", campoProp,
                "Seleccione apenas um proprietário para este veículo."));

        Ui.rodapeForm(f, "Guardar veículo", "veiculos", () -> {
            try {
                String tipoStr = campoTipo.getValor();
                if (tipoStr == null){
                    throw new IllegalArgumentException("Seleccione o tipo de veículo.");
                }
                int tipo = tipoStr.startsWith("Cami") ? 1 : 2;

                String propSel = campoProp.getValor();
                if (propSel == null || propSel.isEmpty()){
                    throw new IllegalArgumentException("Seleccione o proprietário.");
                }
                String documento = propSel.split(" · ")[0].trim();

                String capTxt = campoCapacidade.getText().trim().replace(',', '.');
                double capacidade = Double.parseDouble(capTxt);

                Servicos.veiculos.cadastrar(tipo,
                        campoMatricula.getText().trim(),
                        campoMarca.getText().trim(),
                        campoModelo.getText().trim(),
                        capacidade,
                        documento);

                JOptionPane.showMessageDialog(null, "Veículo registado com sucesso.", "Sucesso",
                        JOptionPane.INFORMATION_MESSAGE);
                Rotas.ir("veiculos");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Capacidade inválida. Use um número (ex.: 15 ou 12,5).",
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
                Ui.cartaoLateral("Escolha o tipo adequado",
                        Ui.rotulado("Camião", "Para o transporte de grandes quantidades de mercadoria."),
                        Ui.rotulado("Carrinha", "Para cargas menores e percursos urbanos."),
                        Ui.aviso(Icone.Tipo.CARREGAMENTOS, "Capacidade em toneladas",
                                "Indique a capacidade máxima de carga. Exemplo: 1 500 kg correspondem a 1,5 t.", 210)),
                Ui.cartaoLateral("Proprietário obrigatório",
                        Ui.texto("Cada veículo pertence a um único proprietário. Registe primeiro o proprietário se ele não constar na plataforma.", 250),
                        new Botao("Novo proprietário", Botao.Estilo.SECUNDARIO, Icone.Tipo.MAIS).para("proprietario-novo")));

        return Ui.pilha(16,
                Ui.cabecalho("Novo veículo", "Adicione um veículo à frota e associe-o ao seu proprietário.",
                        new Botao("Voltar à listagem", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("veiculos")),
                Ui.duasColunas(f, lateral));
    }

    public static JComponent editar() {
        String mat = Contexto.matriculaVeiculo;
        Veiculo v = mat == null ? null : Servicos.veiculos.pesquisar(mat);

        if (v == null) {
            return Ui.pilha(16,
                    Ui.cabecalho("Editar veículo", "Registo não encontrado.",
                            new Botao("Voltar", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("veiculos")),
                    Ui.aviso(Icone.Tipo.INFO, "Sem registo", "Seleccione um veículo na listagem."));
        }

        CampoTexto campoMatricula = new CampoTexto("").valor(v.getMatricula());
        campoMatricula.setEnabled(false);
        CampoSelecao campoTipo = new CampoSelecao("Seleccionar tipo", v.getTipo().startsWith("Cami") ? "Camião" : "Carrinha",
                "Camião", "Carrinha");
        CampoTexto campoMarca = new CampoTexto("").valor(v.getMarca());
        CampoTexto campoModelo = new CampoTexto("").valor(v.getModelo());
        CampoTexto campoCapacidade = new CampoTexto("").valor(String.valueOf(v.getCapacidade())).sufixo("t");

        List<Proprietario> props = Servicos.proprietarios.listar();
        List<String> opcoesProp = new ArrayList<>();
        String actual = null;
        for (Proprietario p : props) {
            String o = p.getDocumento() + " · " + p.getNome();
            opcoesProp.add(o);
            if (p.getDocumento().equals(v.getDocumentoProprietario())){
                actual = o;
            }
        }
        CampoSelecao campoProp = new CampoSelecao("Seleccionar proprietário", actual,
                opcoesProp.toArray(new String[0]));

        PainelArredondado f = Ui.cartaoForm("Identificação do veículo", "Confira a matrícula, as características e o proprietário antes de guardar.");
        Ui.empilhar(f, 0, Ui.linha2(
                Ui.campo("Matrícula *", campoMatricula, null),
                Ui.campo("Tipo de veículo *", campoTipo, null)));
        Ui.empilhar(f, 16, Ui.linha2(
                Ui.campo("Marca *", campoMarca, null),
                Ui.campo("Modelo *", campoModelo, null)));
        Ui.empilhar(f, 16, Ui.campo("Capacidade de carga *", campoCapacidade,
                "Capacidade máxima de carga em toneladas."));
        Ui.empilhar(f, 16, Ui.campo("Proprietário *", campoProp, null));

        Ui.rodapeForm(f, "Guardar alterações", "veiculo-detalhe", () -> {
            try {
                String propSel = campoProp.getValor();
                String documento = propSel != null ? propSel.split(" · ")[0].trim() : v.getDocumentoProprietario();

                String capTxt = campoCapacidade.getText().trim().replace(',', '.');
                double capacidade = Double.parseDouble(capTxt);

                Servicos.veiculos.actualizar(v.getMatricula(),
                        campoMarca.getText().trim(),
                        campoModelo.getText().trim(),
                        capacidade,
                        documento);

                JOptionPane.showMessageDialog(null, "Dados actualizados com sucesso.", "Sucesso",
                        JOptionPane.INFORMATION_MESSAGE);
                Rotas.ir("veiculo-detalhe");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null, "Capacidade inválida.", "Dados inválidos",
                        JOptionPane.WARNING_MESSAGE);
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(), "Dados inválidos",
                        JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Erro ao actualizar: " + ex.getMessage(), "Erro",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        Proprietario prop = Servicos.proprietarios.pesquisar(v.getDocumentoProprietario());

        JPanel lateral = Ui.pilha(16,
                Ui.cartaoLateral("Registo em edição",
                        Ui.rotulado("Veículo", v.getMatricula() + " · " + v.getMarca() + " " + v.getModelo()),
                        Ui.rotulado("Proprietário actual", prop != null ? prop.getNome() : v.getDocumentoProprietario())),
                Ui.cartaoLateral("Uma única associação",
                        Ui.texto("Ao alterar o proprietário, confirme a identificação do titular correcto. O veículo não pode pertencer a vários proprietários.", 250)));

        return Ui.pilha(16,
                Ui.cabecalho("Editar veículo", "Actualize os dados de " + v.getMatricula() + " e a sua associação ao proprietário.",
                        new Botao("Voltar ao detalhe", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("veiculo-detalhe")),
                Ui.duasColunas(f, lateral));
    }

    public static JComponent detalhe() {
        String mat = Contexto.matriculaVeiculo;
        Veiculo v = mat == null ? null : Servicos.veiculos.pesquisar(mat);

        if (v == null) {
            return Ui.pilha(16,
                    Ui.cabecalho("Veículo", "Registo não encontrado.",
                            new Botao("Voltar", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("veiculos")),
                    Ui.aviso(Icone.Tipo.INFO, "Sem registo", "Seleccione um veículo na listagem."));
        }

        Proprietario prop = Servicos.proprietarios.pesquisar(v.getDocumentoProprietario());

        PainelArredondado dados = Ui.cartao();
        Ui.empilhar(dados, 0, Tema.texto("Dados do veículo", 14, Font.BOLD, Tema.TEXTO));
        Ui.empilhar(dados, 14, Ui.grelha(4, 16,
                Ui.rotulado("Matrícula", v.getMatricula()), Ui.rotulado("Tipo", v.getTipo()),
                Ui.rotulado("Marca", v.getMarca()), Ui.rotulado("Modelo", v.getModelo())));
        JPanel cap = Tema.transparente(new BorderLayout(12, 0));
        cap.add(Ui.quadroIcone(Icone.Tipo.VEICULOS, 40), BorderLayout.WEST);
        cap.add(Ui.rotulado("Capacidade máxima de carga", v.getCapacidade() + " t"), BorderLayout.CENTER);
        Ui.empilhar(dados, 16, cap);

        PainelArredondado propCard = Ui.cartao();
        Ui.empilhar(propCard, 0, Tema.texto("Proprietário associado", 14, Font.BOLD, Tema.TEXTO));
        JPanel linha = Tema.transparente(new BorderLayout());
        String nomeProp = prop != null ? prop.getNome() : v.getDocumentoProprietario();
        String contactoProp = prop != null ? prop.getContacto() : "—";
        if (prop != null) {
            Contexto.documentoProprietario = prop.getDocumento();
        }
        linha.add(Ui.grelha(2, 16,
                Ui.rotuladoLink("Nome", nomeProp, prop != null ? "proprietario-detalhe" : null),
                Ui.rotulado("Contacto", contactoProp)), BorderLayout.CENTER);
        Ui.empilhar(propCard, 14, linha);

        List<Carregamento> cargas = Servicos.carregamentos.listar().stream()
                .filter(g -> g.getMatricula().equalsIgnoreCase(v.getMatricula()))
                .collect(Collectors.toList());

        TabelaDados t = new TabelaDados(
                new String[]{"REGISTO", "ORIGEM", "DESTINO", "CLIENTE", "VEÍCULO", "QUANTIDADE", "ACÇÃO"},
                new double[]{1.0, 1.5, 1.5, 1.5, 1.6, 1.0, 0.9}, 52);

        for (Carregamento g : cargas) {
            int gid = g.getId();
            var cli = Servicos.clientes.pesquisar(g.getIdCliente());
            t.linha(
                    Celula.link("CRG-" + String.format("%04d", gid), () -> {
                        Contexto.idCarregamento = gid;
                        Rotas.ir("carregamento-detalhe");
                    }),
                    Celula.duplo(g.getOrigem(), ""),
                    Celula.duplo(g.getDestino(), ""),
                    Celula.duplo(cli != null ? cli.getNome() : String.valueOf(g.getIdCliente()), ""),
                    Celula.duplo(g.getMatricula(), v.getTipo()),
                    Celula.texto(g.getQuantidade() + " t"),
                    Celula.acao("Ver detalhe", () -> {
                        Contexto.idCarregamento = gid;
                        Rotas.ir("carregamento-detalhe");
                    })
            );
        }
        t.rodape(cargas.isEmpty()
                ? "Nenhum carregamento associado"
                : cargas.size() + " carregamento(s) associado(s) a este veículo", 1);

        // Alínea l: total arrecadado por veículo
        double totalArrecadado = Servicos.carregamentos.totalArrecadadoPorVeiculo(v.getMatricula());
        
        //remove
        Botao btnRemover = new Botao("Remover veículo", Botao.Estilo.SECUNDARIO);
        final String matRemover = v.getMatricula();
        final int nCargas = cargas.size();
        btnRemover.addActionListener(e -> {
            if (nCargas > 0) {
                JOptionPane.showMessageDialog(null,
                        "Este veículo tem " + nCargas + " carregamento(s) associado(s).\n"
                                + "Não é possível remover um veículo com histórico de carregamentos.",
                        "Não é possível remover",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            int conf = JOptionPane.showConfirmDialog(null,
                    "Tem a certeza de que pretende remover o veículo \"" + matRemover + "\"?",
                    "Confirmar remoção",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (conf != JOptionPane.YES_OPTION) return;
            try {
                boolean ok = Servicos.veiculos.remover(matRemover);
                if (ok) {
                    JOptionPane.showMessageDialog(null, "Veículo removido com sucesso.", "Sucesso",
                            JOptionPane.INFORMATION_MESSAGE);
                    Contexto.matriculaVeiculo = null;
                    Rotas.ir("veiculos");
                } else {
                    JOptionPane.showMessageDialog(null, "Não foi possível remover o veículo.", "Erro",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Erro ao remover: " + ex.getMessage(), "Erro",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        return Ui.pilha(16,
                Ui.cabecalho(v.getMatricula(), v.getMarca() + " " + v.getModelo() + " · " + v.getTipo(),
                        new Botao("Voltar", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("veiculos"),
                        btnRemover,new Botao("Editar veículo", Botao.Estilo.PRIMARIO, Icone.Tipo.EDITAR).para("veiculo-editar")),
                Ui.duasColunas(Ui.pilha(16, dados, propCard),
                        Ui.cartaoLateral("Resumo financeiro (alínea l)",
                                Ui.rotulado("Capacidade", v.getCapacidade() + " t"),
                                Ui.rotulado("Proprietário", nomeProp),
                                Ui.rotulado("Carregamentos", String.valueOf(cargas.size())),
                                Ui.rotulado("Total arrecadado", String.format("%.2f MZn", totalArrecadado)))),
                Ui.tituloSecao("Carregamentos associados", cargas.size() + " registo(s)"),
                t);
    }
}
