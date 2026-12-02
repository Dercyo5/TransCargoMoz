package Model;

import java.io.Serializable;

/**
 *
 * @author Dercio C Custodio
 */
public class Cliente implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;                // chave
    private String nome;
    private String contacto;
    private String localizacao;

    public Cliente(int id, String nome, String contacto, String localizacao) {
        this.id = id;
        this.nome = nome;
        this.contacto = contacto;
        this.localizacao = localizacao;
    }

    public int getId() { 
        return id; 
    }
    
    public String getNome() { 
        return nome; 
    }
    
    public String getContacto() { 
        return contacto; 
    }
    
    public String getLocalizacao() { 
        return localizacao; 
    }

    public void setNome(String nome) {
        this.nome = nome; 
    }
    
    public void setContacto(String contacto) { 
        this.contacto = contacto; 
    }
    
    public void setLocalizacao(String localizacao) { 
        this.localizacao = localizacao;
    }

    @Override
    public String toString() {
        return "Cliente [Id: " + id + ", Nome: " + nome + ", Contacto: " + contacto
                + ", Localizacao: " + localizacao + "]";
    }
}