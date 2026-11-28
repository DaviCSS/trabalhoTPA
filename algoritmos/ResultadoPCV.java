package algoritmos;

import estruturas.ListaEncadeada;

/**
 * Resultado da otimização: melhor ordem planejada, custo e trajeto
 * completo sobre as arestas originais do grafo.
 */
public final class ResultadoPCV<T> {
    private final TabelaCustos<T> tabela;
    private final int[] melhorOrdem;
    private final double custoTotal;
    private final long quantidadeCombinacoes;

    ResultadoPCV(TabelaCustos<T> tabela, int[] melhorOrdem,
                 double custoTotal, long quantidadeCombinacoes) {
        this.tabela = tabela;
        this.melhorOrdem = melhorOrdem;
        this.custoTotal = custoTotal;
        this.quantidadeCombinacoes = quantidadeCombinacoes;
    }

    public boolean isViavel() {
        return melhorOrdem != null;
    }

    // Retorna infinito quando nenhuma sequência permite completar a rota.
    public double getCustoTotal() {
        return custoTotal;
    }

    // Inclui as combinações inviáveis que foram examinadas.
    public long getQuantidadeCombinacoes() {
        return quantidadeCombinacoes;
    }

    /**
     * Retorna a ordem planejada, incluindo a origem e o retorno.
     * Se não houver entregas, retorna apenas a origem.
     * Se não houver solução, retorna uma lista vazia.
     */
    public ListaEncadeada<T> getSequenciaEntregas() {
        ListaEncadeada<T> sequencia = new ListaEncadeada<>(null, false);
        if (!isViavel()) {
            return sequencia;
        }

        for (int ponto : melhorOrdem) {
            sequencia.adicionar(tabela.getPonto(ponto));
        }
        if (melhorOrdem.length > 1) {
            sequencia.adicionar(tabela.getPonto(0));
        }
        return sequencia;
    }

    /**
     * Junta os menores caminhos de Dijkstra, sem duplicar o vértice
     * que termina um trecho e inicia o seguinte.
     * Vértices intermediários podem ser atravessados mais de uma vez.
     */
    public ListaEncadeada<T> getTrajetoCompleto() {
        ListaEncadeada<T> trajeto = new ListaEncadeada<>(null, false);
        if (!isViavel()) {
            return trajeto;
        }

        trajeto.adicionar(tabela.getPonto(0));

        if (melhorOrdem.length == 1) {
            return trajeto;
        }
        // Começa na primeira entrega e termina com a volta à origem.
        for (int i = 1; i <= melhorOrdem.length; i++) {
            int origem = melhorOrdem[i - 1];
            int destino = i == melhorOrdem.length ? 0 : melhorOrdem[i];
            boolean primeiro = true;

            for (T local : tabela.getCaminho(origem, destino)) {
                if (primeiro) {
                    primeiro = false; // Já está no final do trecho anterior.
                } else {
                    trajeto.adicionar(local);
                }
            }
        }
        return trajeto;
    }
}
