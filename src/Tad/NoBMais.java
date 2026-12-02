package Tad;

/**
 *
 * @author Dercio C Custodio
 * @param <T>
 * @param <V>
 */
public abstract class NoBMais<T extends Comparable<T>, V> {

    public Object[] chaves;
    public int quantidadeChaves;
    public NoInterno<T, V> pai;
    public int ordem;

    public NoBMais(int ordem) {
        this.ordem = ordem;
        this.chaves = new Object[ordem];
        this.quantidadeChaves = 0;
        this.pai = null;
    }

    public T obterChave(int indice) {
        return (T) chaves[indice];
    }

    public int obterQuantidadeChaves() {
        return quantidadeChaves;
    }

    public NoInterno<T, V> obterPai() {
        return pai;
    }

    public void definirPai(NoInterno<T, V> pai) {
        this.pai = pai;
    }

    public boolean estaVazio() {
        return quantidadeChaves == 0;
    }

    public abstract boolean e_Folha();
}