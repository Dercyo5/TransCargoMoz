package Tad;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Dercio C Custodio
 * @param <T>
 * @param <V>
 */

public class ArvoreBMais<T extends Comparable<T>, V> implements IArvoreBMais<T, V> {

    private NoBMais<T, V> raiz;
    private final int ordem;
    private int quantidadeElementos;

    public ArvoreBMais(int ordem) {

        if (ordem < 3) {
            throw new IllegalArgumentException("A ordem deve ser igual ou superior a 3.");
        }

        this.ordem = ordem;
        this.raiz = null;
        this.quantidadeElementos = 0;
    }

    @Override
    public void inserir(T chave, V valor) {
        if (chave == null || valor == null) {
            throw new IllegalArgumentException("A chave e o valor nao podem ser nulos.");
        }

        // Criar a primeira folha
        if (raiz == null) {
            NoFolha<T, V> novaFolha = new NoFolha<>(ordem);

            novaFolha.chaves[0] = chave;
            novaFolha.valores[0] = valor;
            novaFolha.quantidadeChaves = 1;

            raiz = novaFolha;
            quantidadeElementos++;

            return;
        }

        // Localizar a folha de destino
        NoFolha<T, V> folha = localizarFolha(chave);

        int posicao = 0;

        while (posicao < folha.quantidadeChaves && chave.compareTo( folha.obterChave(posicao)) > 0) {
            posicao++;
        }

        // Nao permitir chaves duplicadas
        if (posicao < folha.quantidadeChaves && chave.compareTo(folha.obterChave(posicao) ) == 0) {
            throw new IllegalArgumentException("A chave ja existe na arvore." );
        }

        // Deslocar as chaves e valores
        for (int i = folha.quantidadeChaves; i > posicao; i--) {
            folha.chaves[i] = folha.chaves[i - 1];
            folha.valores[i] = folha.valores[i - 1];
        }

        // Inserir a nova associacao
        folha.chaves[posicao] = chave;
        folha.valores[posicao] = valor;

        folha.quantidadeChaves++;
        quantidadeElementos++;

        // Verificar overflow
        if (folha.quantidadeChaves == ordem) {
            dividirFolha(folha);
        }
    }

    private NoFolha<T, V> localizarFolha(T chave) {
        NoBMais<T, V> noAtual = raiz;

        while (!noAtual.e_Folha()) {
            NoInterno<T, V> noInterno = (NoInterno<T, V>) noAtual;

            int indiceFilho = 0;

            while (indiceFilho < noInterno.quantidadeChaves && chave.compareTo(noInterno.obterChave(indiceFilho)) >= 0) {
                indiceFilho++;
            }

            noAtual = noInterno.obterFilho(indiceFilho);
        }

        return (NoFolha<T, V>) noAtual;
    }

    private void dividirFolha(NoFolha<T, V> folha) {
        NoFolha<T, V> novaFolha = new NoFolha<>(ordem);

        int total = folha.quantidadeChaves;
        int quantidadeEsquerda = total / 2;
        int quantidadeDireita = total - quantidadeEsquerda;

        // Transferir os elementos da direita
        for (int i = 0; i < quantidadeDireita; i++) {
            int origem = quantidadeEsquerda + i;

            novaFolha.chaves[i] = folha.chaves[origem];
            novaFolha.valores[i] = folha.valores[origem];

            folha.chaves[origem] = null;
            folha.valores[origem] = null;
        }

        folha.quantidadeChaves = quantidadeEsquerda;
        novaFolha.quantidadeChaves = quantidadeDireita;

        // Actualizar as ligacoes entre folhas
        NoFolha<T, V> folhaSeguinte = folha.proximaFolha;

        novaFolha.proximaFolha = folhaSeguinte;
        novaFolha.folhaAnterior = folha;

        if (folhaSeguinte != null) {
            folhaSeguinte.folhaAnterior = novaFolha;
        }

        folha.proximaFolha = novaFolha;

        // A primeira chave da nova folha e separadora
        T chaveSeparadora = novaFolha.obterChave(0);

        inserirNoPai(folha, chaveSeparadora, novaFolha);
    }

    private void inserirNoPai(NoBMais<T, V> filhoEsquerdo, T chaveSeparadora, NoBMais<T, V> filhoDireito) {

        NoBMais<T, V> noEsquerdo = filhoEsquerdo;
        NoBMais<T, V> noDireito = filhoDireito;
        T chavePromovida = chaveSeparadora;

        // Propagacao iterativa das divisoes
        while (true) {
            NoInterno<T, V> pai = noEsquerdo.pai;

            // Nao existe pai: criar uma nova raiz
            if (pai == null) {
                NoInterno<T, V> novaRaiz = new NoInterno<>(ordem);

                novaRaiz.chaves[0] = chavePromovida;
                novaRaiz.quantidadeChaves = 1;

                novaRaiz.definirFilho(0, noEsquerdo);
                novaRaiz.definirFilho(1, noDireito);

                raiz = novaRaiz;

                return;
            }

            // Localizar a posicao do filho esquerdo
            int indiceFilho = 0;

            while (indiceFilho <= pai.quantidadeChaves && pai.filhos[indiceFilho] != noEsquerdo) {
                indiceFilho++;
            }

            if (indiceFilho > pai.quantidadeChaves) {
                throw new IllegalStateException("Nao foi possivel localizar o filho no pai.");
            }

            // Abrir espaco para a chave
            for (int i = pai.quantidadeChaves; i > indiceFilho; i--) {
                pai.chaves[i] = pai.chaves[i - 1];
            }

            // Abrir espaco para o novo filho
            for (int i = pai.quantidadeChaves + 1; i > indiceFilho + 1; i--) {
                pai.filhos[i] = pai.filhos[i - 1];
            }

            pai.chaves[indiceFilho] = chavePromovida;
            pai.filhos[indiceFilho + 1] = noDireito;

            noDireito.definirPai(pai);

            pai.quantidadeChaves++;

            // Nao houve overflow
            if (pai.quantidadeChaves < ordem) {
                return;
            }

            // Dividir o no interno
            NoInterno<T, V> novoNo = new NoInterno<>(ordem);

            int indicePromocao = pai.quantidadeChaves / 2;

            chavePromovida = pai.obterChave(indicePromocao);

            int quantidadeDireita = pai.quantidadeChaves - indicePromocao - 1;

            // Copiar chaves para o novo no
            for (int i = 0; i < quantidadeDireita; i++) {
                int origem = indicePromocao + 1 + i;

                novoNo.chaves[i] = pai.chaves[origem];
                pai.chaves[origem] = null;
            }

            // Copiar filhos para o novo no
            for (int i = 0; i <= quantidadeDireita; i++) {

                int origem = indicePromocao + 1 + i;

                NoBMais<T, V> filho = pai.filhos[origem];

                novoNo.filhos[i] = filho;

                if (filho != null) {
                    filho.definirPai(novoNo);
                }

                pai.filhos[origem] = null;
            }

            novoNo.quantidadeChaves = quantidadeDireita;

            // Remover a chave promovida do no esquerdo
            pai.chaves[indicePromocao] = null;

            pai.quantidadeChaves = indicePromocao;

            // Continuar a propagacao para o nivel superior
            noEsquerdo = pai;
            noDireito = novoNo;
        }
    }

    @Override
    public V pesquisar(T chave) {

        if (chave == null || raiz == null) {
            return null;
        }

        NoFolha<T, V> folha = localizarFolha(chave);

        for (int i = 0; i < folha.quantidadeChaves; i++) {
            int comparacao = chave.compareTo(folha.obterChave(i));

            if (comparacao == 0) {
                return folha.obterValor(i);
            }

            if (comparacao < 0) {
                break;
            }
        }

        return null;
    }

    @Override
    public boolean contem(T chave) {
        return pesquisar(chave) != null;
    }

    @Override
    public V primeiro() {
        if (raiz == null) {
            return null;
        }

        NoBMais<T, V> noAtual = raiz;

        while (!noAtual.e_Folha()) {

            NoInterno<T, V> interno = (NoInterno<T, V>) noAtual;
            noAtual = interno.filhos[0];
        }

        NoFolha<T, V> folha = (NoFolha<T, V>) noAtual;

        return folha.obterValor(0);
    }

    @Override
    public V ultimo() {

        if (raiz == null) {
            return null;
        }

        NoBMais<T, V> noAtual = raiz;

        while (!noAtual.e_Folha()) {

            NoInterno<T, V> interno = (NoInterno<T, V>) noAtual;

            noAtual = interno.filhos[interno.quantidadeChaves];
        }

        NoFolha<T, V> folha = (NoFolha<T, V>) noAtual;

        return folha.obterValor(folha.quantidadeChaves - 1);
    }

    @Override
    public List<V> listar() {
        List<V> resultado = new ArrayList<>();
        
        if (raiz == null) {
            return resultado; // lista vazia
        }

        NoBMais<T, V> noAtual = raiz;

        // Encontrar a folha mais a esquerda
        while (!noAtual.e_Folha()) {

            NoInterno<T, V> interno = (NoInterno<T, V>) noAtual;
            noAtual = interno.filhos[0];
        }

        NoFolha<T, V> folha = (NoFolha<T, V>) noAtual;

        // Percorrer todas as folhas
        while (folha != null) {
            for (int i = 0; i < folha.quantidadeChaves; i++) {
                resultado.add(folha.obterValor(i));
                //System.out.println(folha.obterChave(i) + " -> "+ folha.obterValor(i));
            }

            folha = folha.proximaFolha;
        }
        
        return resultado;
    }
    
    @Override
    public void PesquisaIntervalo(T chaveInicial, T chaveFinal) {

        if (chaveInicial == null || chaveFinal == null) {
            throw new IllegalArgumentException("As chaves do intervalo nao podem ser nulas.");
        }

        if (chaveInicial.compareTo(chaveFinal) > 0) {
            throw new IllegalArgumentException("Intervalo invalido.");
        }

        if (raiz == null) {
            return;
        }

        NoFolha<T, V> folha = localizarFolha(chaveInicial);

        while (folha != null) {

            for (int i = 0; i < folha.quantidadeChaves; i++) {

                T chaveAtual = folha.obterChave(i);

                if (chaveAtual.compareTo(chaveInicial) < 0) {
                    continue;
                }

                if (chaveAtual.compareTo(chaveFinal) > 0) {
                    return;
                }

                System.out.println(chaveAtual + " -> " + folha.obterValor(i));
            }

            folha = folha.proximaFolha;
        }
    }

    @Override
    public boolean remover(T chave) {

        if (chave == null || !contem(chave)) {
            return false;
        }

        // Guardar temporariamente as associacoes
        Object[] chavesAntigas = new Object[quantidadeElementos];

        Object[] valoresAntigos = new Object[quantidadeElementos];

        int indice = 0;

        NoBMais<T, V> noAtual = raiz;

        while (!noAtual.e_Folha()) {

            NoInterno<T, V> interno = (NoInterno<T, V>) noAtual;
            noAtual = interno.filhos[0];
        }

        NoFolha<T, V> folha = (NoFolha<T, V>) noAtual;

        while (folha != null) {

            for (int i = 0; i < folha.quantidadeChaves; i++) {

                T chaveAtual = folha.obterChave(i);

                if (chave.compareTo(chaveAtual) != 0) {

                    chavesAntigas[indice] = chaveAtual;
                    valoresAntigos[indice] = folha.obterValor(i);

                    indice++;
                }
            }

            folha = folha.proximaFolha;
        }

        // Reconstruir a arvore sem a chave removida
        limpar();

        for (int i = 0; i < indice; i++) {

            T chaveAntiga = (T) chavesAntigas[i];

            V valorAntigo = (V) valoresAntigos[i];

            inserir(chaveAntiga, valorAntigo);
        }

        return true;
    }

    @Override
    public int tamanho() {
        return quantidadeElementos;
    }

    @Override
    public boolean estaVazia() {
        return raiz == null;
    }

    @Override
    public void limpar() {
        raiz = null;
        quantidadeElementos = 0;
    }

    public int obterOrdem() {
        return ordem;
    }
    
    @Override
    public void imprimirEstrutura() {
        if(raiz == null){
            return;
        }
        
        imprimirRec(raiz, 0);
    }

    private void imprimirRec(NoBMais<T, V> no, int nivel) {
        String espaco = "";
        
        for (int i = 0; i < nivel; i++){
            espaco += "    ";
        }
        String linha = espaco + (no.e_Folha() ? "Folha [" : "Interno [");
        
        for (int i = 0; i < no.quantidadeChaves; i++) {
            linha += no.obterChave(i);
            if (i < no.quantidadeChaves - 1){ 
                linha += " | ";
            }
        }
        System.out.println(linha + "]");
        
        if (!no.e_Folha()) {
            NoInterno<T, V> interno = (NoInterno<T, V>) no;
            
            for (int i = 0; i <= interno.quantidadeChaves; i++) {
                imprimirRec(interno.obterFilho(i), nivel + 1);
            }
        }
    }

    @Override
    public int altura() {
        if(raiz == null){
            return 0;
        }
        
        int altura =0;
        NoBMais<T, V> atual = raiz;
        
        while(!atual.e_Folha()){
            altura++;
            
            NoInterno<T, V> interno = (NoInterno<T, V>) atual;
            
            atual = interno.obterFilho(0);
        }
        
        return altura+1;
    }
}