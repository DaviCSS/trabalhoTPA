package testes;

import grafos.Aresta;
import grafos.Grafo;
import grafos.Vertice;

public class TesteGrafo {
    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    public static void main(String[] args) {
        testarDirecionadoPonderado();
        testarNaoDirecionadoPonderado();
        testarNaoPonderados();
        System.out.println("OK: testes de grafos concluídos.");
    }

    private static void testarDirecionadoPonderado() {
        Grafo<String> grafo = new Grafo<>(true, true);

        verificar(grafo.quantidadeVertices() == 0, "Grafo deve iniciar vazio");
        verificar(grafo.adicionarVertice("A"), "Adicionar A");
        verificar(grafo.adicionarVertice("B"), "Adicionar B");
        verificar(grafo.adicionarVertice("C"), "Adicionar C");
        verificar(grafo.adicionarVertice("D"), "Adicionar D isolado");
        verificar(!grafo.adicionarVertice(new String("A")), "Não aceitar A duplicado");
        verificar(!grafo.adicionarVertice(null), "Não aceitar vértice nulo");
        verificar(grafo.quantidadeVertices() == 4, "Quantidade de vértices");

        verificar(grafo.adicionarAresta("A", "B", 4.5f), "A -> B");
        verificar(grafo.adicionarAresta("A", "C", 2f), "A -> C");
        verificar(grafo.adicionarAresta("C", "B", 1f), "C -> B");
        verificar(grafo.adicionarAresta("B", "A", 8f), "B -> A independente");
        verificar(!grafo.adicionarAresta("A", "B", 9f), "Não duplicar aresta");
        verificar(!grafo.adicionarAresta("A", "X", 1f), "Destino não cadastrado");
        verificar(!grafo.adicionarAresta("X", "A", 1f), "Origem não cadastrada");
        verificar(!grafo.adicionarAresta("B", "C", Float.NaN), "Não aceitar NaN");
        verificar(!grafo.adicionarAresta("B", "C", Float.POSITIVE_INFINITY),
                "Não aceitar peso infinito");

        Aresta<String> ab = grafo.buscarAresta("A", "B");
        verificar(ab.getPeso() == 4.5f, "Peso original preservado");
        verificar(ab.getOrigem() == grafo.buscarVertice("A"), "Origem da aresta");
        verificar(ab.getDestino() == grafo.buscarVertice("B"), "Destino da aresta");
        verificar(grafo.buscarAresta("B", "A").getPeso() == 8f, "Pesos por sentido");
        verificar(grafo.buscarAresta("C", "A") == null, "Não criar aresta inversa");
        verificar(grafo.buscarVertice("D").quantidadeArestas() == 0, "Vértice isolado");
        verificar(grafo.quantidadeArestas() == 4, "Quantidade de arestas");

        StringBuilder ordem = new StringBuilder();
        for (Vertice<String> vertice : grafo.getVertices()) {
            ordem.append(vertice.getValor());
        }
        verificar("ABCD".contentEquals(ordem), "Percorrer vértices");
        verificar(grafo.toString().contains("D: []"), "Exibir vértice isolado");

        // A biblioteca aceita pesos negativos finitos; Dijkstra deverá rejeitá-los.
        verificar(grafo.adicionarAresta("B", "C", -1f), "Peso negativo em grafo genérico");
        verificar(grafo.adicionarAresta("C", "C", 0f), "Laço com peso zero");

        verificar(grafo.removerAresta("A", "B"), "Remover A -> B");
        verificar(grafo.buscarAresta("B", "A") != null, "Preservar B -> A");
        verificar(grafo.removerVertice("C"), "Remover C");
        verificar(grafo.buscarVertice("C") == null, "C removido");
        verificar(grafo.buscarVertice("A").quantidadeArestas() == 0, "Remover A -> C");
        verificar(grafo.buscarVertice("B").quantidadeArestas() == 1, "Remover B -> C");
        verificar(grafo.quantidadeArestas() == 1, "Apenas B -> A permanece");
        verificar(!grafo.removerVertice("C"), "Remover vértice inexistente");
    }

    private static void testarNaoDirecionadoPonderado() {
        Grafo<Integer> grafo = new Grafo<>(false, true);
        grafo.adicionarVertice(1);
        grafo.adicionarVertice(2);
        grafo.adicionarVertice(3);

        verificar(grafo.adicionarAresta(1, 2, 3f), "Ligação 1 - 2");
        verificar(grafo.buscarAresta(2, 1).getPeso() == 3f, "Conexão nos dois sentidos");
        verificar(!grafo.adicionarAresta(2, 1, 5f), "Não duplicar ligação inversa");
        verificar(grafo.adicionarAresta(2, 3, 7f), "Ligação 2 - 3");
        verificar(grafo.adicionarAresta(2, 2, 1f), "Laço em 2");
        verificar(grafo.quantidadeArestas() == 3, "Contar cada ligação uma vez");
        verificar(grafo.buscarVertice(2).quantidadeArestas() == 3, "Laço registrado uma vez");

        verificar(grafo.removerAresta(2, 1), "Remover ligação");
        verificar(grafo.buscarAresta(1, 2) == null, "Remover nos dois sentidos");
        verificar(grafo.removerVertice(2), "Remover vértice");
        verificar(grafo.quantidadeArestas() == 0, "Remover conexões incidentes");
        verificar(grafo.buscarVertice(3).quantidadeArestas() == 0, "Sem ligação pendente");
    }

    private static void testarNaoPonderados() {
        for (boolean direcionado : new boolean[] {true, false}) {
            Grafo<String> grafo = new Grafo<>(direcionado, false);
            grafo.adicionarVertice("A");
            grafo.adicionarVertice("B");

            verificar(grafo.isDirecionado() == direcionado, "Configuração de direção");
            verificar(!grafo.isPonderado(), "Configuração de peso");
            verificar(grafo.adicionarAresta("A", "B", 10f), "Adicionar ligação");
            verificar(grafo.buscarAresta("A", "B").getPeso() == 1f, "Peso unitário");
            verificar((grafo.buscarAresta("B", "A") == null) == direcionado, "Direção");
            verificar(grafo.quantidadeArestas() == 1, "Uma ligação");
        }
    }
}
