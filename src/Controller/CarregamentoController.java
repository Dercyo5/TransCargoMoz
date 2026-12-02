package Controller;

import Model.Carregamento;
import Model.Veiculo;
import Persistencia.Persistencia;
import Tad.ArvoreBMais;
import Tad.IArvoreBMais;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Dercio C Custodio
 */
public class CarregamentoController {

    private static final int ORDEM = 3;
    private static final String FICHEIRO = "dados/carregamentos.dat";

    private IArvoreBMais<Integer, Carregamento> arvore;
    private int proximoId = 1;

    private ClienteController clientes;
    private VeiculoController veiculos;
    private ProprietarioController proprietarios;

    public CarregamentoController(ClienteController clientes, VeiculoController veiculos,
                                  ProprietarioController proprietarios) {
        new File("dados").mkdirs();
        this.clientes = clientes;
        this.veiculos = veiculos;
        this.proprietarios = proprietarios;

        arvore = new ArvoreBMais<>(ORDEM);
        
        for (Carregamento g : Persistencia.<Carregamento>carregar(FICHEIRO)) {
            arvore.inserir(g.getId(), g);
            
            if (g.getId() >= proximoId){ 
                proximoId = g.getId() + 1;
            }
        }
    }

    private void guardar() {
        Persistencia.guardar(FICHEIRO, arvore.listar());
    }

    // Alineas h, i
    public Carregamento registar(int idCliente, String matricula, double quantidade,String origem,
                                                    String destino, LocalDate data, double valor) {
        if (vazio(origem) || vazio(destino))
            throw new IllegalArgumentException("Origem e destino sao obrigatorios.");
        if (data == null)
            throw new IllegalArgumentException("Data invalida.");
        if (valor <= 0)
            throw new IllegalArgumentException("O valor cobrado deve ser positivo.");
        if (quantidade <= 0)
            throw new IllegalArgumentException("A quantidade deve ser positiva.");

        if (!clientes.existe(idCliente))
            throw new IllegalArgumentException("Cliente nao encontrado.");

        Veiculo v = veiculos.pesquisar(matricula);
        if (v == null)
            throw new IllegalArgumentException("Veiculo nao encontrado.");

        // Alínea i: a quantidade não pode ultrapassar a capacidade máxima
        if (!v.suportaCarga(quantidade))
            throw new IllegalArgumentException("A quantidade (" + quantidade
                    + " t) ultrapassa a capacidade do veiculo (" + v.getCapacidade() + " t).");

        Carregamento g = new Carregamento(proximoId, idCliente, v.getMatricula(),
                v.getDocumentoProprietario(), quantidade, origem.trim(), destino.trim(), data, valor);
        
        arvore.inserir(g.getId(), g);
        proximoId++;
        guardar();
        return g;
    }

    // Alinea j
    public List<Carregamento> listar() {
        return arvore.listar();
    }

    // Alinea k
    public List<Carregamento> listarDoProprietario(String documento) {
        if (!proprietarios.existe(documento))
            throw new IllegalArgumentException("Proprietario nao encontrado.");

        List<Carregamento> resultado = new ArrayList<>();
        for (Carregamento g : arvore.listar()){
            if (g.getDocumentoProprietario().equals(documento.trim())){
                resultado.add(g);
            }
        }
        
        return resultado;
    }

    // Alinea l
    public double totalArrecadadoPorVeiculo(String matricula) {
        if (!veiculos.existe(matricula)){
            throw new IllegalArgumentException("Veiculo nao encontrado.");
        }

        String m = matricula.trim().toUpperCase();
        double total = 0;
        
        for (Carregamento g : arvore.listar()){
            if (g.getMatricula().equals(m)){
                total += g.getValor();
            }
        }
        
        return total;
    }

    public void mostrarEstrutura() {
        arvore.imprimirEstrutura();
    }

    private boolean vazio(String s) {
        return s == null || s.trim().isEmpty();
    }
}