package entrada;

import aplicacao.ServicoRotas;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Carrega uma rede fictícia de um arquivo de texto separado por ponto e vírgula.
 * O arquivo é validado antes de substituir a rede em uso no menu.
 */
public final class LeitorGrafo {
    private LeitorGrafo() {
    }

    public static ServicoRotas carregar(Path caminho) throws IOException {
        ServicoRotas rede = null;
        int numero = 0;

        try (BufferedReader leitor = Files.newBufferedReader(caminho, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                numero++;
                // Alguns editores salvam UTF-8 com BOM no início do arquivo.
                if (numero == 1 && linha.startsWith("\uFEFF")) {
                    linha = linha.substring(1);
                }
                linha = linha.trim();
                if (linha.isEmpty() || linha.startsWith("#")) {
                    continue;
                }

                String[] dados = linha.split(";", -1);
                for (int i = 0; i < dados.length; i++) {
                    dados[i] = dados[i].trim();
                }

                try {
                    if (rede == null) {
                        exigirCampos(dados, 2);
                        if (!dados[0].equals("GRAFO")) {
                            throw new IllegalArgumentException("A primeira linha deve definir o tipo de grafo.");
                        }
                        if (dados[1].equals("DIRECIONADO")) {
                            rede = new ServicoRotas(true);
                        } else if (dados[1].equals("NAO_DIRECIONADO")) {
                            rede = new ServicoRotas(false);
                        } else {
                            throw new IllegalArgumentException("Tipo de grafo inválido.");
                        }
                        continue;
                    }

                    switch (dados[0]) {
                        case "VERTICE":
                            exigirCampos(dados, 2);
                            rede.adicionarLocal(dados[1]);
                            break;
                        case "ARESTA":
                            exigirCampos(dados, 4);
                            rede.adicionarConexao(dados[1], dados[2],
                                    Float.parseFloat(dados[3].replace(',', '.')));
                            break;
                        case "ORIGEM":
                            exigirCampos(dados, 2);
                            if (rede.getOrigem() != null) {
                                throw new IllegalArgumentException("A origem já foi definida.");
                            }
                            rede.definirOrigem(dados[1]);
                            break;
                        case "ENTREGA":
                            exigirCampos(dados, 2);
                            rede.adicionarEntrega(dados[1]);
                            break;
                        default:
                            throw new IllegalArgumentException("Registro desconhecido: " + dados[0]);
                    }
                } catch (IllegalArgumentException e) {
                    throw new IOException("Linha " + numero + ": " + e.getMessage(), e);
                }
            }
        }

        if (rede == null) {
            throw new IOException("Arquivo sem definição de grafo.");
        }
        return rede;
    }

    private static void exigirCampos(String[] dados, int quantidade) {
        if (dados.length != quantidade) {
            throw new IllegalArgumentException("Quantidade de campos inválida.");
        }
        for (String campo : dados) {
            if (campo.isEmpty()) {
                throw new IllegalArgumentException("Campo vazio.");
            }
        }
    }
}
