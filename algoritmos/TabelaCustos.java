package algoritmos;

import estruturas.ListaEncadeada;
import grafos.Vertice;

/**
 * Matriz de custos mínimos entre os pontos relevantes para as entregas.
 * A posição zero representa a origem; as demais representam as entregas.
 */
public final class TabelaCustos<T> {
    private final Vertice<T>[] vertices;
    private final int[] indices;
    private final ResultadoDijkstra<T>[] resultados;
    private final double[][] custos;

    TabelaCustos(Vertice<T>[] vertices, int[] indices,
                 ResultadoDijkstra<T>[] resultados, double[][] custos) {
        this.vertices = vertices;
        this.indices = indices;
        this.resultados = resultados;
        this.custos = custos;
    }

    public int quantidadePontos() {
        return indices.length;
    }

    public T getPonto(int posicao) {
        return vertices[indices[posicao]].getValor();
    }

    // O acesso direto à matriz permite calcular o custo de uma rota em O(1) por trecho.
    public double getCusto(int origem, int destino) {
        return custos[origem][destino];
    }

    public boolean temCaminho(int origem, int destino) {
        return Double.isFinite(getCusto(origem, destino));
    }

    public ListaEncadeada<T> getCaminho(int origem, int destino) {
        return resultados[origem].caminhoNoIndice(indices[destino]);
    }
}
