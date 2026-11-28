package grafos;

import estruturas.ListaEncadeada;
import estruturas.FilaEncadeada;

/**
 * Biblioteca genérica de grafos representados por listas de adjacências.
 * A configuração define se o grafo é direcionado e se possui pesos.
 * Espaço de armazenamento: O(V + E), com V vértices e E arestas.
 */
public class Grafo<T> {
    private final ListaEncadeada<Vertice<T>> vertices;
    private final boolean direcionado;
    private final boolean ponderado;

    public Grafo(boolean direcionado, boolean ponderado) {
        this.direcionado = direcionado;
        this.ponderado = ponderado;
        this.vertices = new ListaEncadeada<>(null, false);
    }

    public boolean isDirecionado() {
        return direcionado;
    }

    public boolean isPonderado() {
        return ponderado;
    }

    // Procura pelo valor armazenado (busca linear O(V)), não pela referência.
    public Vertice<T> buscarVertice(T valor) {
        for (Vertice<T> vertice : vertices) {
            if (vertice.getValor().equals(valor)) {
                return vertice;
            }
        }
        return null;
    }

    // O(V) para verificar duplicidade; a inserção no final da lista custa O(1).
    public boolean adicionarVertice(T valor) {
        if (valor == null || buscarVertice(valor) != null) {
            return false;
        }
        return vertices.adicionar(new Vertice<>(valor, vertices.quantidadeNos()));
    }

    // Permite consultar a lista sem expor seus métodos de alteração.
    public Iterable<Vertice<T>> getVertices() {
        return vertices::iterator;
    }

    public int quantidadeVertices() {
        return vertices.quantidadeNos();
    }

    /**
     * Adiciona uma conexão entre dois vértices existentes.
     * Retorna false se um vértice não existir, se a conexão já existir
     * ou se o peso informado não for finito em um grafo ponderado.
     * Grafos não ponderados utilizam peso unitário.
     * Custo O(V + grau de saída da origem), devido às buscas.
     */
    public boolean adicionarAresta(T origem, T destino, float peso) {
        Vertice<T> verticeOrigem = buscarVertice(origem);
        Vertice<T> verticeDestino = buscarVertice(destino);

        if (verticeOrigem == null || verticeDestino == null) {
            return false;
        }
        if (ponderado && !Float.isFinite(peso)) {
            return false;
        }
        if (verticeOrigem.buscarAresta(verticeDestino) != null) {
            return false;
        }

        float pesoAresta = ponderado ? peso : 1.0f;
        verticeOrigem.adicionarAresta(verticeDestino, pesoAresta);

        // Se a ligação vale nos dois sentidos, registramos também a volta.
        // Um laço precisa ser registrado apenas uma vez.
        if (!direcionado && verticeOrigem != verticeDestino) {
            verticeDestino.adicionarAresta(verticeOrigem, pesoAresta);
        }
        return true;
    }

    public Aresta<T> buscarAresta(T origem, T destino) {
        Vertice<T> verticeOrigem = buscarVertice(origem);
        Vertice<T> verticeDestino = buscarVertice(destino);

        if (verticeOrigem == null || verticeDestino == null) {
            return null;
        }
        return verticeOrigem.buscarAresta(verticeDestino);
    }

    public boolean removerAresta(T origem, T destino) {
        Vertice<T> verticeOrigem = buscarVertice(origem);
        Vertice<T> verticeDestino = buscarVertice(destino);

        if (verticeOrigem == null || verticeDestino == null
                || !verticeOrigem.removerAresta(verticeDestino)) {
            return false;
        }

        if (!direcionado && verticeOrigem != verticeDestino) {
            verticeDestino.removerAresta(verticeOrigem);
        }
        return true;
    }

    // O(V + E): remove o vértice, as conexões incidentes e reorganiza os índices.
    // As suas próprias conexões de saída deixam de integrar o grafo.
    public boolean removerVertice(T valor) {
        Vertice<T> removido = buscarVertice(valor);
        if (removido == null) {
            return false;
        }

        for (Vertice<T> vertice : vertices) {
            if (vertice != removido) {
                vertice.removerAresta(removido);
            }
        }
        vertices.remover(removido);
        removido.definirIndice(-1);

        // Mantém os índices consecutivos para os vetores de Dijkstra.
        int indice = 0;
        for (Vertice<T> vertice : vertices) {
            vertice.definirIndice(indice++);
        }
        return true;
    }

    // Cada ligação não direcionada (exceto laços) aparece duas vezes nas listas.
    public int quantidadeArestas() {
        int total = 0;
        int lacos = 0;

        for (Vertice<T> vertice : vertices) {
            total += vertice.quantidadeArestas();
            if (!direcionado && vertice.buscarAresta(vertice) != null) {
                lacos++;
            }
        }
        return direcionado ? total : (total - lacos) / 2 + lacos;
    }

    /**
     * Percorre somente os vértices alcançáveis a partir da origem informada.
     * A ordem considera a descoberta dos vizinhos, não o peso das arestas.
     * Pior caso O(V + E) em tempo e O(V) em espaço auxiliar.
     */
    public ListaEncadeada<T> caminharEmLargura(T origem) {
        Vertice<T> inicial = buscarVertice(origem);
        if (inicial == null) {
            throw new IllegalArgumentException("Vértice de origem inexistente.");
        }

        ListaEncadeada<T> resultado = new ListaEncadeada<>(null, false);
        FilaEncadeada<Vertice<T>> fila = new FilaEncadeada<>();
        limparMarcacoesBFS();

        try {
            inicial.visitadoBFS = true;
            fila.enfileirar(inicial);
            percorrerFila(fila, resultado);
            return resultado;
        } finally {
            limparMarcacoesBFS();
        }
    }

    /**
     * Percorre todos os vértices, inclusive os isolados e os que pertencem
     * a componentes desconexas. Em dígrafos, começa pelos vértices com
     * grau de recepção zero; depois percorre os que ainda não foram visitados.
     * Pior caso O(V + E) em tempo e O(V) em espaço auxiliar.
     */
    public ListaEncadeada<T> caminharEmLargura() {
        ListaEncadeada<T> resultado = new ListaEncadeada<>(null, false);
        FilaEncadeada<Vertice<T>> fila = new FilaEncadeada<>();
        limparMarcacoesBFS();

        try {
            if (direcionado) {
                // Identifica os vértices que possuem pelo menos uma aresta de entrada.
                for (Vertice<T> vertice : vertices) {
                    for (Aresta<T> aresta : vertice.getArestas()) {
                        aresta.getDestino().possuiEntradaBFS = true;
                    }
                }

                // Coloca todas as origens sem precedentes na fila.
                for (Vertice<T> vertice : vertices) {
                    if (!vertice.possuiEntradaBFS) {
                        vertice.visitadoBFS = true;
                        fila.enfileirar(vertice);
                    }
                }
                percorrerFila(fila, resultado);
            }

            // Em grafos não direcionados, começa aqui. Nos direcionados,
            // esta parte também cobre ciclos e regiões sem acesso às origens.
            for (Vertice<T> vertice : vertices) {
                if (!vertice.visitadoBFS) {
                    vertice.visitadoBFS = true;
                    fila.enfileirar(vertice);
                    percorrerFila(fila, resultado);
                }
            }
            return resultado;
        } finally {
            limparMarcacoesBFS();
        }
    }

    // O mesmo caminhamento é usado nas duas versões da busca.
    private void percorrerFila(FilaEncadeada<Vertice<T>> fila,
                               ListaEncadeada<T> resultado) {
        while (!fila.estaVazia()) {
            Vertice<T> atual = fila.desenfileirar();
            resultado.adicionar(atual.getValor());

            for (Aresta<T> aresta : atual.getArestas()) {
                Vertice<T> vizinho = aresta.getDestino();
                if (!vizinho.visitadoBFS) {
                    // Marca ao entrar na fila para não enfileirar o mesmo vértice duas vezes.
                    vizinho.visitadoBFS = true;
                    fila.enfileirar(vizinho);
                }
            }
        }
    }

    // As marcações são temporárias e não interferem nas próximas buscas.
    private void limparMarcacoesBFS() {
        for (Vertice<T> vertice : vertices) {
            vertice.visitadoBFS = false;
            vertice.possuiEntradaBFS = false;
        }
    }

    /**
     * Verifica ciclos por busca em profundidade, inclusive em componentes desconexas.
     * Estados: 0 = não visitado, 1 = em exploração, 2 = concluído.
     * Em grafos direcionados, um arco para um vértice em exploração indica ciclo.
     * Em grafos não direcionados, a ligação de volta ao pai não conta como ciclo.
     * Um laço é considerado ciclo. Tempo O(V + E); espaço auxiliar O(V).
     */
    public boolean possuiCiclo() {
        byte[] estados = new byte[quantidadeVertices()];
        for (Vertice<T> vertice : vertices) {
            if (estados[vertice.getIndice()] == 0 && detectarCiclo(vertice, -1, estados)) {
                return true;
            }
        }
        return false;
    }

    private boolean detectarCiclo(Vertice<T> atual, int pai, byte[] estados) {
        int indice = atual.getIndice();
        estados[indice] = 1;

        for (Aresta<T> aresta : atual.getArestas()) {
            Vertice<T> vizinho = aresta.getDestino();
            int destino = vizinho.getIndice();

            if (!direcionado && destino == pai) {
                continue; // A aresta inversa é a mesma ligação.
            }
            if (estados[destino] == 1 || (!direcionado && estados[destino] == 2)) {
                return true;
            }
            if (estados[destino] == 0 && detectarCiclo(vizinho, indice, estados)) {
                return true;
            }
        }

        estados[indice] = 2;
        return false;
    }

    // Exibe cada vértice e suas conexões diretas, sem executar algoritmos de busca.
    @Override
    public String toString() {
        StringBuilder resultado = new StringBuilder();

        for (Vertice<T> vertice : vertices) {
            if (resultado.length() > 0) {
                resultado.append("\n");
            }
            resultado.append(vertice.getValor()).append(": [");
            boolean primeiro = true;

            for (Aresta<T> aresta : vertice.getArestas()) {
                if (!primeiro) {
                    resultado.append(", ");
                }
                resultado.append(aresta.getDestino().getValor());
                if (ponderado) {
                    resultado.append(" (").append(aresta.getPeso()).append(")");
                }
                primeiro = false;
            }
            resultado.append("]");
        }
        return resultado.toString();
    }
}
