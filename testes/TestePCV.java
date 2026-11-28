package testes;

import algoritmos.CaixeiroViajante;
import algoritmos.Dijkstra;
import algoritmos.ResultadoPCV;
import algoritmos.TabelaCustos;
import estruturas.ListaEncadeada;
import grafos.Aresta;
import grafos.Grafo;

public class TestePCV {
    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    private static <T> void verificarOrdem(ListaEncadeada<T> resultado, T[] esperado) {
        verificar(resultado.quantidadeNos() == esperado.length, "Tamanho da sequência");
        int i = 0;
        for (T valor : resultado) {
            verificar(valor.equals(esperado[i++]), "Ordem da sequência");
        }
    }

    private static ListaEncadeada<String> pontos(String... valores) {
        ListaEncadeada<String> lista = new ListaEncadeada<>(null, false);
        for (String valor : valores) {
            lista.adicionar(valor);
        }
        return lista;
    }

    // Confere se cada deslocamento realmente existe no grafo e se os pesos somam o custo.
    private static <T> void verificarTrajeto(Grafo<T> grafo, ResultadoPCV<T> resultado) {
        T anterior = null;
        double custo = 0;
        for (T atual : resultado.getTrajetoCompleto()) {
            if (anterior != null) {
                Aresta<T> aresta = grafo.buscarAresta(anterior, atual);
                verificar(aresta != null, "Trecho inexistente: " + anterior + " -> " + atual);
                custo += aresta.getPeso();
            }
            anterior = atual;
        }
        verificar(Double.compare(custo, resultado.getCustoTotal()) == 0,
                "Custo do trajeto diferente do resultado");
    }

    public static void main(String[] args) {
        testarRotaOtima();
        testarRepeticaoDeIntermediarios();
        testarSemRetorno();
        testarIsolado();
        testarEmpate();
        testarUmaOuNenhumaEntrega();
        testarTabelaNula();
        System.out.println("OK: testes do Caixeiro-Viajante concluídos.");
    }

    private static void testarRotaOtima() {
        Grafo<String> grafo = new Grafo<>(true, true);
        for (String valor : new String[] {"A", "B", "C", "D", "X"}) {
            grafo.adicionarVertice(valor);
        }
        grafo.adicionarAresta("A", "B", 1);
        grafo.adicionarAresta("A", "C", 2);
        grafo.adicionarAresta("C", "X", 1);
        grafo.adicionarAresta("X", "B", 1);
        grafo.adicionarAresta("B", "D", 2);
        grafo.adicionarAresta("D", "A", 2);

        TabelaCustos<String> tabela = Dijkstra.calcularTabela(grafo,
                pontos("A", "B", "C", "D"));
        ResultadoPCV<String> resultado = CaixeiroViajante.resolver(tabela);

        verificar(resultado.isViavel(), "Rota deve ser viável");
        verificar(resultado.getQuantidadeCombinacoes() == 6, "Três entregas: 3! = 6");
        verificar(resultado.getCustoTotal() == 8, "Custo ótimo");
        verificarOrdem(resultado.getSequenciaEntregas(),
                new String[] {"A", "C", "B", "D", "A"});
        verificarOrdem(resultado.getTrajetoCompleto(),
                new String[] {"A", "C", "X", "B", "D", "A"});
        verificarTrajeto(grafo, resultado);

        // A primeira sequência, seguindo o vizinho mais próximo, não é ótima.
        double custoVizinho = tabela.getCusto(0, 1) + tabela.getCusto(1, 3)
                + tabela.getCusto(3, 2) + tabela.getCusto(2, 0);
        verificar(custoVizinho == 13, "Custo de A -> B -> D -> C -> A");
        verificar(custoVizinho > resultado.getCustoTotal(), "Busca exaustiva melhora a rota");

        // Novas execuções e consultas não modificam a solução anterior.
        resultado.getSequenciaEntregas().adicionar("Z");
        verificarOrdem(resultado.getSequenciaEntregas(),
                new String[] {"A", "C", "B", "D", "A"});
        verificar(CaixeiroViajante.resolver(tabela).getCustoTotal() == 8,
                "Repetição da busca");
    }

    private static void testarRepeticaoDeIntermediarios() {
        Grafo<String> grafo = new Grafo<>(false, true);
        for (String valor : new String[] {"A", "X", "B", "C"}) {
            grafo.adicionarVertice(valor);
        }
        grafo.adicionarAresta("A", "X", 1);
        grafo.adicionarAresta("X", "B", 2);
        grafo.adicionarAresta("X", "C", 3);
        ResultadoPCV<String> resultado = CaixeiroViajante.resolver(
                Dijkstra.calcularTabela(grafo, pontos("A", "B", "C")));
        verificar(resultado.getCustoTotal() == 12, "Custo com repetição de X");
        verificarOrdem(resultado.getSequenciaEntregas(),
                new String[] {"A", "B", "C", "A"});
        verificarOrdem(resultado.getTrajetoCompleto(),
                new String[] {"A", "X", "B", "X", "C", "X", "A"});
        verificarTrajeto(grafo, resultado);
    }

    private static void testarSemRetorno() {
        Grafo<String> grafo = new Grafo<>(true, true);
        grafo.adicionarVertice("A");
        grafo.adicionarVertice("B");
        grafo.adicionarAresta("A", "B", 2);
        ResultadoPCV<String> resultado = CaixeiroViajante.resolver(
                Dijkstra.calcularTabela(grafo, pontos("A", "B")));
        verificar(!resultado.isViavel(), "Não há como voltar à origem");
        verificar(resultado.getQuantidadeCombinacoes() == 1, "Uma combinação examinada");
        verificar(resultado.getCustoTotal() == Double.POSITIVE_INFINITY, "Custo inviável");
        verificar(resultado.getSequenciaEntregas().estaVazia(), "Sem sequência válida");
        verificar(resultado.getTrajetoCompleto().estaVazia(), "Sem trajeto válido");
    }

    private static void testarIsolado() {
        Grafo<String> grafo = new Grafo<>(false, true);
        for (String valor : new String[] {"A", "B", "C"}) {
            grafo.adicionarVertice(valor);
        }
        grafo.adicionarAresta("A", "B", 2);
        ResultadoPCV<String> resultado = CaixeiroViajante.resolver(
                Dijkstra.calcularTabela(grafo, pontos("A", "B", "C")));
        verificar(!resultado.isViavel(), "Entrega isolada");
        verificar(resultado.getQuantidadeCombinacoes() == 2, "Duas sequências examinadas");
    }

    private static void testarEmpate() {
        Grafo<String> grafo = new Grafo<>(false, true);
        for (String valor : new String[] {"A", "B", "C"}) {
            grafo.adicionarVertice(valor);
        }
        grafo.adicionarAresta("A", "B", 0);
        grafo.adicionarAresta("B", "C", 0);
        grafo.adicionarAresta("C", "A", 0);
        ResultadoPCV<String> resultado = CaixeiroViajante.resolver(
                Dijkstra.calcularTabela(grafo, pontos("A", "B", "C")));
        verificar(resultado.isViavel(), "Rota de custo zero é válida");
        verificar(resultado.getCustoTotal() == 0, "Custo zero");
        verificarOrdem(resultado.getSequenciaEntregas(),
                new String[] {"A", "B", "C", "A"});
        verificarTrajeto(grafo, resultado);
    }

    private static void testarUmaOuNenhumaEntrega() {
        Grafo<String> grafo = new Grafo<>(false, true);
        grafo.adicionarVertice("A");
        grafo.adicionarVertice("B");
        grafo.adicionarAresta("A", "B", 2.5f);
        ResultadoPCV<String> uma = CaixeiroViajante.resolver(
                Dijkstra.calcularTabela(grafo, pontos("A", "B")));
        verificar(uma.getCustoTotal() == 5, "Ida e volta com peso decimal");
        verificar(uma.getQuantidadeCombinacoes() == 1, "Uma entrega");
        verificarOrdem(uma.getTrajetoCompleto(), new String[] {"A", "B", "A"});
        verificarTrajeto(grafo, uma);

        ResultadoPCV<String> nenhuma = CaixeiroViajante.resolver(
                Dijkstra.calcularTabela(grafo, pontos("A")));
        verificar(nenhuma.isViavel(), "Sem entregas, não há deslocamento");
        verificar(nenhuma.getCustoTotal() == 0, "Custo sem entregas");
        verificar(nenhuma.getQuantidadeCombinacoes() == 1, "Uma permutação vazia");
        verificarOrdem(nenhuma.getSequenciaEntregas(), new String[] {"A"});
        verificarOrdem(nenhuma.getTrajetoCompleto(), new String[] {"A"});
    }

    private static void testarTabelaNula() {
        boolean rejeitou = false;
        try {
            CaixeiroViajante.resolver(null);
        } catch (IllegalArgumentException e) {
            rejeitou = true;
        }
        verificar(rejeitou, "Tabela nula deve ser rejeitada");
    }
}
