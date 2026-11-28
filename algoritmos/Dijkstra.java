package algoritmos;

import estruturas.ListaEncadeada;
import grafos.Aresta;
import grafos.Grafo;
import grafos.Vertice;

/**
 * Calcula caminhos mínimos em grafos com pesos não negativos.
 * Usa vetores e busca linear pelo próximo vértice de menor distância.
 * Uma execução: O(V² + E) em tempo e O(V) em espaço auxiliar.
 */
public final class Dijkstra {
    private Dijkstra() {
    }

    public static <T> ResultadoDijkstra<T> calcular(Grafo<T> grafo, T origem) {
        Vertice<T>[] vertices = prepararVertices(grafo);
        Vertice<T> inicial = grafo.buscarVertice(origem);
        if (inicial == null) {
            throw new IllegalArgumentException("Vértice de origem inexistente.");
        }
        return executar(vertices, inicial.getIndice());
    }

    /**
     * Executa Dijkstra uma vez a partir de cada ponto relevante.
     * O primeiro ponto é a origem e os seguintes são os locais de entrega.
     * Os caminhos podem passar por quaisquer vértices do grafo.
     * K pontos: O(K * (V² + E)) em tempo; O(KV + K²) para os resultados.
     */
    public static <T> TabelaCustos<T> calcularTabela(Grafo<T> grafo,
                                                     ListaEncadeada<T> pontos) {
        if (pontos == null || pontos.estaVazia()) {
            throw new IllegalArgumentException("Informe pelo menos o ponto de origem.");
        }
        Vertice<T>[] vertices = prepararVertices(grafo);
        int quantidade = pontos.quantidadeNos();
        int[] indices = new int[quantidade];
        boolean[] selecionados = new boolean[vertices.length];

        int posicao = 0;
        for (T ponto : pontos) {
            Vertice<T> vertice = grafo.buscarVertice(ponto);
            if (vertice == null) {
                throw new IllegalArgumentException("Ponto inexistente: " + ponto);
            }
            int indice = vertice.getIndice();
            if (selecionados[indice]) {
                throw new IllegalArgumentException("Ponto repetido: " + ponto);
            }
            selecionados[indice] = true;
            indices[posicao++] = indice;
        }

        @SuppressWarnings("unchecked")
        ResultadoDijkstra<T>[] resultados =
                (ResultadoDijkstra<T>[]) new ResultadoDijkstra<?>[quantidade];
        double[][] custos = new double[quantidade][quantidade];

        for (int i = 0; i < quantidade; i++) {
            // Uma execução por ponto, e não uma execução por par de pontos.
            resultados[i] = executar(vertices, indices[i]);
            for (int j = 0; j < quantidade; j++) {
                custos[i][j] = resultados[i].distanciaNoIndice(indices[j]);
            }
        }
        return new TabelaCustos<>(vertices, indices, resultados, custos);
    }

    // Monta o vetor de vértices e valida todas as arestas antes da busca.
    private static <T> Vertice<T>[] prepararVertices(Grafo<T> grafo) {
        if (grafo == null) {
            throw new IllegalArgumentException("Grafo não informado.");
        }

        @SuppressWarnings("unchecked")
        Vertice<T>[] vertices = (Vertice<T>[]) new Vertice<?>[grafo.quantidadeVertices()];

        for (Vertice<T> vertice : grafo.getVertices()) {
            vertices[vertice.getIndice()] = vertice;
            for (Aresta<T> aresta : vertice.getArestas()) {
                if (aresta.getPeso() < 0 || !Float.isFinite(aresta.getPeso())) {
                    throw new IllegalArgumentException(
                            "Dijkstra exige pesos finitos e não negativos: "
                            + aresta.getOrigem() + " -> " + aresta.getDestino());
                }
            }
        }
        return vertices;
    }

    private static <T> ResultadoDijkstra<T> executar(Vertice<T>[] vertices, int origem) {
        int n = vertices.length;
        double[] distancias = new double[n];
        int[] predecessores = new int[n];
        boolean[] visitados = new boolean[n];

        // Inicialmente, nenhum caminho é conhecido, exceto o da origem para ela mesma.
        for (int i = 0; i < n; i++) {
            distancias[i] = Double.POSITIVE_INFINITY;
            predecessores[i] = -1;
        }
        distancias[origem] = 0;

        for (int i = 0; i < n; i++) {
            int atual = selecionarMenorDistancia(distancias, visitados);
            if (atual == -1) {
                break; // Os vértices restantes são inalcançáveis.
            }
            visitados[atual] = true;

            // Relaxamento: verifica se passar pelo vértice atual melhora o caminho.
            for (Aresta<T> aresta : vertices[atual].getArestas()) {
                int destino = aresta.getDestino().getIndice();
                if (!visitados[destino]) {
                    double novaDistancia = distancias[atual] + aresta.getPeso();
                    if (novaDistancia < distancias[destino]) {
                        distancias[destino] = novaDistancia;
                        predecessores[destino] = atual;
                    }
                }
            }
        }
        return new ResultadoDijkstra<>(vertices, origem, distancias, predecessores);
    }

    // Seleciona o vértice não visitado de menor distância conhecida (O(V)).
    private static int selecionarMenorDistancia(double[] distancias, boolean[] visitados) {
        int escolhido = -1;
        double menor = Double.POSITIVE_INFINITY;

        for (int i = 0; i < distancias.length; i++) {
            if (!visitados[i] && distancias[i] < menor) {
                menor = distancias[i];
                escolhido = i;
            }
        }
        return escolhido;
    }
}
