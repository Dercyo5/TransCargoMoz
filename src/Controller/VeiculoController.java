package Controller;

import Model.Camiao;
import Model.CarrinhaCarga;
import Model.ChaveCapacidade;
import Model.Veiculo;
import Persistencia.Persistencia;
import Tad.ArvoreBMais;
import Tad.IArvoreBMais;
import java.io.File;
import java.util.List;

/**
 *
 * @author Dercio C Custodio
 */
public class VeiculoController {

    private static final int ORDEM = 3;
    private static final String FICHEIRO = "dados/veiculos.dat";

    private IArvoreBMais<String, Veiculo> veiculos;
    private IArvoreBMais<ChaveCapacidade, Camiao> camioes;       // índice (alinea e)
    private IArvoreBMais<ChaveCapacidade, CarrinhaCarga> carrinhas;   // índice (alinea f)

    private ProprietarioController proprietarios;

    public VeiculoController(ProprietarioController proprietarios) {
        new File("dados").mkdirs();
        this.proprietarios = proprietarios;
        veiculos = new ArvoreBMais<>(ORDEM);
        camioes = new ArvoreBMais<>(ORDEM);
        carrinhas = new ArvoreBMais<>(ORDEM);

        for (Veiculo v : Persistencia.<Veiculo>carregar(FICHEIRO)) {
            veiculos.inserir(v.getMatricula(), v);
            indexar(v);
        }
    }

    private void guardar() {
        Persistencia.guardar(FICHEIRO, veiculos.listar());
    }

    private void indexar(Veiculo v) {
        ChaveCapacidade k = new ChaveCapacidade(v.getCapacidade(), v.getMatricula());
        
        if (v instanceof Camiao){
            camioes.inserir(k, (Camiao) v);
        }else if (v instanceof CarrinhaCarga){
            carrinhas.inserir(k, (CarrinhaCarga) v);
        }
    }

    private void desindexar(Veiculo v) {
        ChaveCapacidade k = new ChaveCapacidade(v.getCapacidade(), v.getMatricula());
        
        if (v instanceof Camiao){
            camioes.remover(k);
        }else if (v instanceof CarrinhaCarga){
            carrinhas.remover(k);
        }
    }

    // Alineas b, c. tipo: 1 = Camiao, 2 = Carrinha
    public void cadastrar(int tipo, String matricula, String marca, String modelo,
                          double capacidade, String documentoProprietario) {
        
        if (vazio(matricula) || vazio(marca) || vazio(modelo)){
            throw new IllegalArgumentException("Todos os campos sao obrigatorios.");
        }
        if (capacidade <= 0){
            throw new IllegalArgumentException("A capacidade deve ser positiva.");
        }
        matricula = matricula.trim().toUpperCase();
        if (veiculos.contem(matricula)){
            throw new IllegalArgumentException("Ja existe um veiculo com essa matricula.");
        }
        if (!proprietarios.existe(documentoProprietario)){     // alinea c
            throw new IllegalArgumentException("O proprietario indicado nao existe.");
        }

        String doc = documentoProprietario.trim();
        Veiculo v;
        if (tipo == 1){
            v = new Camiao(matricula, marca.trim(), modelo.trim(), capacidade, doc);
        }else if (tipo == 2){
            v = new CarrinhaCarga(matricula, marca.trim(), modelo.trim(), capacidade, doc);
        }else{
            throw new IllegalArgumentException("Tipo de veiculo invalido.");
        }

        veiculos.inserir(matricula, v);
        indexar(v);
        guardar();
    }

    // Alinea d: campos em branco (texto) ou <= 0 (capacidade) mantem o valor actual
    public void actualizar(String matricula, String novaMarca, String novoModelo,
                           double novaCapacidade, String novoDocProprietario) {
        Veiculo v = pesquisar(matricula);
        if (v == null){
            throw new IllegalArgumentException("Veiculo nao encontrado.");
        }

        if (!vazio(novoDocProprietario)) {
            if (!proprietarios.existe(novoDocProprietario)){
                throw new IllegalArgumentException("O novo proprietario nao existe.");
            }
            v.setDocumentoProprietario(novoDocProprietario.trim());
        }
        if (!vazio(novaMarca)) 
            v.setMarca(novaMarca.trim());
        if (!vazio(novoModelo)) 
            v.setModelo(novoModelo.trim());

        // A capacidade faz parte da chave do indice: remove a antiga, insere a nova
        if (novaCapacidade > 0 && novaCapacidade != v.getCapacidade()) {
            desindexar(v);
            v.setCapacidade(novaCapacidade);
            indexar(v);
        }
        guardar();
    }

    public Veiculo pesquisar(String matricula) {
        return veiculos.pesquisar(matricula.trim().toUpperCase());
    }

    public boolean existe(String matricula) {
        return veiculos.contem(matricula.trim().toUpperCase());
    }

    public List<Veiculo> listar() {
        return veiculos.listar();
    }

    // Alínea e
    public List<Camiao> listarCamioesPorCapacidade() {
        return camioes.listar();
    }

    // Alínea f
    public List<CarrinhaCarga> listarCarrinhasPorCapacidade() {
        return carrinhas.listar();
    }

    public void mostrarEstrutura() {
        System.out.println("-- por matricula --");
        veiculos.imprimirEstrutura();
        System.out.println("-- camioes por capacidade --");
        camioes.imprimirEstrutura();
        System.out.println("-- carrinhas por capacidade --");
        carrinhas.imprimirEstrutura();
    }

    // Listar veículos pertencentes a um determinado proprietário
    public List<Veiculo> listarPorProprietario(String documento) {

        List<Veiculo> resultado = new java.util.ArrayList<>();

        if (documento == null || documento.trim().isEmpty()) {
            throw new IllegalArgumentException("O documento do proprietário é obrigatório.");
        }

        // Percorrer todos os veículos registados
        for (Veiculo v : veiculos.listar()) {
            if (v.getDocumentoProprietario().equalsIgnoreCase(documento.trim())) {
                resultado.add(v);
            }
        }

        return resultado;
    }
    
    private boolean vazio(String s) {
        return s == null || s.trim().isEmpty();
    }
    
    public boolean remover(String matricula) {

        if (vazio(matricula)) {
            throw new IllegalArgumentException("A matricula e obrigatoria.");
        }

        Veiculo v = pesquisar(matricula);

        if (v == null) {
            return false;
        }

        // Remover dos indices secundarios
        desindexar(v);

        // Remover do indice principal
        veiculos.remover(v.getMatricula());

        guardar();

        return true;
    }
}