package Controller;

import Model.Cliente;
import Persistencia.Persistencia;
import Tad.ArvoreBMais;
import Tad.IArvoreBMais;
import java.io.File;
import java.util.List;

/**
 *
 * @author Dercio C Custodio
 */
public class ClienteController {

    private static final int ORDEM = 3;
    private static final String FICHEIRO = "dados/clientes.dat";

    private IArvoreBMais<Integer, Cliente> arvore;
    private int proximoId = 1;

    public ClienteController() {
        new File("dados").mkdirs();
        arvore = new ArvoreBMais<>(ORDEM);
        for (Cliente c : Persistencia.<Cliente>carregar(FICHEIRO)) {
            arvore.inserir(c.getId(), c);
            
            if (c.getId() >= proximoId){
                proximoId = c.getId() + 1;
            }
        }
    }

    private void guardar() {
        Persistencia.guardar(FICHEIRO, arvore.listar());
    }

    // Alinea g
    public Cliente cadastrar(String nome, String contacto, String localizacao) {
        if (vazio(nome) || vazio(contacto) || vazio(localizacao)){
            throw new IllegalArgumentException("Todos os campos sao obrigatorios.");
        }
            
        Cliente c = new Cliente(proximoId, nome.trim(), contacto.trim(), localizacao.trim());
        arvore.inserir(c.getId(), c);
        proximoId++;
        guardar();
        return c;
    }
    
    public void actualizar(int index, String nome, String contacto, String location) {
        Cliente c = arvore.pesquisar(index);
        if (c == null)
            throw new IllegalArgumentException("Proprietario nao encontrado.");

        if (!vazio(nome)) 
            c.setNome(nome.trim());
        if (!vazio(contacto)) 
            c.setContacto(contacto.trim());
        if (!vazio(location)) 
            c.setLocalizacao(location.trim());
        guardar();
    }

    public Cliente pesquisar(int id) {
        return arvore.pesquisar(id);
    }

    public boolean existe(int id) {
        return arvore.contem(id);
    }

    public List<Cliente> listar() {
        return arvore.listar();
    }

    public void mostrarEstrutura() {
        arvore.imprimirEstrutura();
    }

    private boolean vazio(String s) {
        return s == null || s.trim().isEmpty();
    }
    
    public boolean remover(int id) {
        boolean removido = arvore.remover(id);

        if (removido) {
            guardar();
        }

        return removido;
    }
}