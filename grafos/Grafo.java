package grafos;

import estruturas.ListaEncadeada;

/**
 * Biblioteca genérica de grafos representados por listas de adjacências.
 * A configuração define se o grafo é direcionado e se possui pesos.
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

    // Procura o vértice pelo valor armazenado, e não pela referência do objeto.
    public Vertice<T> buscarVertice(T valor) {
        for (Vertice<T> vertice : vertices) {
            if (vertice.getValor().equals(valor)) {
                return vertice;
            }
        }
        return null;
    }

    // Não permite valores nulos nem vértices duplicados.
    public boolean adicionarVertice(T valor) {
        if (valor == null || buscarVertice(valor) != null) {
            return false;
        }
        return vertices.adicionar(new Vertice<>(valor));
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

    // Remove o vértice e as conexões que apontam para ele.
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
        return vertices.remover(removido);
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
