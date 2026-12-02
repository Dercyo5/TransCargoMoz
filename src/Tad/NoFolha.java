package Tad;

/**
 *
 * @author Dercio C Custodio
 * @param <T>
 * @param <V>
 */

public class NoFolha<T extends Comparable<T>, V> extends NoBMais<T, V> {

    public Object[] valores;

    public NoFolha<T, V> proximaFolha;
    public NoFolha<T, V> folhaAnterior;

    public NoFolha(int ordem) {
        super(ordem);

        valores = new Object[ordem];

        proximaFolha = null;
        folhaAnterior = null;
    }

    public V obterValor(int indice) {
        return (V) valores[indice];
    }

    public NoFolha<T, V> obterProximaFolha() {
        return proximaFolha;
    }

    public NoFolha<T, V> obterFolhaAnterior() {
        return folhaAnterior;
    }

    public void definirProximaFolha(NoFolha<T, V> folha) {
        proximaFolha = folha;
    }

    public void definirFolhaAnterior(NoFolha<T, V> folha) {
        folhaAnterior = folha;
    }

    @Override
    public boolean e_Folha() {
        return true;
    }
}