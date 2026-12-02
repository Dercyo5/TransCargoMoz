package Model;
import java.io.Serializable;
/**
 *
 * @author Dercio C Custodio
 */
public abstract class Veiculo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String matricula;              // chave: não se altera
    private String marca;
    private String modelo;
    private double capacidade;                   
    private String documentoProprietario;        

    public Veiculo(String matricula, String marca, String modelo, double capacidade, String documentoProprietario) {
        if (capacidade <= 0)
            throw new IllegalArgumentException("A capacidade deve ser positiva");
        this.matricula = matricula;
        this.marca = marca;
        this.modelo = modelo;
        this.capacidade = capacidade;
        this.documentoProprietario = documentoProprietario;
    }

    public abstract String getTipo();

    // Alínea i: a quantidade não pode ultrapassar a capacidade máxima
    public boolean suportaCarga(double quantidade) {
        return quantidade > 0 && quantidade <= capacidade;
    }

    public String getMatricula() { 
        return matricula; 
    }
    
    public String getMarca() { 
        return marca;
    }
    
    public String getModelo() { 
        return modelo; 
    }
    
    public double getCapacidade() { 
        return capacidade; 
    }
    
    public String getDocumentoProprietario() { 
        return documentoProprietario; 
    }

    public void setMarca(String marca) {
        this.marca = marca;
    }
    
    public void setModelo(String modelo) { 
        this.modelo = modelo; 
    }
    
    public void setDocumentoProprietario(String doc) { 
        this.documentoProprietario = doc; 
    }

    public void setCapacidade(double capacidade) {
        if (capacidade <= 0)
            throw new IllegalArgumentException("A capacidade deve ser positiva");
        this.capacidade = capacidade;
    }

    @Override
    public String toString() {
        return getTipo() + " [Matricula: " + matricula + ", Marca: " + marca
                + ", Modelo: " + modelo + ", Capacidade: " + capacidade
                + " t, Proprietario: " + documentoProprietario + "]";
    }
}
