package Controller;

import Model.Proprietario;
import Persistencia.Persistencia;
import Tad.ArvoreBMais;
import Tad.IArvoreBMais;
import java.io.File;
import java.util.List;

/**
 *
 * @author Dercio C Custodio
 */
public class ProprietarioController {

    private static final int ORDEM = 3;
    private static final String FICHEIRO = "dados/proprietarios.dat";

    private IArvoreBMais<String, Proprietario> arvore;

    public ProprietarioController() {
        new File("dados").mkdirs();
        arvore = new ArvoreBMais<>(ORDEM);
        for (Proprietario p : Persistencia.<Proprietario>carregar(FICHEIRO)){
            arvore.inserir(p.getDocumento(), p);
        }
    }

    private void guardar() {
        Persistencia.guardar(FICHEIRO, arvore.listar());
    }

    // Alinea a
    public void cadastrar(String documento, String nome, String contacto) {
        if (vazio(documento) || vazio(nome) || vazio(contacto)){
            throw new IllegalArgumentException("Todos os campos sao obrigatorios.");
        }
        documento = documento.trim();
        if (arvore.contem(documento)){
            throw new IllegalArgumentException("Ja existe um proprietario com esse documento.");
        }

        arvore.inserir(documento, new Proprietario(documento, nome.trim(), contacto.trim()));
        guardar();
    }

    // Alinea d: campo em branco mantem o valor actual
    public void actualizar(String documento, String novoNome, String novoContacto) {
        Proprietario p = arvore.pesquisar(documento.trim());
        if (p == null){
            throw new IllegalArgumentException("Proprietario nao encontrado.");
        }
        if (!vazio(novoNome)){
            p.setNome(novoNome.trim());
        }
        if (!vazio(novoContacto)){
            p.setContacto(novoContacto.trim());
        }
        guardar();
    }

    public Proprietario pesquisar(String documento) {
        return arvore.pesquisar(documento.trim());
    }

    public boolean existe(String documento) {
        return arvore.contem(documento.trim());
    }

    public List<Proprietario> listar() {
        return arvore.listar();
    }

    public void mostrarEstrutura() {
        arvore.imprimirEstrutura();
    }

    private boolean vazio(String s) {
        return s == null || s.trim().isEmpty();
    }
    
    public boolean remover(String documento) {
        if (vazio(documento)) {
            throw new IllegalArgumentException("O documento e obrigatorio.");
        }

        boolean removido = arvore.remover(documento.trim());

        if (removido) {
            guardar();
        }

        return removido;
    }
}