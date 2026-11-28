package algoritmos;

/**
 * Resolve o Problema do Caixeiro-Viajante por busca exaustiva sobre
 * os menores custos calculados por Dijkstra.
 * O ponto de índice zero é a origem fixa.
 */
public final class CaixeiroViajante {
    private CaixeiroViajante() {
    }

    public static <T> ResultadoPCV<T> resolver(TabelaCustos<T> tabela) {
        if (tabela == null) {
            throw new IllegalArgumentException("Tabela de custos não informada.");
        }

        BuscaExaustiva<T> busca = new BuscaExaustiva<>(tabela);
        busca.executar(1, 0);

        return new ResultadoPCV<>(tabela, busca.melhorOrdem,
                busca.melhorCusto, busca.combinacoes);
    }

    // Guarda os dados de uma única busca, sem interferir em outras execuções.
    private static class BuscaExaustiva<T> {
        private final TabelaCustos<T> tabela;
        private final boolean[] visitados;
        private final int[] ordemAtual;
        private int[] melhorOrdem;
        private double melhorCusto = Double.POSITIVE_INFINITY;
        private long combinacoes;

        BuscaExaustiva(TabelaCustos<T> tabela) {
            this.tabela = tabela;
            int quantidade = tabela.quantidadePontos();
            this.visitados = new boolean[quantidade];
            this.ordemAtual = new int[quantidade];

            // A origem permanece fixa, enquanto as entregas são permutadas.
            ordemAtual[0] = 0;
            visitados[0] = true;
        }

        /**
         * Monta uma sequência por vez, acumulando o custo de cada trecho.
         * Ao retornar da recursão, libera o ponto para outras combinações.
         */
        private void executar(int posicao, double custoAcumulado) {
            int anterior = ordemAtual[posicao - 1];

            if (posicao == ordemAtual.length) {
                // Com todas as entregas escolhidas, inclui a volta à origem.
                double custoTotal = custoAcumulado + tabela.getCusto(anterior, 0);
                combinacoes++;

                // Uma sequência sem caminho possui custo infinito e nunca é escolhida.
                if (custoTotal < melhorCusto) {
                    melhorCusto = custoTotal;
                    melhorOrdem = ordemAtual.clone();
                }
                return;
            }

            for (int candidato = 1; candidato < ordemAtual.length; candidato++) {
                if (!visitados[candidato]) {
                    ordemAtual[posicao] = candidato;
                    visitados[candidato] = true;

                    double custoTrecho = tabela.getCusto(anterior, candidato);
                    executar(posicao + 1, custoAcumulado + custoTrecho);

                    // Backtracking: permite usar este ponto em outra sequência.
                    visitados[candidato] = false;
                }
            }
        }
    }
}
