## Técnicas de Programação e Análise de Algoritmos

Este repositório reúne os três trabalhos desenvolvidos em Java para a disciplina de Técnicas de Programação e Análise de Algoritmos (TPA). Os dois primeiros utilizam uma **agenda de contatos** para aplicar estruturas de dados genéricas. O terceiro utiliza grafos para otimizar rotas de múltiplas entregas.

- **Trabalho 1 — Listas Encadeadas:** implementação de listas genéricas ordenadas e desordenadas.
- **Trabalho 2 — Árvores Binárias e AVL:** implementação de árvores binárias de busca, árvores AVL e comparação de complexidade entre diferentes estruturas e formatos de árvore.

- **Trabalho 3 — Grafos:** biblioteca genérica de grafos e aplicativo de terminal para otimização de rotas de entrega.

A agenda do Trabalho 1 foi aproveitada no Trabalho 2. As classes das listas continuam disponíveis, e o programa principal permite escolher a estrutura utilizada.

## Objetivos

### Trabalho 1 — Listas Encadeadas

- Implementar uma lista encadeada genérica em Java, utilizando **Generics**.
- Permitir listas ordenadas ou desordenadas, definidas no construtor por um `Comparator<T>` e um valor booleano.
- Implementar a interface `IColecao<T>`, com os métodos `adicionar`, `pesquisar`, `remover` e `quantidadeNos`.
- Utilizar uma agenda de contatos com nome e telefone, evitando o cadastro de telefones duplicados.
- Analisar o tempo de carregamento, pesquisa e remoção com diferentes volumes de dados.

### Trabalho 2 — Árvores Binárias e AVL

- Implementar a classe genérica `ArvoreBinaria<T>`, herdando de `ArvoreBinariaBase<T>` e utilizando `Comparator<T>` para definir a indexação.
- Implementar os métodos de inserção, pesquisa, remoção, contagem de nós, altura e caminhamentos em nível e em ordem.
- Adaptar a agenda para permitir a escolha de uma árvore binária, além das listas do Trabalho 1.
- Implementar `ArvoreAVL<T>`, herdando de `ArvoreBinaria<T>`, com inserção e remoção balanceadas por rotações.
- Comparar o desempenho de árvores binárias degeneradas, árvores binárias perfeitamente balanceadas e árvores AVL.
- Analisar matematicamente a complexidade dos algoritmos e pesquisar implementações de árvores disponíveis na biblioteca padrão de Java.

### Trabalho 3 — Grafos

- Representar grafos genéricos por listas de adjacências, utilizando a lista e a fila próprias.
- Criar, consultar e remover vértices e arestas; realizar BFS e detectar ciclos.
- Calcular caminhos mínimos com Dijkstra e encontrar a ordem de entregas de menor custo por busca exaustiva do Caixeiro-Viajante.
- Carregar redes fictícias por arquivo, modificá-las pelo terminal e apresentar a rota com retorno à origem.

## Organização dos arquivos

Os arquivos Java estão organizados em pacotes por responsabilidade. O ponto de entrada dos três trabalhos é `agenda.Main`.

| Pasta | Responsabilidade |
|---|---|
| `agenda/` | Main (menus no terminal) e classes da agenda e das árvores |
| `estruturas/` | Lista encadeada, fila encadeada, nós e interface de coleção |
| `grafos/` | Biblioteca genérica de grafos, vértices, arestas, BFS e detecção de ciclos |
| `algoritmos/` | Dijkstra, tabela de custos, PCV e classes de resultados |
| `aplicacao/` | Regras de negócio e gerenciamento de origem e entregas |
| `entrada/` | Leitura e validação dos arquivos |
| `dados/` | Redes fictícias de exemplo |
| `documentos/` | Documentos acadêmicos já presentes no repositório |
| `.github/workflows/` | Compilação e verificações automáticas |

### Arquivos dos trabalhos anteriores

| Arquivo | Descrição |
|---|---|
| `agenda/Main.java` | Programa principal: menu da agenda, operações com contatos, leitura do arquivo e medição de tempos. |
| `agenda/Contato.java` | Representa um contato, com nome e telefone. |
| `estruturas/IColecao.java` | Interface compartilhada pelas listas e árvores, com as operações básicas. |
| `estruturas/ListaEncadeada.java` | Implementação genérica das listas ordenadas e desordenadas do Trabalho 1. |
| `estruturas/No.java` | Nó utilizado pela lista encadeada. |
| `agenda/ArvoreBinariaBase.java` | Classe abstrata fornecida pelo professor, com o comparador e os métodos obrigatórios das árvores. |
| `agenda/ArvoreBinaria.java` | Árvore binária de busca genérica, com operações recursivas, cálculo de altura e caminhamentos. |
| `agenda/NoArvore.java` | Nó utilizado nas árvores, com valor, filhos esquerdo e direito e altura para a AVL. |
| `agenda/ArvoreAVL.java` | Árvore AVL com inserção, remoção, cálculo do fator de balanceamento e rotações. |
| `agenda/GeradorContatos.java` | Gera arquivos com contatos em ordem crescente ou em uma ordem de inserção que produz uma árvore binária balanceada. |

O relatório do Trabalho 1 também está disponível no repositório, na pasta `documentos/`.

## Funcionamento da agenda

Ao iniciar `Main.java`, o usuário escolhe a estrutura que armazenará os contatos:

```text
1 - Lista Encadeada Ordenada (Nome)
2 - Lista Encadeada Desordenada
3 - Árvore Binária (Indexada por Telefone)
4 - Árvore AVL (Indexada por Telefone)
5 - Grafos (Otimização de rotas de entrega)
```

Ao escolher uma das opções 1 a 4, o menu da agenda permite:

1. Carregar contatos do arquivo `entrada.txt`.
2. Adicionar um contato manualmente.
3. Pesquisar um contato pelo nome.
4. Pesquisar um contato pelo telefone.
5. Remover um contato pelo telefone.
6. Alterar os dados de um contato existente.
7. Sair e mostrar a quantidade de contatos.
8. Consultar a altura da árvore (disponível quando uma árvore binária ou AVL é escolhida).

**Formato dos contatos:** o mesmo arquivo funciona para listas e árvores. Cada linha deve conter um nome e um telefone separados por ponto e vírgula:

```text
Ana Almeida;27900000001
Bruno Almeida;27900000002
Carlos Almeida;27900000003
```

O programa verifica se o telefone já existe antes de inserir um contato. A leitura do arquivo também preserva essa checagem de duplicidade.

### Critérios de pesquisa

- **Listas:** a lista ordenada utiliza o nome como critério de organização; as pesquisas da agenda percorrem os nós usando a comparação de `Contato`.
- **Árvore binária e AVL:** os nós são indexados pelo **telefone**, usando um `Comparator<Contato>`.
- **Pesquisa por nome nas árvores:** como os nós estão organizados por telefone, a busca por nome precisa percorrer as subárvores até encontrar o contato. Por isso, ela não tem a mesma vantagem da busca pelo telefone.

## Implementação das árvores — Trabalho 2

### Árvore binária de busca

A classe `ArvoreBinaria<T>` herda de `ArvoreBinariaBase<T>` e implementa `IColecao<T>` por meio dessa classe-base. O comparador recebido no construtor define a ordenação dos elementos.

A implementação inclui:

- `adicionar`: insere um valor respeitando a ordem definida pelo comparador e não insere chaves repetidas;
- `pesquisar`: encontra um valor pelo critério de indexação;
- `remover`: remove um nó, tratando os casos de zero, um ou dois filhos;
- `quantidadeNos`: retorna a quantidade de elementos armazenados;
- `altura`: calcula a maior distância da raiz até uma folha (árvore vazia tem altura `-1`);
- `caminharEmNivel`: percorre a árvore por níveis;
- `caminharEmOrdem`: percorre os nós na sequência esquerda, raiz e direita.

### Árvore AVL

A classe `ArvoreAVL<T>` herda de `ArvoreBinaria<T>` e sobrescreve `adicionar` e `remover` para manter a árvore balanceada após essas operações.

A AVL armazena a altura em cada nó e utiliza o fator de balanceamento:

```text
FB = altura do filho direito - altura do filho esquerdo
```

Quando necessário, realiza rotações à esquerda, à direita, esquerda-direita ou direita-esquerda. Os métodos herdados de pesquisa, caminhamento e contagem continuam disponíveis.

## Geração dos arquivos de teste — Trabalho 2

O arquivo `GeradorContatos.java` foi adaptado da estratégia de geração de dados apresentada pelo professor Victorio Albani de Carvalho em [GeradorArquivos](https://github.com/victoriocarvalho/GeradorArquivos).

O gerador produz **dois arquivos para cada tamanho**, sempre com os mesmos contatos e no formato `Nome;Telefone`:

- **Ordenado:** telefones em ordem crescente. A inserção em uma árvore binária comum produz uma árvore degenerada.
- **Balanceado:** contatos inseridos começando pelo elemento central de cada intervalo e seguindo recursivamente pelas duas metades. A inserção em uma árvore binária comum produz uma árvore perfeitamente balanceada.

São utilizados quatro tamanhos: **8.191, 16.383, 32.767 e 65.535**

Os arquivos balanceados são utilizados para avaliar a árvore binária comum com menor altura. Os ordenados são utilizados para comparar a árvore binária degenerada com a AVL.

## Como executar

### 1. Preparar o ambiente

Recomenda-se o **JDK 21**, utilizado no GitHub Actions. É necessário ter um JDK instalado, com os comandos `javac` e `java` disponíveis no terminal.

Clone o repositório e entre na pasta:

```bash
git clone https://github.com/DaviCSS/trabalhoTPA.git
cd trabalhoTPA
```

Compile os arquivos Java:

```bash
javac -encoding UTF-8 -d build agenda/*.java estruturas/*.java grafos/*.java algoritmos/*.java aplicacao/*.java entrada/*.java
```

### 2. Executar o programa

```bash
java -cp build agenda.Main
```

Escolha uma das quatro estruturas da agenda ou a opção 5 para grafos. Execute a partir da raiz do repositório para localizar os arquivos de exemplo.

Para carregar contatos, coloque o arquivo `entrada.txt` na pasta em que o programa será executado.

### 3. Gerar os arquivos de teste

Depois de compilar, execute:

```bash
java -cp build agenda.GeradorContatos
```

O gerador criará os oito arquivos `.txt` descritos acima, na pasta de execução.

### 4. Testar um arquivo

O programa `Main` lê especificamente o arquivo `entrada.txt`. Portanto, antes de um teste, faça uma cópia do arquivo desejado com esse nome.

Selecione a árvore binária ou AVL, escolha **1 - Carregar dados de arquivo** e execute as pesquisas e a remoção desejadas.

### 5. Cuidados com árvores degeneradas

Na árvore binária comum, os arquivos ordenados formam uma cadeia muito profunda. Como as operações foram implementadas de forma recursiva, testes com dezenas de milhares de nós podem ocasionar `StackOverflowError` na configuração padrão do Java.

## Análise empírica

O programa utiliza `System.nanoTime()` para medir as operações.

- **Carregamento:** o menu exibe o tempo total em milissegundos; essa medição inclui a leitura do arquivo e a checagem de duplicidade antes de cada inserção.
- **Pesquisa por telefone:** busca por um contato utilizando a chave de indexação das árvores.
- **Pesquisa por nome:** busca pelo nome do mesmo contato, exigindo percorrer as subárvores quando a estrutura é indexada por telefone.
- **Remoção por telefone:** remove o contato após as pesquisas.

No Trabalho 2, a análise empírica compara árvores degeneradas, árvores balanceadas e AVL nos quatro tamanhos gerados, além de permitir uma comparação com as listas do Trabalho 1.


## Trabalho 3 — Otimização de rotas para múltiplas entregas

O programa recebe uma rede de locais, as distâncias entre eles, um ponto de partida e os destinos de entrega. O objetivo é encontrar o menor custo total para atender todas as entregas e retornar à origem. Os locais intermediários podem ser atravessados várias vezes.

A biblioteca `Grafo<T>` suporta grafos direcionados e não direcionados, ponderados ou não. A aplicação utiliza grafos ponderados e distâncias em quilômetros, com pesos `float` finitos e não negativos. As somas de distâncias usam `double`.

### Menu de grafos

Ao escolher 5 no menu inicial, o programa permanece na área de grafos após cada operação:

```text
1. Carregar grafo de arquivo
2. Adicionar vértice
3. Adicionar aresta
4. Exibir grafo, origem e entregas
5. Realizar busca em largura (BFS)
6. Definir origem das entregas
7. Adicionar entrega
8. Remover entrega
9. Calcular menores caminhos (Dijkstra)
10. Calcular melhor rota de entregas (Dijkstra + PCV)
11. Remover vértice
12. Remover aresta
13. Verificar existência de ciclos
0. Sair
```

### Teste rápido

1. Execute `java -cp build agenda.Main` na raiz do projeto.
2. Digite **5** para entrar na área de grafos.
3. Digite **1** e pressione Enter no caminho do arquivo para carregar `dados/grafo1.txt`.
4. Digite **10** para calcular a rota.

Resultado esperado:

```text
Combinações examinadas: 6
Sequência de entregas: A -> C -> B -> D -> A
Trajeto completo: A -> C -> X -> B -> D -> A
Distância total: 8.0 km
```

A opção 5 permite informar uma origem para visitar somente os vértices alcançáveis ou pressionar Enter para percorrer o grafo inteiro. A opção 9 mostra caminhos mínimos a partir de um vértice. A opção 10 usa a origem e as entregas cadastradas e exibe a matriz de menores custos, a sequência planejada e o trajeto efetivo.

### Arquivos de entrada

Os arquivos de texto utilizam UTF-8 e campos separados por ponto e vírgula. Linhas vazias e comentários iniciados por `#` são ignorados. O primeiro registro define o tipo de grafo. Declare os vértices antes de referenciá-los nas arestas, na origem ou nas entregas.

```text
GRAFO;DIRECIONADO
VERTICE;A
VERTICE;B
ARESTA;A;B;2.5
ARESTA;B;A;3
ORIGEM;A
ENTREGA;B
```

Use `GRAFO;NAO_DIRECIONADO` para conexões nos dois sentidos. Os pesos aceitam ponto ou vírgula decimal. A origem e as entregas podem ser definidas depois pelo menu. A origem não pode também ser uma entrega.

| Arquivo | Cenário | Resultado esperado |
|---|---|---|
| `dados/grafo1.txt` | Três entregas, rede direcionada | 8 km; 6 combinações |
| `dados/grafo2.txt` | Duas entregas, rede não direcionada | 12 km; 2 combinações |
| `dados/grafo3.txt` | Rede sem retorno à origem | Rota inviável |

Após carregar um arquivo, o usuário pode editar a rede e recalcular a rota. As alterações ficam em memória durante a sessão; não são salvas no arquivo. Um novo carregamento válido substitui a rede atual. Se o carregamento falhar, a rede anterior é preservada.

### Implementação e algoritmos

- **Listas de adjacências:** `Grafo<T>` guarda uma `ListaEncadeada<Vertice<T>>`; cada vértice guarda a sua lista de arestas. Uma conexão não direcionada é registrada nos dois sentidos, exceto laços.
- **BFS:** usa `FilaEncadeada<T>`, marca os vértices ao enfileirar e percorre inclusive regiões desconexas no caminhamento completo.
- **Detecção de ciclos:** DFS com estados de visita; em grafos não direcionados, ignora a ligação de retorno ao pai.
- **Dijkstra:** executado uma vez a partir de cada ponto relevante (origem e entregas). Armazena distâncias e predecessores, inclusive caminhos que passam por locais intermediários.
- **Caixeiro-Viajante:** enumera todas as permutações de entregas com origem fixa, acumula os custos da tabela de Dijkstra e inclui a volta à origem. Não usa heurística. Se houver empate, mantém a primeira sequência de menor custo.

### Complexidade

V = quantidade de vértices, E = quantidade de arestas, N = quantidade de entregas, K = N + 1 (pontos relevantes).

| Operação | Tempo no pior caso | Espaço auxiliar |
|---|---|---|
| Buscar/adicionar vértice | O(V) | O(1) |
| Buscar/adicionar/remover aresta | O(V + grau de saída), incluindo busca dos vértices e, na remoção não direcionada, dos dois sentidos | O(1) |
| Remover vértice | O(V + E) | O(1) |
| BFS | O(V + E) | O(V) |
| Detecção de ciclos | O(V + E) | O(V) |
| Dijkstra, uma origem | O(V² + E) | O(V) |
| Tabela de custos (K execuções) | O(K × (V² + E)) | O(KV + K²) |
| Busca exaustiva do PCV | O(N × N!) | O(N) |
| Reconstruir trajeto completo | O(KV) | O(KV), incluindo a lista de saída |

A representação do grafo ocupa O(V + E). O acesso a um custo da matriz é O(1). As complexidades consideram operações de comparação de valores de custo constante. O espaço da busca do PCV não inclui a tabela de custos.

O aplicativo limita cada cálculo a 10 entregas devido ao crescimento fatorial (10! = 3.628.800). A biblioteca genérica não impõe esse limite. O programa trabalha com dados fictícios, sem mapas, trânsito em tempo real, janelas de entrega ou múltiplos veículos.

### Verificação

O GitHub Actions compila o projeto e executa verificações do terminal para os trabalhos anteriores e o aplicativo de grafos. Não é necessário instalar bibliotecas externas nem manter uma pasta de testes para executar o programa.

## Integrantes do projeto

| Integrantes |
|---|
| Alice Lourenço dos Reis |
| Davi Campos Sutil |
| Karyna Martins Carbas |
