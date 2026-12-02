package Tad;

import java.util.List;

/**
 *
 * @author Dercio C Custodio
 * @param <T>
 * @param <V>
 */
public interface IArvoreBMais<T, V> {
    void inserir(T chave, V valor);
    V pesquisar(T chave);
    boolean remover(T chave);
    boolean contem(T chave);
    boolean estaVazia();
    int tamanho();
    void limpar();
    V primeiro();
    V ultimo();
    List<V> listar();
    void PesquisaIntervalo(T chaveInicial, T chaveFinal);
    void imprimirEstrutura();
    int altura();
}