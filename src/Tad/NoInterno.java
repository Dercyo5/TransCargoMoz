package Tad;

/**
 *
 * @author Dercio C Custodio
 * @param <T>
 * @param <V>
 */

public class NoInterno<T extends Comparable<T>, V> extends NoBMais<T, V> {

    public NoBMais<T, V>[] filhos;

    public NoInterno(int ordem) {
        super(ordem);

        filhos = (NoBMais<T, V>[]) new NoBMais[ordem + 1];
    }

    public NoBMais<T, V> obterFilho(int indice) {
        return filhos[indice];
    }

    public void definirFilho(int indice, NoBMais<T, V> filho) {
        filhos[indice] = filho;

        if (filho != null) {
            filho.definirPai(this);
        }
    }

    @Override
    public boolean e_Folha() {
        return false;
    }
}