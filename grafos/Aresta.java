package grafos;

/**
 * Representa uma ligação entre dois vértices e seu peso.
 * Em um grafo não direcionado, cada ligação é armazenada nos dois sentidos.
 */
public class Aresta<T> {
    private final Vertice<T> origem;
    private final Vertice<T> destino;
    private final float peso;

    Aresta(Vertice<T> origem, Vertice<T> destino, float peso) {
        this.origem = origem;
        this.destino = destino;
        this.peso = peso;
    }

    public Vertice<T> getOrigem() {
        return origem;
    }

    public Vertice<T> getDestino() {
        return destino;
    }

    public float getPeso() {
        return peso;
    }
}
