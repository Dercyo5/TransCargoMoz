package Model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 *
 * @author Dercio C Custodio
 */
public class Carregamento implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;                          // chave
    private final int idCliente;
    private final String matricula;
    private final String documentoProprietario;    // guardado na altura do serviço
    private final double quantidade;               
    private final String origem;
    private final String destino;
    private final LocalDate data;
    private final double valor;

    public Carregamento(int id, int idCliente, String matricula,
                        String documentoProprietario, double quantidade,
                        String origem, String destino, LocalDate data, double valor) {
        this.id = id;
        this.idCliente = idCliente;
        this.matricula = matricula;
        this.documentoProprietario = documentoProprietario;
        this.quantidade = quantidade;
        this.origem = origem;
        this.destino = destino;
        this.data = data;
        this.valor = valor;
    }

    public int getId() { 
        return id; 
    }
    
    public int getIdCliente() { 
        return idCliente; 
    }
    
    public String getMatricula() { 
        return matricula; 
    }
    
    public String getDocumentoProprietario() { 
        return documentoProprietario; 
    }
    
    public double getQuantidade() { 
        return quantidade; 
    }
    
    public String getOrigem() { 
        return origem;
    }
    
    public String getDestino() { 
        return destino; 
    }
    
    public LocalDate getData() { 
        return data;
    }
    
    public double getValor() { 
        return valor; 
    }

    @Override
    public String toString() {
        return "Carregamento [Id: " + id + ", Cliente: " + idCliente
                + ", Veiculo: " + matricula + ", Proprietario: " + documentoProprietario
                + ", Qtd: " + quantidade + " t, " + origem + " -> " + destino
                + ", Data: " + data + ", Valor: " + valor + " MZn]";
    }
}