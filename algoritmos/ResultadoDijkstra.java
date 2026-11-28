package algoritmos;

import estruturas.ListaEncadeada;
import grafos.Vertice;

/**
 * Guarda o resultado de uma execução: distâncias e predecessores.
 * Os índices referem-se à ordem dos vértices no momento da execução.
 */
public final class ResultadoDijkstra<T> {
    private final Vertice<T>[] vertices;
    private final int origem;
    private final double[] distancias;
    private final int[] predecessores;

    ResultadoDijkstra(Vertice<T>[] vertices, int origem,
                      double[] distancias, int[] predecessores) {
        this.vertices = vertices;
        this.origem = origem;
        this.distancias = distancias;
        this.predecessores = predecessores;
    }

    public T getOrigem() {
        return vertices[origem].getValor();
    }

    public double getDistancia(T destino) {
        return distanciaNoIndice(buscarIndice(destino));
    }

    public boolean alcancavel(T destino) {
        return Double.isFinite(getDistancia(destino));
    }

    // A origem e os vértices inalcançáveis não possuem predecessor.
    public T getPredecessor(T destino) {
        int anterior = predecessores[buscarIndice(destino)];
        return anterior == -1 ? null : vertices[anterior].getValor();
    }

    // Retorna o caminho da origem até o destino, ou uma lista vazia se inalcançável.
    public ListaEncadeada<T> getCaminho(T destino) {
        return caminhoNoIndice(buscarIndice(destino));
    }

    private int buscarIndice(T valor) {
        for (int i = 0; i < vertices.length; i++) {
            if (vertices[i].getValor().equals(valor)) {
                return i;
            }
        }
        throw new IllegalArgumentException("Vértice inexistente no resultado: " + valor);
    }

    double distanciaNoIndice(int destino) {
        return distancias[destino];
    }

    ListaEncadeada<T> caminhoNoIndice(int destino) {
        ListaEncadeada<T> caminho = new ListaEncadeada<>(null, false);
        if (!Double.isFinite(distancias[destino])) {
            return caminho;
        }

        // Os predecessores levam do destino de volta à origem.
        int[] inverso = new int[vertices.length];
        int quantidade = 0;
        int atual = destino;

        while (atual != -1) {
            inverso[quantidade++] = atual;
            atual = predecessores[atual];
        }

        // Inverte essa sequência para apresentar o caminho na direção correta.
        for (int i = quantidade - 1; i >= 0; i--) {
            caminho.adicionar(vertices[inverso[i]].getValor());
        }
        return caminho;
    }
}
