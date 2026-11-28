package aplicacao;

import algoritmos.CaixeiroViajante;
import algoritmos.Dijkstra;
import algoritmos.ResultadoDijkstra;
import algoritmos.ResultadoPCV;
import algoritmos.TabelaCustos;
import estruturas.ListaEncadeada;
import grafos.Grafo;
import grafos.Vertice;

/**
 * Guarda a rede de entregas e aplica as regras do problema.
 * Não realiza leitura de arquivos nem interação com o terminal.
 */
public class ServicoRotas {
    public static final int MAX_ENTREGAS = 10;

    private final Grafo<String> grafo;
    private final ListaEncadeada<String> entregas = new ListaEncadeada<>(null, false);
    private String origem;

    public ServicoRotas(boolean direcionado) {
        grafo = new Grafo<>(direcionado, true);
    }

    public boolean isDirecionado() {
        return grafo.isDirecionado();
    }

    public int quantidadeLocais() {
        return grafo.quantidadeVertices();
    }

    public int quantidadeConexoes() {
        return grafo.quantidadeArestas();
    }

    public String getOrigem() {
        return origem;
    }

    // Retorna cópias das listas para preservar o estado interno.
    public ListaEncadeada<String> getEntregas() {
        ListaEncadeada<String> copia = new ListaEncadeada<>(null, false);
        for (String entrega : entregas) {
            copia.adicionar(entrega);
        }
        return copia;
    }

    public ListaEncadeada<String> getLocais() {
        ListaEncadeada<String> locais = new ListaEncadeada<>(null, false);
        for (Vertice<String> vertice : grafo.getVertices()) {
            locais.adicionar(vertice.getValor());
        }
        return locais;
    }

    public void adicionarLocal(String local) {
        if (local == null || local.isBlank()) {
            throw new IllegalArgumentException("Informe um nome de local.");
        }
        if (!grafo.adicionarVertice(local)) {
            throw new IllegalArgumentException("Local já cadastrado: " + local);
        }
    }

    public void adicionarConexao(String de, String para, float peso) {
        exigirLocal(de);
        exigirLocal(para);
        // A biblioteca é genérica; neste aplicativo, distâncias não podem ser negativas.
        if (!Float.isFinite(peso) || peso < 0) {
            throw new IllegalArgumentException("A distância deve ser finita e não negativa.");
        }
        if (!grafo.adicionarAresta(de, para, peso)) {
            throw new IllegalArgumentException("Conexão já cadastrada.");
        }
    }

    public void removerConexao(String de, String para) {
        if (!grafo.removerAresta(de, para)) {
            throw new IllegalArgumentException("Conexão inexistente.");
        }
    }

    public void removerLocal(String local) {
        if (!grafo.removerVertice(local)) {
            throw new IllegalArgumentException("Local inexistente: " + local);
        }
        // Remove também a associação do local com as entregas ou a origem.
        entregas.remover(local);
        if (local.equals(origem)) {
            origem = null;
        }
    }

    public void definirOrigem(String local) {
        exigirLocal(local);
        if (entregas.pesquisar(local) != null) {
            throw new IllegalArgumentException("Remova o local da lista de entregas antes de torná-lo origem.");
        }
        origem = local;
    }

    public void adicionarEntrega(String local) {
        exigirLocal(local);
        if (local.equals(origem)) {
            throw new IllegalArgumentException("A origem não pode ser uma entrega.");
        }
        if (entregas.pesquisar(local) != null) {
            throw new IllegalArgumentException("Entrega já cadastrada: " + local);
        }
        entregas.adicionar(local);
    }

    public void removerEntrega(String local) {
        if (!entregas.remover(local)) {
            throw new IllegalArgumentException("Entrega inexistente: " + local);
        }
    }

    private void exigirLocal(String local) {
        if (grafo.buscarVertice(local) == null) {
            throw new IllegalArgumentException("Local inexistente: " + local);
        }
    }

    public String exibirGrafo() {
        return grafo.toString();
    }

    public ListaEncadeada<String> caminharEmLargura(String inicio) {
        return inicio.isEmpty() ? grafo.caminharEmLargura()
                : grafo.caminharEmLargura(inicio);
    }

    public boolean possuiCiclo() {
        return grafo.possuiCiclo();
    }

    public ResultadoDijkstra<String> calcularCaminhos(String inicio) {
        return Dijkstra.calcular(grafo, inicio);
    }

    // A origem ocupa a primeira posição; Dijkstra é executado uma vez por ponto.
    public TabelaCustos<String> calcularTabela() {
        if (origem == null) {
            throw new IllegalArgumentException("Defina a origem antes de calcular a rota.");
        }
        if (entregas.estaVazia()) {
            throw new IllegalArgumentException("Cadastre pelo menos uma entrega.");
        }
        if (entregas.quantidadeNos() > MAX_ENTREGAS) {
            throw new IllegalArgumentException("O aplicativo aceita até " + MAX_ENTREGAS
                    + " entregas por cálculo devido ao custo da busca exaustiva.");
        }
        ListaEncadeada<String> pontos = new ListaEncadeada<>(null, false);
        pontos.adicionar(origem);
        for (String entrega : entregas) {
            pontos.adicionar(entrega);
        }
        return Dijkstra.calcularTabela(grafo, pontos);
    }

    public ResultadoPCV<String> otimizar(TabelaCustos<String> tabela) {
        return CaixeiroViajante.resolver(tabela);
    }
}
