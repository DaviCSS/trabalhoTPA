package testes;

import algoritmos.Dijkstra;
import algoritmos.ResultadoDijkstra;
import algoritmos.TabelaCustos;
import estruturas.ListaEncadeada;
import grafos.Grafo;

public class TesteDijkstra {
    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    private static void verificarDistancia(double esperado, double obtido) {
        verificar(Double.compare(esperado, obtido) == 0,
                "Distância esperada: " + esperado + "; obtida: " + obtido);
    }

    private static <T> void verificarCaminho(ListaEncadeada<T> caminho, T[] esperado) {
        verificar(caminho.quantidadeNos() == esperado.length, "Tamanho do caminho");
        int i = 0;
        for (T valor : caminho) {
            verificar(valor.equals(esperado[i++]), "Ordem do caminho");
        }
    }

    private static void verificarRejeicao(Runnable operacao) {
        boolean rejeitou = false;
        try {
            operacao.run();
        } catch (IllegalArgumentException e) {
            rejeitou = true;
        }
        verificar(rejeitou, "Entrada inválida deveria ser rejeitada");
    }

    public static void main(String[] args) {
        testarCaminhosETabela();
        testarPesosDecimaisEZeros();
        testarEntradasInvalidas();
        System.out.println("OK: testes de Dijkstra concluídos.");
    }

    private static void testarCaminhosETabela() {
        Grafo<String> grafo = new Grafo<>(true, true);
        for (String valor : new String[] {"A", "X", "B", "C", "D"}) {
            grafo.adicionarVertice(valor);
        }
        grafo.adicionarAresta("A", "B", 10);
        grafo.adicionarAresta("A", "X", 2);
        grafo.adicionarAresta("X", "B", 3);
        grafo.adicionarAresta("B", "C", 4);
        grafo.adicionarAresta("C", "A", 1);

        ResultadoDijkstra<String> resultado = Dijkstra.calcular(grafo, "A");
        verificar("A".equals(resultado.getOrigem()), "Origem");
        verificarDistancia(0, resultado.getDistancia("A"));
        verificarDistancia(5, resultado.getDistancia("B"));
        verificarDistancia(9, resultado.getDistancia("C"));
        verificarDistancia(Double.POSITIVE_INFINITY, resultado.getDistancia("D"));
        verificar("X".equals(resultado.getPredecessor("B")), "Predecessor de B");
        verificar(resultado.getPredecessor("A") == null, "Origem sem predecessor");
        verificar(resultado.getPredecessor("D") == null, "D inalcançável");
        verificar(!resultado.alcancavel("D"), "D inalcançável");
        verificar(resultado.alcancavel("B"), "B alcançável");
        verificarCaminho(resultado.getCaminho("B"), new String[] {"A", "X", "B"});
        verificarCaminho(resultado.getCaminho("C"), new String[] {"A", "X", "B", "C"});
        verificarCaminho(resultado.getCaminho("A"), new String[] {"A"});
        verificar(resultado.getCaminho("D").estaVazia(), "Sem caminho para D");

        ListaEncadeada<String> pontos = new ListaEncadeada<>(null, false);
        pontos.adicionar("A");
        pontos.adicionar("B");
        pontos.adicionar("C");
        TabelaCustos<String> tabela = Dijkstra.calcularTabela(grafo, pontos);
        double[][] esperado = {{0, 5, 9}, {5, 0, 4}, {1, 6, 0}};
        verificar(tabela.quantidadePontos() == 3, "Quantidade de pontos");
        verificar("A".equals(tabela.getPonto(0)) && "C".equals(tabela.getPonto(2)),
                "Ordem dos pontos");
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                verificarDistancia(esperado[i][j], tabela.getCusto(i, j));
            }
        }
        verificarCaminho(tabela.getCaminho(2, 1), new String[] {"C", "A", "X", "B"});

        pontos.adicionar("D");
        TabelaCustos<String> comIsolado = Dijkstra.calcularTabela(grafo, pontos);
        verificar(!comIsolado.temCaminho(0, 3), "Não há caminho de A para D");
        verificar(!comIsolado.temCaminho(3, 0), "Não há caminho de D para A");
        verificar(comIsolado.getCaminho(0, 3).estaVazia(), "Trecho inviável");
        verificarDistancia(0, comIsolado.getCusto(3, 3));

        // A remoção reorganiza os índices; novos cálculos continuam funcionando.
        grafo.removerVertice("X");
        grafo.adicionarVertice("E");
        grafo.adicionarAresta("A", "E", 1);
        grafo.adicionarAresta("E", "B", 2);
        verificarDistancia(3, Dijkstra.calcular(grafo, "A").getDistancia("B"));
        // O resultado antigo continua representando a execução original.
        verificarDistancia(5, tabela.getCusto(0, 1));
        verificarCaminho(tabela.getCaminho(0, 1), new String[] {"A", "X", "B"});
    }

    private static void testarPesosDecimaisEZeros() {
        Grafo<Integer> grafo = new Grafo<>(false, true);
        for (int valor : new int[] {1, 2, 3}) {
            grafo.adicionarVertice(valor);
        }
        grafo.adicionarAresta(1, 2, 2.5f);
        grafo.adicionarAresta(2, 3, 0);
        grafo.adicionarAresta(1, 3, 4.5f);
        ResultadoDijkstra<Integer> resultado = Dijkstra.calcular(grafo, 3);
        verificarDistancia(2.5, resultado.getDistancia(1));
        verificarCaminho(resultado.getCaminho(1), new Integer[] {3, 2, 1});

        Grafo<String> grande = new Grafo<>(true, true);
        grande.adicionarVertice("A");
        grande.adicionarVertice("B");
        grande.adicionarVertice("C");
        grande.adicionarAresta("A", "B", Float.MAX_VALUE);
        grande.adicionarAresta("B", "C", Float.MAX_VALUE);
        verificarDistancia(2.0 * Float.MAX_VALUE,
                Dijkstra.calcular(grande, "A").getDistancia("C"));
    }

    private static void testarEntradasInvalidas() {
        Grafo<String> grafo = new Grafo<>(true, true);
        grafo.adicionarVertice("A");
        grafo.adicionarVertice("B");
        grafo.adicionarVertice("C");
        verificarRejeicao(() -> Dijkstra.calcular(grafo, "Z"));
        verificarRejeicao(() -> Dijkstra.calcular(grafo, "A").getDistancia("Z"));
        verificarRejeicao(() -> Dijkstra.calcularTabela(grafo, new ListaEncadeada<>(null, false)));
        ListaEncadeada<String> pontos = new ListaEncadeada<>(null, false);
        pontos.adicionar("A");
        pontos.adicionar("Z");
        verificarRejeicao(() -> Dijkstra.calcularTabela(grafo, pontos));
        pontos.remover("Z");
        pontos.adicionar("A");
        verificarRejeicao(() -> Dijkstra.calcularTabela(grafo, pontos));

        // Mesmo uma aresta negativa fora da região alcançável é rejeitada.
        grafo.adicionarAresta("B", "C", -2);
        verificarRejeicao(() -> Dijkstra.calcular(grafo, "A"));
    }
}
