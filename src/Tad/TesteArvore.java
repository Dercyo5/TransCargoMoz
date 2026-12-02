package Tad;

/**
 *
 * @author Dercio C Custodio
 */
public class TesteArvore {
    public static void main(String[] args) {
        IArvoreBMais<Integer, String> arv = new ArvoreBMais<>(4);

        for (int i = 1; i <= 15; i++) {
            arv.inserir(i, "V" + i);
            arv.imprimirEstrutura();
            System.out.println("");
            System.out.println("");
        }
        
        System.out.println("--- Apos inserir 1..15 ---");
        arv.imprimirEstrutura();

        System.out.println("Pesquisar 7: " + arv.pesquisar(7));
        System.out.println("Intervalo [5,10]: " );
        //arv.intervalo(5, 10));

        int[] apagar = {3, 4, 5, 1, 2, 15, 14, 8};
        for (int k : apagar) {
            arv.remover(k);
            System.out.println("\n--- Removeu " + k + " ---");
            arv.imprimirEstrutura();
            System.out.println("");
            System.out.println("");
        }

        //System.out.println("\nTodos: " + arv.listar());
        System.out.println("Tamanho: " + arv.tamanho());
        System.out.println("Altura: "+ arv.altura());
    }
}