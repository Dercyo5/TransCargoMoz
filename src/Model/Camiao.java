package Model;

/**
 *
 * @author Dercio C Custodio
 */
public class Camiao extends Veiculo {
    private static final long serialVersionUID = 1L;

    public Camiao(String matricula, String marca, String modelo, double capacidade, String documentoProprietario) {
        super(matricula, marca, modelo, capacidade, documentoProprietario);
    }

    @Override
    public String getTipo() { 
        return "Camiao";
    }
    
}