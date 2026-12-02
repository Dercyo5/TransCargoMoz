package Model;

import java.io.Serializable;

/**
 *
 * @author Dercio C Custodio
 */
public class ChaveCapacidade implements Comparable<ChaveCapacidade>, Serializable {
    private static final long serialVersionUID = 1L;

    private final double capacidade;
    private final String matricula;      // desempata veículos com a mesma capacidade

    public ChaveCapacidade(double capacidade, String matricula) {
        this.capacidade = capacidade;
        this.matricula = matricula;
    }

    public double getCapacidade() { 
        return capacidade; 
    }
    public String getMatricula() { 
        return matricula; 
    }

    @Override
    public int compareTo(ChaveCapacidade outra) {
        if (capacidade < outra.capacidade) 
            return -1;
        if (capacidade > outra.capacidade) 
            return 1;
        return matricula.compareTo(outra.matricula);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) 
            return true;
        if (!(o instanceof ChaveCapacidade)) 
            return false;
        return compareTo((ChaveCapacidade) o) == 0;
    }

    @Override
    public int hashCode() {
        return Double.hashCode(capacidade) * 31 + matricula.hashCode();
    }

    @Override
    public String toString() {
        return capacidade + "t/" + matricula;
    }
}