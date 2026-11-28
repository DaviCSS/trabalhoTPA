package testes;

import estruturas.ListaEncadeada;
import grafos.Grafo;

public class TesteBFS {
    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    // Compara a ordem retornada sem depender do método toString da lista.
    private static <T> void verificarOrdem(ListaEncadeada<T> resultado,
                                           String mensagem, T[] esperado) {
        verificar(resultado.quantidadeNos() == esperado.length,
                mensagem + ": quantidade de vértices incorreta");
        int i = 0;
        for (T valor : resultado) {
            verificar(valor.equals(esperado[i]), mensagem + ": posição " + i);
            i++;
        }
    }

    public static void main(String[] args) {
        testarDirecionado();
        testarNaoDirecionado();
        testarVazio();
        System.out.println("OK: testes da busca em largura concluídos.");
    }

    private static void testarDirecionado() {
        Grafo<String> grafo = new Grafo<>(true, true);
        for (String valor : new String[] {"B", "A", "C", "D", "X", "I", "P", "Q"}) {
            grafo.adicionarVertice(valor);
        }

        grafo.adicionarAresta("A", "B", 9);
        grafo.adicionarAresta("A", "C", 2);
        grafo.adicionarAresta("B", "D", 3);
        grafo.adicionarAresta("C", "D", 1);
        grafo.adicionarAresta("D", "B", 4);
        grafo.adicionarAresta("D", "D", 0);
        grafo.adicionarAresta("X", "C", 5);
        grafo.adicionarAresta("P", "Q", 6);
        grafo.adicionarAresta("Q", "P", 7);

        verificarOrdem(grafo.caminharEmLargura("A"), "Busca a partir de A",
                new String[] {"A", "B", "C", "D"});
        verificarOrdem(grafo.caminharEmLargura("D"), "Respeitar o sentido das arestas",
                new String[] {"D", "B"});
        verificarOrdem(grafo.caminharEmLargura("I"), "Vértice isolado",
                new String[] {"I"});
        verificarOrdem(grafo.caminharEmLargura("P"), "Ciclo sem origem de grau zero",
                new String[] {"P", "Q"});

        // A, X e I têm grau de recepção zero, mesmo B sendo inserido primeiro.
        verificarOrdem(grafo.caminharEmLargura(), "Caminhamento completo",
                new String[] {"A", "X", "I", "B", "C", "D", "P", "Q"});
        verificarOrdem(grafo.caminharEmLargura("A"), "Repetir a busca",
                new String[] {"A", "B", "C", "D"});

        grafo.adicionarAresta("D", "I", 2.5f);
        verificarOrdem(grafo.caminharEmLargura("A"), "Buscar após adicionar conexão",
                new String[] {"A", "B", "C", "D", "I"});
        verificar(grafo.buscarAresta("D", "I").getPeso() == 2.5f,
                "BFS não pode modificar os pesos");
        grafo.removerVertice("C");
        verificarOrdem(grafo.caminharEmLargura("A"), "Buscar após remover vértice",
                new String[] {"A", "B", "D", "I"});

        boolean rejeitou = false;
        try {
            grafo.caminharEmLargura("Z");
        } catch (IllegalArgumentException e) {
            rejeitou = true;
        }
        verificar(rejeitou, "Deve informar quando a origem não existe");
    }

    private static void testarNaoDirecionado() {
        Grafo<Integer> grafo = new Grafo<>(false, false);
        for (int valor : new int[] {1, 2, 3, 4, 5, 6}) {
            grafo.adicionarVertice(valor);
        }
        grafo.adicionarAresta(1, 2, 1);
        grafo.adicionarAresta(1, 3, 1);
        grafo.adicionarAresta(2, 3, 1);
        grafo.adicionarAresta(4, 5, 1);

        verificarOrdem(grafo.caminharEmLargura(3), "Busca nos dois sentidos",
                new Integer[] {3, 1, 2});
        verificarOrdem(grafo.caminharEmLargura(), "Componentes desconexas",
                new Integer[] {1, 2, 3, 4, 5, 6});
    }

    private static void testarVazio() {
        Grafo<String> grafo = new Grafo<>(true, true);
        verificar(grafo.caminharEmLargura().estaVazia(), "Grafo vazio");
    }
}
