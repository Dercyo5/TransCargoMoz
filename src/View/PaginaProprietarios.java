package View;

import Controller.Servicos;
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
import java.util.List;

// Ecrãs de Proprietários: listagem, novo, detalhe e edição. 
public final class PaginaProprietarios {
    private PaginaProprietarios() { }

    public static JComponent lista() {
        List<Proprietario> lista = Servicos.proprietarios.listar();

        TabelaDados t = new TabelaDados(
                new String[]{"PROPRIETÁRIO", "CONTACTO", "DOCUMENTO DE IDENTIFICAÇÃO", "VEÍCULOS", "ACÇÃO"},
                new double[]{2.6, 1.6, 1.9, 1.0, 0.8}, 52);

        for (Proprietario p : lista) {
            String doc = p.getDocumento();
            int nVeiculos = Servicos.veiculos.listarPorProprietario(doc).size();
            String nTxt = nVeiculos == 1 ? "1 veículo" : nVeiculos + " veículos";

            t.linha(
                    Celula.linkDuplo(p.getNome(), "Proprietário", () -> {
                        Contexto.documentoProprietario = doc;
                        Rotas.ir("proprietario-detalhe");
                    }),
                    Celula.texto(p.getContacto()),
                    Celula.duplo(doc, "Documento"),
                    Celula.texto(nTxt),
                    Celula.acao("Ver detalhe", () -> {
                        Contexto.documentoProprietario = doc;
                        Rotas.ir("proprietario-detalhe");
                    })
            );
        }

        int total = lista.size();
        t.rodape(total == 0
                ? "Nenhum proprietário registado"
                : "A mostrar 1–" + total + " de " + total + " proprietários", 1);

        return Ui.pilha(16,
                Ui.cabecalho("Proprietários", "Organize os transportadores e consulte os veículos de cada proprietário.",
                        new Botao("Novo proprietário", Botao.Estilo.PRIMARIO, Icone.Tipo.MAIS).para("proprietario-novo")),
                Ui.estatisticas(
                        new String[]{"Proprietários registados", String.valueOf(total), "Total na base de dados"},
                        new String[]{"Veículos associados", String.valueOf(Servicos.veiculos.listar().size()), "Cada veículo tem um único proprietário"},
                        new String[]{"Com mais de um veículo", contarMultiplos(), "Transportadores com vários veículos"}),
                Ui.filtros("Pesquisar por nome, contacto ou documento...",
                        new CampoSelecao("Todos os documentos", "Todos os documentos", "Todos os documentos", "BI", "Registo comercial"),
                        new CampoSelecao("Todos os veículos", "Todos os veículos", "Todos os veículos", "1 veículo", "Mais de um veículo")),
                t,
                Ui.aviso(Icone.Tipo.LINK, "Uma frota bem associada",
                        "Um proprietário pode disponibilizar vários veículos. Consulte o detalhe para ver a sua frota e os dados de identificação."));
    }

    private static String contarMultiplos() {
        int n = 0;
        for (Proprietario p : Servicos.proprietarios.listar()) {
            if (Servicos.veiculos.listarPorProprietario(p.getDocumento()).size() > 1) n++;
        }
        return String.valueOf(n);
    }

    public static JComponent novo() {
        CampoTexto campoNome = new CampoTexto("Ex.: Transportes Matola, Lda.");
        CampoTexto campoContacto = new CampoTexto("+258 84 000 0000");
        CampoSelecao campoTipoDoc = new CampoSelecao("Seleccione tipo", null, "BI", "Registo comercial", "Passaporte");
        CampoTexto campoNumero = new CampoTexto("Introduza o número");

        PainelArredondado f = Ui.cartaoForm("Identificação do proprietário", "Preencha os dados tal como constam no documento.");
        Ui.empilhar(f, 0, Ui.campo("Nome do proprietário *", campoNome,
                "Nome completo ou denominação da empresa."));
        Ui.empilhar(f, 16, Ui.campo("Contacto *", campoContacto, "Indique um número de contacto em Moçambique."));
        Ui.empilhar(f, 16, Ui.linha2(
                Ui.campo("Tipo de documento *", campoTipoDoc, null),
                Ui.campo("Número do documento *", campoNumero, null)));
        Ui.empilhar(f, 16, Ui.aviso(Icone.Tipo.INFO, "Confirme os dados de identificação",
                "Verifique se este proprietário já está registado para evitar duplicações."));

        Ui.rodapeForm(f, "Guardar proprietário", "proprietarios", () -> {
            try {
                String nome = campoNome.getText().trim();
                String contacto = campoContacto.getText().trim();
                String tipo = campoTipoDoc.getValor();
                String numero = campoNumero.getText().trim();

                if (tipo == null || tipo.isEmpty()) {
                    throw new IllegalArgumentException("Seleccione o tipo de documento.");
                }
                if (numero.isEmpty()) {
                    throw new IllegalArgumentException("Indique o número do documento.");
                }
                String documento = tipo + " " + numero;

                Servicos.proprietarios.cadastrar(documento, nome, contacto);
                JOptionPane.showMessageDialog(null, "Proprietário registado com sucesso.", "Sucesso",
                        JOptionPane.INFORMATION_MESSAGE);
                Rotas.ir("proprietarios");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(), "Dados inválidos",
                        JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Erro ao registar: " + ex.getMessage(), "Erro",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel lateral = Ui.pilha(16,
                Ui.cartaoLateral("Antes de guardar",
                        Ui.texto("Tenha à mão o nome, o contacto e um documento de identificação do proprietário.", 250),
                        Ui.rotulado("Pessoa singular", "Utilize o nome completo e o Bilhete de Identidade."),
                        Ui.rotulado("Empresa", "Utilize a denominação e o registo comercial.")),
                Ui.aviso(Icone.Tipo.VEICULOS, "Próximo passo: veículos",
                        "Depois de registar o proprietário, associe um ou mais veículos à sua ficha.", 220));

        return Ui.pilha(16,
                Ui.cabecalho("Novo proprietário", "Registe os dados do transportador antes de associar os seus veículos.",
                        new Botao("Voltar à listagem", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("proprietarios")),
                Ui.duasColunas(f, lateral));
    }

    public static JComponent editar() {
        String doc = Contexto.documentoProprietario;
        Proprietario p = doc == null ? null : Servicos.proprietarios.pesquisar(doc);

        if (p == null) {
            return Ui.pilha(16,
                    Ui.cabecalho("Editar proprietário", "Registo não encontrado.",
                            new Botao("Voltar", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("proprietarios")),
                    Ui.aviso(Icone.Tipo.INFO, "Sem registo", "Seleccione um proprietário na listagem."));
        }

        CampoTexto campoNome = new CampoTexto("").valor(p.getNome());
        CampoTexto campoContacto = new CampoTexto("").valor(p.getContacto());
        CampoTexto campoNumero = new CampoTexto("").valor(p.getDocumento());

        PainelArredondado f = Ui.cartaoForm("Identificação do proprietário", "Confira os dados existentes antes de guardar as alterações.");
        Ui.empilhar(f, 0, Ui.campo("Nome do proprietário *", campoNome,
                "Nome completo ou denominação da empresa."));
        Ui.empilhar(f, 16, Ui.campo("Contacto *", campoContacto, "Indique um número de contacto em Moçambique."));
        Ui.empilhar(f, 16, Ui.linha2(
                Ui.campo("Tipo de documento *", new CampoSelecao("Seleccione tipo", "Documento", "BI", "Registo comercial", "Passaporte"), null),
                Ui.campo("Número do documento *", campoNumero, null)));
        campoNumero.setEnabled(false);

        Ui.empilhar(f, 16, Ui.aviso(Icone.Tipo.INFO, "Dados de identificação",
                "O número de documento não pode ser alterado. Actualize apenas nome e contacto."));

        Ui.rodapeForm(f, "Guardar alterações", "proprietario-detalhe", () -> {
            try {
                Servicos.proprietarios.actualizar(p.getDocumento(),
                        campoNome.getText().trim(),
                        campoContacto.getText().trim());
                JOptionPane.showMessageDialog(null, "Dados actualizados com sucesso.", "Sucesso",
                        JOptionPane.INFORMATION_MESSAGE);
                Rotas.ir("proprietario-detalhe");
            } catch (IllegalArgumentException ex) {
                JOptionPane.showMessageDialog(null, ex.getMessage(), "Dados inválidos",
                        JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Erro ao actualizar: " + ex.getMessage(), "Erro",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        List<Veiculo> frota = Servicos.veiculos.listarPorProprietario(p.getDocumento());
        StringBuilder mats = new StringBuilder();
        double capacidadeTotal = 0;
        for (Veiculo v : frota) {
            if (mats.length() > 0) mats.append(" · ");
            mats.append(v.getMatricula());
            capacidadeTotal += v.getCapacidade();
        }

        JPanel lateral = Ui.pilha(16,
                Ui.cartaoLateral("Registo em edição",
                        Ui.rotulado("Documento", p.getDocumento()),
                        Ui.rotulado("Proprietário", p.getNome()),
                        Ui.rotulado("Frota associada", frota.size() + " veículos · " + capacidadeTotal + " t de capacidade total"),
                        Ui.texto(mats.length() == 0 ? "Sem veículos associados" : mats.toString(), 250)),
                Ui.aviso(Icone.Tipo.LINK, "Associações preservadas",
                        "A edição dos dados de identificação mantém os veículos associados a este proprietário.", 220));

        return Ui.pilha(16,
                Ui.cabecalho("Editar proprietário", "Actualize os dados de " + p.getNome() + ".",
                        new Botao("Voltar ao detalhe", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("proprietario-detalhe")),
                Ui.duasColunas(f, lateral));
    }

    public static JComponent detalhe() {
        String doc = Contexto.documentoProprietario;
        Proprietario p = doc == null ? null : Servicos.proprietarios.pesquisar(doc);

        if (p == null) {
            return Ui.pilha(16,
                    Ui.cabecalho("Proprietário", "Registo não encontrado.",
                            new Botao("Voltar", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("proprietarios")),
                    Ui.aviso(Icone.Tipo.INFO, "Sem registo", "Seleccione um proprietário na listagem."));
        }

        PainelArredondado dados = Ui.cartao();
        Ui.empilhar(dados, 0, Tema.texto("Dados do proprietário", 14, Font.BOLD, Tema.TEXTO));
        Ui.empilhar(dados, 14, Ui.grelha(4, 16,
                Ui.rotulado("Nome", p.getNome()),
                Ui.rotulado("Contacto", p.getContacto()),
                Ui.rotulado("Documento", p.getDocumento()),
                Ui.rotulado("Identificação", p.getDocumento())));

        List<Veiculo> frota = Servicos.veiculos.listarPorProprietario(p.getDocumento());

        TabelaDados t = new TabelaDados(
                new String[]{"MATRÍCULA", "MARCA E MODELO", "TIPO", "CAPACIDADE", "TOTAL ARRECADADO", "ACÇÃO"},
                new double[]{1.3, 1.8, 1.0, 1.0, 1.3, 0.9}, 44);

        double totalFrota = 0;
        for (Veiculo v : frota) {
            String mat = v.getMatricula();
            double totalV = Servicos.carregamentos.totalArrecadadoPorVeiculo(mat);
            totalFrota += totalV;
            t.linha(
                    Celula.link(mat, () -> {
                        Contexto.matriculaVeiculo = mat;
                        Rotas.ir("veiculo-detalhe");
                    }),
                    Celula.texto(v.getMarca() + " " + v.getModelo()),
                    Celula.texto(v.getTipo()),
                    Celula.texto(v.getCapacidade() + " t"),
                    Celula.texto(String.format("%.2f MZn", totalV)),
                    Celula.acao("Ver detalhe", () -> {
                        Contexto.matriculaVeiculo = mat;
                        Rotas.ir("veiculo-detalhe");
                    })
            );
        }
        t.rodape(frota.isEmpty()
                ? "Nenhum veículo associado"
                : "A mostrar os " + frota.size() + " veículos · Total da frota: "
                        + String.format("%.2f MZn", totalFrota), 1);

        Botao btnRemover = new Botao("Remover proprietário", Botao.Estilo.SECUNDARIO);
        final String docRemover = p.getDocumento();
        final String nomeRemover = p.getNome();
        final int nVeiculos = frota.size();
        btnRemover.addActionListener(e -> {
            if (nVeiculos > 0) {
                JOptionPane.showMessageDialog(null,
                        "Este proprietário tem " + nVeiculos + " veículo(s) associado(s).\n"
                                + "Remova ou reassocie os veículos antes de eliminar o proprietário.",
                        "Não é possível remover",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            int conf = JOptionPane.showConfirmDialog(null,
                    "Tem a certeza de que pretende remover o proprietário \"" + nomeRemover + "\"?",
                    "Confirmar remoção",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (conf != JOptionPane.YES_OPTION) return;
            try {
                boolean ok = Servicos.proprietarios.remover(docRemover);
                if (ok) {
                    JOptionPane.showMessageDialog(null, "Proprietário removido com sucesso.", "Sucesso",
                            JOptionPane.INFORMATION_MESSAGE);
                    Contexto.documentoProprietario = null;
                    Rotas.ir("proprietarios");
                } else {
                    JOptionPane.showMessageDialog(null, "Não foi possível remover o proprietário.", "Erro",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null, "Erro ao remover: " + ex.getMessage(), "Erro",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        return Ui.pilha(16,
                Ui.cabecalho(p.getNome(), p.getDocumento() + " · Dados do proprietário e veículos associados.",
                        new Botao("Voltar", Botao.Estilo.SECUNDARIO, Icone.Tipo.SETA_ESQ).para("proprietarios"),
                        btnRemover,
                        new Botao("Editar proprietário", Botao.Estilo.PRIMARIO, Icone.Tipo.EDITAR).para("proprietario-editar")),
                dados,
                Ui.tituloSecao("Veículos associados", frota.size() + " veículos",
                        new Botao("Novo veículo", Botao.Estilo.SECUNDARIO, Icone.Tipo.MAIS).para("veiculo-novo")),
                t,
                Ui.aviso(Icone.Tipo.LINK, "Propriedade dos veículos",
                        "Os veículos apresentados pertencem a " + p.getNome() + ". Cada veículo só pode estar associado a um proprietário."));
    }
}