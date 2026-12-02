package Model;

import java.io.Serializable;
/**
 *
 * @author Dercio C Custodio
 */
public class Proprietario implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String documento;     // chave: não se altera
    private String nome;
    private String contacto;

    public Proprietario(String documento, String nome, String contacto) {
        this.documento = documento;
        this.nome = nome;
        this.contacto = contacto;
    }

    public String getDocumento() { 
        return documento; 
    }
    
    public String getNome() { 
        return nome; 
    }
    
    public String getContacto() { 
        return contacto;
    }

    public void setNome(String nome) { 
        this.nome = nome; 
    }
    
    public void setContacto(String contacto) { 
        this.contacto = contacto;
    }

    @Override
    public String toString() {
        return "Proprietario [Doc: " + documento + ", Nome: " + nome
                + ", Contacto: " + contacto + "]";
    }
}