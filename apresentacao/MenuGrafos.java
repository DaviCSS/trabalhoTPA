package apresentacao;

import algoritmos.ResultadoDijkstra;
import algoritmos.ResultadoPCV;
import algoritmos.TabelaCustos;
import aplicacao.ServicoRotas;
import entrada.LeitorGrafo;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.Scanner;

/**
 * Interface de terminal do Trabalho 3.
 * Utiliza o mesmo Scanner do Main e mantém a rede entre as operações.
 */
public class MenuGrafos {
    private final Scanner scanner;
    private final PrintStream saida;
    private ServicoRotas rede = new ServicoRotas(true);

    public MenuGrafos(Scanner scanner, PrintStream saida) {
        this.scanner = scanner;
        this.saida = saida;
    }

    public void executar() {
        // Todas as operações retornam a este menu. Somente 0 ou fim da entrada encerra.
        while (true) {
            exibirMenu();
            String opcao = ler("Escolha uma opção: ");
            if (opcao == null || opcao.equals("0")) {
                saida.println("Encerrando o programa...");
                return;
            }

            try {
                switch (opcao) {
                    case "1": carregarArquivo(); break;
                    case "2":
                        rede.adicionarLocal(exigirEntrada("Nome do novo vértice: "));
                        saida.println("Vértice adicionado com sucesso!");
                        break;
                    case "3": adicionarAresta(); break;
                    case "4": exibirRede(); break;
                    case "5":
                        String inicio = exigirEntrada("Origem da BFS (Enter para grafo completo): ");
                        saida.println("Busca em largura: " + formatarCaminho(rede.caminharEmLargura(inicio)));
                        break;
                    case "6":
                        rede.definirOrigem(exigirEntrada("Local de origem: "));
                        saida.println("Origem definida com sucesso!");
                        break;
                    case "7":
                        rede.adicionarEntrega(exigirEntrada("Local da entrega: "));
                        saida.println("Entrega adicionada com sucesso!");
                        break;
                    case "8":
                        rede.removerEntrega(exigirEntrada("Entrega a remover: "));
                        saida.println("Entrega removida com sucesso!");
                        break;
                    case "9": executarDijkstra(); break;
                    case "10": calcularRota(); break;
                    case "11":
                        rede.removerLocal(exigirEntrada("Vértice a remover: "));
                        saida.println("Vértice removido com sucesso!");
                        break;
                    case "12":
                        rede.removerConexao(exigirEntrada("Origem da aresta: "),
                                exigirEntrada("Destino da aresta: "));
                        saida.println("Aresta removida com sucesso!");
                        break;
                    default: saida.println("Opção inválida!");
                }
            } catch (FimEntrada e) {
                saida.println("Encerrando o programa...");
                return;
            } catch (IllegalArgumentException | IOException e) {
                saida.println("Erro: " + e.getMessage());
            }
        }
    }

    private void exibirMenu() {
        saida.println("\n--- MENU DE GRAFOS ---");
        saida.println("1. Carregar grafo de arquivo");
        saida.println("2. Adicionar vértice");
        saida.println("3. Adicionar aresta");
        saida.println("4. Exibir grafo, origem e entregas");
        saida.println("5. Realizar busca em largura (BFS)");
        saida.println("6. Definir origem das entregas");
        saida.println("7. Adicionar entrega");
        saida.println("8. Remover entrega");
        saida.println("9. Calcular menores caminhos (Dijkstra)");
        saida.println("10. Calcular melhor rota de entregas (Dijkstra + PCV)");
        saida.println("11. Remover vértice");
        saida.println("12. Remover aresta");
        saida.println("0. Sair");
    }

    private String ler(String mensagem) {
        saida.print(mensagem);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : null;
    }

    // Permite encerrar corretamente se a entrada terminar durante uma operação.
    private String exigirEntrada(String mensagem) {
        String valor = ler(mensagem);
        if (valor == null) {
            throw new FimEntrada();
        }
        return valor;
    }

    private static class FimEntrada extends RuntimeException {
    }

    private void carregarArquivo() throws IOException {
        String arquivo = exigirEntrada("Caminho do arquivo (Enter para dados/grafo1.txt): ");
        if (arquivo.isEmpty()) {
            arquivo = "dados/grafo1.txt";
        }
        // Só substitui a rede quando toda a leitura é concluída com sucesso.
        rede = LeitorGrafo.carregar(Path.of(arquivo));
        saida.println("Grafo carregado com sucesso!");
        exibirRede();
    }

    private void adicionarAresta() {
        String de = exigirEntrada("Origem da aresta: ");
        String para = exigirEntrada("Destino da aresta: ");
        String peso = exigirEntrada("Distância em km: ");
        rede.adicionarConexao(de, para, Float.parseFloat(peso.replace(',', '.')));
        saida.println("Aresta adicionada com sucesso!");
    }

    private void exibirRede() {
        saida.println("Grafo " + (rede.isDirecionado() ? "direcionado" : "não direcionado")
                + " e ponderado (km)");
        saida.println("Vértices: " + rede.quantidadeLocais()
                + " | Arestas: " + rede.quantidadeConexoes());
        saida.println(rede.quantidadeLocais() == 0 ? "Grafo vazio." : rede.exibirGrafo());
        saida.println("Origem: " + (rede.getOrigem() == null ? "não definida" : rede.getOrigem()));
        saida.println("Entregas: " + rede.getEntregas());
    }

    private void executarDijkstra() {
        String inicio = exigirEntrada("Vértice de origem: ");
        ResultadoDijkstra<String> resultado = rede.calcularCaminhos(inicio);
        for (String local : rede.getLocais()) {
            if (resultado.alcancavel(local)) {
                saida.println(local + ": " + resultado.getDistancia(local) + " km | "
                        + formatarCaminho(resultado.getCaminho(local)));
            } else {
                saida.println(local + ": sem caminho");
            }
        }
    }

    private void calcularRota() {
        TabelaCustos<String> tabela = rede.calcularTabela();
        saida.println("Tabela de menores custos (km):");
        saida.print("De/Para");
        for (int j = 0; j < tabela.quantidadePontos(); j++) {
            saida.print("\t" + tabela.getPonto(j));
        }
        saida.println();
        for (int i = 0; i < tabela.quantidadePontos(); i++) {
            saida.print(tabela.getPonto(i));
            for (int j = 0; j < tabela.quantidadePontos(); j++) {
                saida.print("\t" + (tabela.temCaminho(i, j)
                        ? Double.toString(tabela.getCusto(i, j)) : "INF"));
            }
            saida.println();
        }

        ResultadoPCV<String> resultado = rede.otimizar(tabela);
        saida.println("Combinações examinadas: " + resultado.getQuantidadeCombinacoes());
        if (!resultado.isViavel()) {
            saida.println("Não existe uma rota válida que visite todas as entregas e retorne à origem.");
            return;
        }

        saida.println("Sequência de entregas: " + formatarCaminho(resultado.getSequenciaEntregas()));
        saida.println("Trajeto completo: " + formatarCaminho(resultado.getTrajetoCompleto()));
        saida.println("Distância total: " + resultado.getCustoTotal() + " km");
    }

    private String formatarCaminho(Iterable<String> caminho) {
        StringBuilder texto = new StringBuilder();
        for (String local : caminho) {
            if (texto.length() > 0) {
                texto.append(" -> ");
            }
            texto.append(local);
        }
        return texto.length() == 0 ? "(vazio)" : texto.toString();
    }
}
