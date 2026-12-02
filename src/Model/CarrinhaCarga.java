package Model;

/**
 *
 * @author Dercio C Custodio
 */
public class CarrinhaCarga extends Veiculo {
    private static final long serialVersionUID = 1L;

    public CarrinhaCarga(String matricula, String marca, String modelo, double capacidade, String documentoProprietario) {
        super(matricula, marca, modelo, capacidade, documentoProprietario);
    }

    @Override
    public String getTipo() { 
        return "Carrinha de carga";
    }
    
}