package testes;

import agenda.Main;
import algoritmos.ResultadoPCV;
import aplicacao.ServicoRotas;
import entrada.LeitorGrafo;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class TesteAplicacao {
    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }

    private static void rejeitar(Runnable operacao) {
        try {
            operacao.run();
            throw new AssertionError("Operação inválida aceita");
        } catch (IllegalArgumentException esperado) {
            // A validação deve impedir a operação.
        }
    }

    public static void main(String[] args) throws IOException {
        testarArquivos();
        testarEdicao();
        testarArquivoInvalido();
        testarMenu();
        System.out.println("OK: testes do aplicativo de grafos concluídos.");
    }

    private static void testarArquivos() throws IOException {
        ServicoRotas rede = LeitorGrafo.carregar(Path.of("dados/grafo1.txt"));
        verificar(rede.quantidadeLocais() == 5 && rede.quantidadeConexoes() == 6, "Rede carregada");
        ResultadoPCV<String> resultado = rede.otimizar(rede.calcularTabela());
        verificar(resultado.isViavel() && resultado.getCustoTotal() == 8, "Rota ótima de 8 km");
        verificar(resultado.getQuantidadeCombinacoes() == 6, "Seis permutações");

        ServicoRotas segundo = LeitorGrafo.carregar(Path.of("dados/grafo2.txt"));
        verificar(!segundo.isDirecionado(), "Grafo bidirecional");
        verificar(segundo.otimizar(segundo.calcularTabela()).getCustoTotal() == 12, "Rota de 12 km");
        ServicoRotas terceiro = LeitorGrafo.carregar(Path.of("dados/grafo3.txt"));
        verificar(!terceiro.otimizar(terceiro.calcularTabela()).isViavel(), "Sem retorno");
    }

    private static void testarEdicao() throws IOException {
        ServicoRotas rede = LeitorGrafo.carregar(Path.of("dados/grafo1.txt"));
        rejeitar(() -> rede.adicionarLocal("A"));
        rejeitar(() -> rede.adicionarConexao("A", "B", -1));
        rejeitar(() -> rede.adicionarConexao("A", "Z", 1));
        rejeitar(() -> rede.adicionarConexao("A", "B", 3));
        rejeitar(() -> rede.adicionarEntrega("A"));
        rejeitar(() -> rede.definirOrigem("B"));

        rede.adicionarLocal("E");
        rede.adicionarConexao("A", "E", 1);
        rede.adicionarConexao("E", "A", 1);
        rede.adicionarEntrega("E");
        verificar(rede.otimizar(rede.calcularTabela()).getCustoTotal() == 10, "Rede editada");
        rede.removerConexao("E", "A");
        verificar(!rede.otimizar(rede.calcularTabela()).isViavel(), "Sem retorno após edição");
        rede.removerLocal("E");
        verificar(rede.getEntregas().quantidadeNos() == 3, "Entrega removida junto ao local");
        rede.removerLocal("A");
        verificar(rede.getOrigem() == null, "Origem removida");
        rejeitar(() -> rede.calcularTabela());

        ServicoRotas grande = new ServicoRotas(true);
        grande.adicionarLocal("A");
        grande.definirOrigem("A");
        rejeitar(() -> grande.calcularTabela());
        for (int i = 0; i <= ServicoRotas.MAX_ENTREGAS; i++) {
            grande.adicionarLocal("P" + i);
            grande.adicionarEntrega("P" + i);
        }
        rejeitar(() -> grande.calcularTabela());
    }

    private static void testarArquivoInvalido() throws IOException {
        Path arquivo = Files.createTempFile("grafo-invalido-", ".txt");
        try {
            Files.writeString(arquivo, "GRAFO;DIRECIONADO\nVERTICE;A\nARESTA;A;B;3\n");
            try {
                LeitorGrafo.carregar(arquivo);
                throw new AssertionError("Arquivo inválido aceito");
            } catch (IOException e) {
                verificar(e.getMessage().contains("Linha 3"), "Identificar linha inválida");
            }
        } finally {
            Files.deleteIfExists(arquivo);
        }
    }

    // Executa o Main verdadeiro, simulando uma sessão de terminal com várias operações.
    private static void testarMenu() {
        String entrada = "5\n1\n\n2\nE\n3\nA\nE\n1\n3\nE\nA\n1\n"
                + "7\nE\n4\n5\nA\n9\nA\n10\n1\ndados/inexistente.txt\n10\n0\n";
        InputStream anterior = System.in;
        PrintStream saidaAnterior = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream(entrada.getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            Main.main(new String[0]);
        } finally {
            System.setIn(anterior);
            System.setOut(saidaAnterior);
        }

        String texto = buffer.toString(StandardCharsets.UTF_8);
        verificar(texto.contains("5 - Grafos"), "Opção no menu inicial");
        verificar(texto.contains("Vértice adicionado com sucesso"), "Adicionar vértice");
        verificar(texto.contains("Aresta adicionada com sucesso"), "Adicionar aresta");
        verificar(texto.contains("Busca em largura:"), "BFS disponível");
        verificar(texto.contains("Tabela de menores custos"), "Tabela disponível");
        verificar(texto.contains("Distância total: 10.0 km"), "Otimização com alterações");
        verificar(texto.contains("Erro:"), "Arquivo inexistente informado");
        verificar(texto.indexOf("Distância total: 10.0 km") != texto.lastIndexOf("Distância total: 10.0 km"),
                "Falha na leitura não deve apagar a rede anterior");
        verificar(texto.indexOf("Deseja criar qual estrutura?") == texto.lastIndexOf("Deseja criar qual estrutura?"),
                "Não retornar ao menu inicial");
        verificar(!texto.contains("MENU DE CONTATOS"), "Não entrar na agenda");
        verificar(texto.indexOf("MENU DE GRAFOS") != texto.lastIndexOf("MENU DE GRAFOS"),
                "Retornar ao menu de grafos");
    }
}
