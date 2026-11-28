package agenda;

import algoritmos.ResultadoDijkstra;
import algoritmos.ResultadoPCV;
import algoritmos.TabelaCustos;
import aplicacao.ServicoRotas;
import entrada.LeitorGrafo;
import estruturas.IColecao;
import estruturas.ListaEncadeada;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        IColecao<Contato> lista = null;

        System.out.println("Deseja criar qual estrutura?");
        System.out.println("1 - Lista Encadeada Ordenada (Nome)");
        System.out.println("2 - Lista Encadeada Desordenada");
        System.out.println("3 - Árvore Binária (Indexada por Telefone)");
        System.out.println("4 - Árvore AVL (Indexada por Telefone)");
        System.out.println("5 - Grafos (Otimização de rotas de entrega)");
        System.out.print("Opção: ");
        // Lê a linha inteira para tratar entradas inválidas sem lançar exceção.
        int opEstrutura;
        while (true) {
            if (!scanner.hasNextLine()) {
                scanner.close();
                return;
            }
            try {
                opEstrutura = Integer.parseInt(scanner.nextLine().trim());
                if (opEstrutura >= 1 && opEstrutura <= 5) {
                    break;
                }
            } catch (NumberFormatException e) {
                // A mensagem abaixo também vale para texto em vez de número.
            }
            System.out.println("Opção inválida!");
            System.out.print("Opção: ");
        }

        // A área de grafos possui seu próprio menu e permanece ativa até sair.
        if (opEstrutura == 5) {
            menuGrafos(scanner);
            scanner.close();
            return;
        }

        Comparator<Contato> comparadorNome = (c1, c2) -> c1.getNome().compareToIgnoreCase(c2.getNome());
        Comparator<Contato> comparadorTelefone = (c1, c2) -> c1.getTelefone().compareToIgnoreCase(c2.getTelefone());

        if (opEstrutura == 1) {
            lista = new ListaEncadeada<>(comparadorNome, true);
        } else if (opEstrutura == 2) {
            lista = new ListaEncadeada<>(comparadorNome, false);
        } else if (opEstrutura == 3) {
            lista = new ArvoreBinaria<>(comparadorTelefone);
        } else if (opEstrutura == 4) {
            lista = new ArvoreAVL<>(comparadorTelefone);
        } else {
            // Uma opção inválida não cria nenhuma estrutura.
            System.out.println("Opção inválida!");
            scanner.close();
            return;
        }

        int opcao = 0;
        // O menu continua até o usuário escolher sair.
        while (opcao != 7) {
            System.out.println("\n--- MENU DE CONTATOS ---");
            System.out.println("1. Carregar dados de arquivo");
            System.out.println("2. Adicionar contato");
            System.out.println("3. Pesquisar contato por nome");
            System.out.println("4. Pesquisar contato por telefone");
            System.out.println("5. Remover contato por telefone");
            System.out.println("6. Alterar dados de contato");
            System.out.println("7. Sair");
            if (lista instanceof ArvoreBinaria) {
                System.out.println("8. Ver altura da árvore");
            }
            System.out.print("Escolha uma opção: ");
            if (!scanner.hasNextLine()) {
                break;
            }
            try {
                opcao = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Opção inválida!");
                continue;
            }

            // Executa a opção escolhida.
            switch (opcao) {

                case 1:
                    // Carrega os contatos do arquivo.
                    carregarArquivo(lista);
                    break;

                case 2:
                    // Pede o nome e o telefone do novo contato.
                    System.out.print("Digite o nome: ");
                    String nome = scanner.nextLine();
                    System.out.print("Digite o telefone: ");
                    String telefone = scanner.nextLine();

                    if (nome.isEmpty() || telefone.isEmpty()) {
                        // Não aceita contato sem nome ou sem telefone
                        System.out.println("Erro: Não é possível cadastrar um contato sem nome ou sem telefone.");
                    } else if (lista.pesquisar(new Contato("", telefone)) != null) {
                        // Verifica se já existe um contato com esse telefone (evita duplicata)
                        System.out.println("Erro: Já existe um contato com esse telefone!");
                    } else {
                        // Adiciona o contato na estrutura escolhida.
                        lista.adicionar(new Contato(nome, telefone));
                        System.out.println("Contato adicionado com sucesso.");
                    }
                    break;

                case 3:
                    // Pesquisa pelo nome e mede o tempo da busca.
                    System.out.print("Digite o nome para busca: ");
                    String buscaNome = scanner.nextLine();

                    long inicioNome = System.nanoTime(); // Marca o tempo de início

                    // Usa o nome informado para encontrar o contato.
                    Contato encontradoNome = pesquisarPorNome(lista, comparadorNome, new Contato(buscaNome, ""));

                    long fimNome = System.nanoTime(); // Marca o tempo de fim

                    if (encontradoNome != null) {
                        System.out.println("Telefone: " + encontradoNome.getTelefone());
                    } else {
                        System.out.println("Contato não existe.");
                    }
                    System.out.println("Tempo de busca: " + (fimNome - inicioNome) + " nanosegundos.");
                    break;

                case 4:
                    // Pesquisa pelo telefone e mede o tempo da busca.
                    System.out.print("Digite o telefone para busca: ");
                    String buscaTel = scanner.nextLine();

                    long inicioTel = System.nanoTime(); // Marca o tempo de início

                    // A estrutura procura pelo telefone informado.
                    Contato encontradoTel = lista.pesquisar(new Contato("", buscaTel));

                    long fimTel = System.nanoTime(); // Marca o tempo de fim

                    if (encontradoTel != null) {
                        System.out.println("Nome: " + encontradoTel.getNome());
                    } else {
                        System.out.println("Contato não existe.");
                    }
                    System.out.println("Tempo de busca: " + (fimTel - inicioTel) + " nanosegundos.");
                    break;

                case 5:
                    // Remove pelo telefone e mede o tempo da operação.
                    System.out.print("Digite o telefone para remover: ");
                    String remTel = scanner.nextLine();

                    long inicioRem = System.nanoTime(); // Marca o tempo de início
                    boolean removido = lista.remover(new Contato("", remTel)); // Tenta remover
                    long fimRem = System.nanoTime(); // Marca o tempo de fim

                    if (removido) {
                        System.out.println("Contato excluído com sucesso!");
                    } else {
                        System.out.println("Contato não existia na lista.");
                    }
                    System.out.println("Tempo de remoção: " + (fimRem - inicioRem) + " nanosegundos.");
                    break;

                case 6:
                    // Atualiza o contato removendo o antigo e adicionando o novo.
                    System.out.print("Digite o nome do contato que deseja alterar: ");
                    String altNome = scanner.nextLine();

                    // Primeiro procura o contato pelo nome.
                    Contato alvo = pesquisarPorNome(lista, comparadorNome, new Contato(altNome, ""));

                    if (alvo != null) {
                        System.out.println("Telefone atual: " + alvo.getTelefone());
                        System.out.print("Digite o NOVO nome: ");
                        String novoNome = scanner.nextLine();
                        System.out.print("Digite o NOVO telefone: ");
                        String novoTel = scanner.nextLine();

                        // Evita que o usuário deixe os campos em branco na alteração
                        if (novoNome.trim().isEmpty() || novoTel.trim().isEmpty()) {
                            System.out.println("Erro: Não é possível deixar o contato sem nome ou sem telefone.");
                        } else {
                            // Verifica se o novo telefone digitado já existe na lista
                            Contato donoDoTelefone = lista.pesquisar(new Contato("", novoTel));

                            // Não permite usar o telefone de outro contato.
                            if (donoDoTelefone != null && !novoTel.equals(alvo.getTelefone())) {
                                System.out.println("Erro: Já existe outro contato com esse telefone!");
                            } else {
                                lista.remover(alvo); // Remove o contato antigo
                                lista.adicionar(new Contato(novoNome, novoTel)); // Adiciona com os novos dados
                                System.out.println("Contato alterado com sucesso!");
                            }
                        }
                    } else {
                        System.out.println("Contato não encontrado.");
                    }
                    break;
                case 7:
                    // Mostra quantos contatos ficaram na estrutura.
                    System.out.println("Encerrando o programa...");
                    System.out.println("Total de contatos na lista: " + lista.quantidadeNos());
                    break;

                case 8:
                    // Só mostra a altura se a estrutura for uma árvore.
                    if (lista instanceof ArvoreBinaria) {
                        System.out.println("Altura da árvore: " + ((ArvoreBinaria<Contato>) lista).altura());
                    } else {
                        System.out.println("Opção inválida!");
                    }
                    break;

                default:
                    // Qualquer número fora do menu cai aqui
                    System.out.println("Opção inválida!");
            }
        }
        scanner.close(); // Fecha o scanner ao terminar (boa prática!)
    }

    // Na árvore, pesquisa o nome em todos os nós.
    // Nas listas, usa a pesquisa normal.
    private static Contato pesquisarPorNome(IColecao<Contato> lista, Comparator<Contato> comparadorNome, Contato chave) {
        if (lista instanceof ArvoreBinaria) {
            return ((ArvoreBinaria<Contato>) lista).pesquisar(chave, comparadorNome);
        }
        return lista.pesquisar(chave);
    }

    // Carrega os contatos do arquivo entrada.txt.
    // Cada linha deve ter o formato Nome;Telefone.
    private static void carregarArquivo(IColecao<Contato> lista) {
        File arquivo = new File("entrada.txt"); // Procura o arquivo na pasta do projeto
        try {
            Scanner leitor = new Scanner(arquivo);
            long inicio = System.nanoTime(); // Marca o tempo de início da leitura

            while (leitor.hasNextLine()) { // Enquanto houver linhas no arquivo...
                String linha = leitor.nextLine();
                String[] dados = linha.split(";"); // Separa o nome e o telefone.
                if (dados.length == 2) { // Confere se temos nome e telefone.
                    // Cria o contato retirando os espaços extras.
                    Contato c = new Contato(dados[0].trim(), dados[1].trim());
                    // Só insere se o contato ainda não existir.
                    if (lista.pesquisar(c) == null) {
                        lista.adicionar(c);
                    }
                }
            }
            long fim = System.nanoTime(); // Marca o tempo de fim da leitura
            leitor.close(); // Fecha o arquivo (boa prática!)

            System.out.println("Arquivo lido e lista montada com sucesso!");
            // Mostra o tempo convertido para milissegundos.
            System.out.println("Tempo total gasto: " + (fim - inicio) / 1_000_000.0 + " ms");

        } catch (FileNotFoundException e) {
            // Se o arquivo não for encontrado, avisa o usuário
            System.out.println("Arquivo 'entrada.txt' não encontrado na raiz do projeto.");
        }
    }


    // Menu de grafos: mantém a rede local durante toda a sessão.
    private static void menuGrafos(Scanner scanner) {
        ServicoRotas rede = new ServicoRotas(true);
        // Todas as operações retornam a este menu. Somente 0 ou fim da entrada encerra.
        while (true) {
            exibirMenuGrafos();
            String opcao = ler(scanner, "Escolha uma opção: ");
            if (opcao == null || opcao.equals("0")) {
                System.out.println("Encerrando o programa...");
                return;
            }

            try {
                switch (opcao) {
                    case "1": rede = carregarGrafo(scanner); break;
                    case "2":
                        rede.adicionarLocal(exigirEntrada(scanner, "Nome do novo vértice: "));
                        System.out.println("Vértice adicionado com sucesso!");
                        break;
                    case "3": adicionarAresta(scanner, rede); break;
                    case "4": exibirRede(rede); break;
                    case "5":
                        String inicio = exigirEntrada(scanner, "Origem da BFS (Enter para grafo completo): ");
                        System.out.println("Busca em largura: " + formatarCaminho(rede.caminharEmLargura(inicio)));
                        break;
                    case "6":
                        rede.definirOrigem(exigirEntrada(scanner, "Local de origem: "));
                        System.out.println("Origem definida com sucesso!");
                        break;
                    case "7":
                        rede.adicionarEntrega(exigirEntrada(scanner, "Local da entrega: "));
                        System.out.println("Entrega adicionada com sucesso!");
                        break;
                    case "8":
                        rede.removerEntrega(exigirEntrada(scanner, "Entrega a remover: "));
                        System.out.println("Entrega removida com sucesso!");
                        break;
                    case "9": executarDijkstra(scanner, rede); break;
                    case "10": calcularRota(rede); break;
                    case "11":
                        rede.removerLocal(exigirEntrada(scanner, "Vértice a remover: "));
                        System.out.println("Vértice removido com sucesso!");
                        break;
                    case "12":
                        rede.removerConexao(exigirEntrada(scanner, "Origem da aresta: "),
                                exigirEntrada(scanner, "Destino da aresta: "));
                        System.out.println("Aresta removida com sucesso!");
                        break;
                    case "13":
                        System.out.println(rede.possuiCiclo() ? "O grafo possui ciclo."
                                : "O grafo não possui ciclo.");
                        break;
                    default: System.out.println("Opção inválida!");
                }
            } catch (FimEntrada e) {
                System.out.println("Encerrando o programa...");
                return;
            } catch (IllegalArgumentException | IOException e) {
                System.out.println("Erro: " + e.getMessage());
            }
        }
    }

    private static void exibirMenuGrafos() {
        System.out.println("\n--- MENU DE GRAFOS ---");
        System.out.println("1. Carregar grafo de arquivo");
        System.out.println("2. Adicionar vértice");
        System.out.println("3. Adicionar aresta");
        System.out.println("4. Exibir grafo, origem e entregas");
        System.out.println("5. Realizar busca em largura (BFS)");
        System.out.println("6. Definir origem das entregas");
        System.out.println("7. Adicionar entrega");
        System.out.println("8. Remover entrega");
        System.out.println("9. Calcular menores caminhos (Dijkstra)");
        System.out.println("10. Calcular melhor rota de entregas (Dijkstra + PCV)");
        System.out.println("11. Remover vértice");
        System.out.println("12. Remover aresta");
        System.out.println("13. Verificar existência de ciclos");
        System.out.println("0. Sair");
    }

    private static String ler(Scanner scanner, String mensagem) {
        System.out.print(mensagem);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : null;
    }

    // Permite encerrar corretamente se a entrada terminar durante uma operação.
    private static String exigirEntrada(Scanner scanner, String mensagem) {
        String valor = ler(scanner, mensagem);
        if (valor == null) {
            throw new FimEntrada();
        }
        return valor;
    }

    private static class FimEntrada extends RuntimeException {
    }

    private static ServicoRotas carregarGrafo(Scanner scanner) throws IOException {
        String arquivo = exigirEntrada(scanner, "Caminho do arquivo (Enter para dados/grafo1.txt): ");
        if (arquivo.isEmpty()) {
            arquivo = "dados/grafo1.txt";
        }
        // Só substitui a rede quando toda a leitura é concluída com sucesso.
        ServicoRotas rede = LeitorGrafo.carregar(Path.of(arquivo));
        System.out.println("Grafo carregado com sucesso!");
        exibirRede(rede);
        return rede;
    }

    private static void adicionarAresta(Scanner scanner, ServicoRotas rede) {
        String de = exigirEntrada(scanner, "Origem da aresta: ");
        String para = exigirEntrada(scanner, "Destino da aresta: ");
        String peso = exigirEntrada(scanner, "Distância em km: ");
        rede.adicionarConexao(de, para, Float.parseFloat(peso.replace(',', '.')));
        System.out.println("Aresta adicionada com sucesso!");
    }

    private static void exibirRede(ServicoRotas rede) {
        System.out.println("Grafo " + (rede.isDirecionado() ? "direcionado" : "não direcionado")
                + " e ponderado (km)");
        System.out.println("Vértices: " + rede.quantidadeLocais()
                + " | Arestas: " + rede.quantidadeConexoes());
        System.out.println(rede.quantidadeLocais() == 0 ? "Grafo vazio." : rede.exibirGrafo());
        System.out.println("Origem: " + (rede.getOrigem() == null ? "não definida" : rede.getOrigem()));
        System.out.println("Entregas: " + rede.getEntregas());
    }

    private static void executarDijkstra(Scanner scanner, ServicoRotas rede) {
        String inicio = exigirEntrada(scanner, "Vértice de origem: ");
        ResultadoDijkstra<String> resultado = rede.calcularCaminhos(inicio);
        for (String local : rede.getLocais()) {
            if (resultado.alcancavel(local)) {
                System.out.println(local + ": " + resultado.getDistancia(local) + " km | "
                        + formatarCaminho(resultado.getCaminho(local)));
            } else {
                System.out.println(local + ": sem caminho");
            }
        }
    }

    private static void calcularRota(ServicoRotas rede) {
        TabelaCustos<String> tabela = rede.calcularTabela();
        System.out.println("Tabela de menores custos (km):");
        System.out.print("De/Para");
        for (int j = 0; j < tabela.quantidadePontos(); j++) {
            System.out.print("\t" + tabela.getPonto(j));
        }
        System.out.println();
        for (int i = 0; i < tabela.quantidadePontos(); i++) {
            System.out.print(tabela.getPonto(i));
            for (int j = 0; j < tabela.quantidadePontos(); j++) {
                System.out.print("\t" + (tabela.temCaminho(i, j)
                        ? Double.toString(tabela.getCusto(i, j)) : "INF"));
            }
            System.out.println();
        }

        ResultadoPCV<String> resultado = rede.otimizar(tabela);
        System.out.println("Combinações examinadas: " + resultado.getQuantidadeCombinacoes());
        if (!resultado.isViavel()) {
            System.out.println("Não existe uma rota válida que visite todas as entregas e retorne à origem.");
            return;
        }

        System.out.println("Sequência de entregas: " + formatarCaminho(resultado.getSequenciaEntregas()));
        System.out.println("Trajeto completo: " + formatarCaminho(resultado.getTrajetoCompleto()));
        System.out.println("Distância total: " + resultado.getCustoTotal() + " km");
    }

    private static String formatarCaminho(Iterable<String> caminho) {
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
