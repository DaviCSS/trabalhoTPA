package grafos;

import estruturas.ListaEncadeada;

/**
 * Armazena um objeto genérico e a lista de arestas que saem do vértice.
 */
public class Vertice<T> {
    private final T valor;
    private int indice;
    private final ListaEncadeada<Aresta<T>> arestas;

    // Marcações temporárias da BFS, acessíveis somente ao pacote de grafos.
    boolean visitadoBFS;
    boolean possuiEntradaBFS;

    Vertice(T valor, int indice) {
        this.valor = valor;
        this.indice = indice;
        // A lista é desordenada: as arestas são inseridas no final.
        this.arestas = new ListaEncadeada<>(null, false);
    }

    public T getValor() {
        return valor;
    }

    // Posição atual do vértice nos vetores dos algoritmos.
    // Pode mudar quando outro vértice é removido do grafo.
    public int getIndice() {
        return indice;
    }

    void definirIndice(int indice) {
        this.indice = indice;
    }

    // Permite percorrer as arestas sem expor os métodos de alteração da lista.
    public Iterable<Aresta<T>> getArestas() {
        return arestas::iterator;
    }

    public int quantidadeArestas() {
        return arestas.quantidadeNos();
    }

    // Procura uma conexão de saída pelo vértice de destino.
    Aresta<T> buscarAresta(Vertice<T> destino) {
        for (Aresta<T> aresta : arestas) {
            if (aresta.getDestino() == destino) {
                return aresta;
            }
        }
        return null;
    }

    // Somente o pacote de grafos pode alterar as conexões.
    void adicionarAresta(Vertice<T> destino, float peso) {
        arestas.adicionar(new Aresta<>(this, destino, peso));
    }

    boolean removerAresta(Vertice<T> destino) {
        Aresta<T> aresta = buscarAresta(destino);
        return aresta != null && arestas.remover(aresta);
    }

    @Override
    public String toString() {
        return String.valueOf(valor);
    }
}
