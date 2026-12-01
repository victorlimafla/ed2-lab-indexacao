# Laboratório Experimental de Indexação — Hash × BST × AVL

Projeto acadêmico da disciplina **Estrutura de Dados 2**, desenvolvido em Java para comparar o comportamento de uma Tabela Hash, uma Árvore Binária de Busca (BST) e uma Árvore AVL sobre os mesmos registros.

O objetivo é observar como a organização dos dados afeta buscas, inserções, remoções e consultas por intervalo. A escolha de uma estrutura depende das operações predominantes e das garantias necessárias, não apenas do menor resultado em um experimento isolado.

## Autores

- Gustavo Nakano — RA 34229
- Victor Lima — RA 44117

**Curso:** Engenharia de Computação — 4º semestre  
**Professor:** Bruno Moritani

## Tecnologias e requisitos

- JDK **17 ou superior**, com `java` e `javac` disponíveis no PATH.
- Terminal ou IDE Java, como IntelliJ IDEA.
- Git, caso deseje clonar o repositório.

Não são necessárias dependências externas, banco de dados, Maven ou Gradle.

## Compilação e execução

Clone o repositório e entre na pasta:

```sh
git clone https://github.com/victorlimafla/ed2-lab-indexacao.git
cd ed2-lab-indexacao
```

Na raiz do projeto, execute os comandos abaixo, também disponíveis no PowerShell:

```sh
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

O primeiro comando compila os arquivos Java na pasta `out`; o segundo inicia o menu. Para verificar o JDK instalado:

```sh
java -version
javac -version
```

No IntelliJ IDEA, abra o projeto, selecione um JDK 17 ou superior como SDK, marque `src` como **Sources Root**, se necessário, e execute o método `main` da classe `Main`.

## Funcionalidades

| Opção | Operação |
| --- | --- |
| 1 | Gerar dados em ordem crescente, decrescente ou aleatória e construir as três estruturas |
| 2 | Inserir um registro nas três estruturas |
| 3 | Buscar um registro por ID e exibir as inspeções |
| 4 | Remover um registro por ID |
| 5 | Exibir o percurso em ordem da BST e da AVL |
| 6 | Consultar um intervalo inclusivo de IDs |
| 7 | Executar um dos quatro experimentos oficiais |
| 8 | Exibir tamanho, alturas, rotações e métricas da Hash |
| 0 | Encerrar o programa |

A opção 1 substitui os dados anteriormente carregados. Os experimentos criam estruturas próprias e não alteram os registros manipulados no menu. As listagens no console têm limites de exibição para evitar saídas excessivas; as operações processam o conjunto completo.

## Organização do código

Todas as classes ficam em `src`, sem declaração de pacotes.

| Arquivo | Responsabilidade |
| --- | --- |
| `Registro.java` | Modelo fornecido pelo professor: ID, nome, categoria e pontuação |
| `GeradorDados.java` | Geração reproduzível dos registros nas três ordens |
| `MainExemplo.java` | Exemplo de uso do gerador fornecido pelo professor |
| `EstruturaIndexada.java` | Contrato comum de operações e métricas |
| `TabelaHash.java` | Hash com listas encadeadas próprias para tratar colisões |
| `BST.java` | Árvore binária de busca, percursos e contadores |
| `AVL.java` | Árvore balanceada, atualização de alturas e rotações |
| `ExecutadorExperimentos.java` | Construção das cargas, execução e apresentação dos resultados |
| `Main.java` | Menu e interação com o usuário |

As estruturas principais foram implementadas com nós próprios. Coleções auxiliares são utilizadas para armazenar resultados e apoiar percursos, sem substituir a Hash, a BST ou a AVL. As classes `Registro` e `GeradorDados` fornecidas pelo professor foram preservadas.

## Estruturas implementadas

| Estrutura | Organização | Características e limitações |
| --- | --- | --- |
| Tabela Hash | Buckets com listas encadeadas próprias | Acesso direto ao bucket pela função hash; colisões aumentam as cadeias; não mantém ordem por ID |
| BST | Nós com filhos esquerdo e direito, ordenados por ID | Permite percursos ordenados e poda em intervalos; pode degenerar com entradas ordenadas |
| AVL | Árvore de busca com alturas armazenadas e rebalanceamento | Mantém altura logarítmica após inserções e remoções; exige atualização das alturas e rotações |

Nas três estruturas, estão disponíveis inserção, busca, remoção, consulta de tamanho e consulta por intervalo. A Hash percorre os registros para responder intervalos; as árvores aproveitam a ordem das chaves para evitar regiões incompatíveis com a consulta.

## Regras das estruturas

- **Chave:** o atributo `id` identifica unicamente cada registro.
- **Duplicatas:** a inserção devolve `false` e mantém o registro original.
- **Chave ausente:** a busca devolve `null` e a remoção devolve `false`.
- **Intervalos:** os limites são inclusivos; consultas sem resultados devolvem um vetor vazio.
- **Hash:** utiliza `Math.floorMod(id, capacidade)`, capacidade fixa de 5.000 nos experimentos e encadeamento separado, sem redimensionamento automático.
- **BST:** organiza os IDs, mas não realiza balanceamento.
- **AVL:** mantém o balanceamento após inserções e remoções com rotações simples ou duplas.

Nome, categoria e pontuação acompanham os registros, mas não são chaves dos experimentos oficiais. A proposta de índice por pontuação é uma discussão conceitual do relatório.

## Experimentos

Selecione **7** no menu e, em seguida, o número do experimento. Não é necessário carregar dados previamente.

| Número | Experimento | Entrada e operações |
| --- | --- | --- |
| 1 | Busca exata por ID | 10.000 registros em ordem aleatória; 1.000 buscas, com 800 IDs existentes e 200 inexistentes |
| 2 | Efeito da ordem de inserção | BST e AVL reconstruídas com 1.000 registros nas ordens aleatória, crescente e decrescente |
| 3 | Consulta por intervalo | 10.000 registros em ordem aleatória; consulta inclusiva de 4.000 a 6.000 |
| 4 | Crescimento da entrada | Repetição da busca exata com 1.000, 5.000 e 10.000 registros; 1.000 buscas por tamanho |

O gerador usa sementes fixas. Nos experimentos de busca, a sequência também é reproduzível, com semente `12345`, e é aplicada igualmente às três estruturas. As medições partem de contadores zerados; no experimento 2, isso é garantido pela criação de novas árvores para cada ordem.

### Interpretação das métricas

- **Inspeções:** quantidade de nós ou entradas cujas chaves são examinadas. Referências nulas e buckets vazios não contam como inspeções.
- **Altura:** medida em arestas; árvore vazia tem altura −1 e folha tem altura 0.
- **Rotações AVL:** cada rotação elementar conta uma unidade; uma rotação dupla conta duas.
- **Colisões:** inserções de novas chaves em buckets já ocupados.
- **Fator de carga:** quantidade de registros dividida pela capacidade da Hash.

As inspeções não medem tempo de execução nem todo o trabalho de atualização das alturas e balanceamento. As saídas das árvores são naturalmente ordenadas por ID; a Hash não aplica ordenação posterior para produzir os resultados de intervalo.

## Resultados dos experimentos

Os valores abaixo foram obtidos com as cargas e sementes descritas neste README. Médias de inspeções são apresentadas com duas casas decimais.

### Experimento 1 — Busca exata

Para 10.000 registros e a mesma sequência de 1.000 buscas:

| Estrutura | Média de inspeções | Máximo de inspeções | Altura |
| --- | ---: | ---: | ---: |
| Hash | 1,61 | 2 | — |
| BST | 15,75 | 35 | 35 |
| AVL | 12,48 | 16 | 15 |

A Hash registrou 5.000 colisões na construção e fator de carga 2,00. Os IDs sequenciais distribuem-se uniformemente pelos 5.000 buckets, formando cadeias de dois registros. Esse padrão favorece a busca exata e não representa todos os conjuntos de chaves possíveis.

### Experimento 2 — Ordem de inserção

| Ordem | Estrutura | Altura | Nós visitados nas inserções | Rotações |
| --- | --- | ---: | ---: | ---: |
| Aleatória | BST | 23 | 12.373 | — |
| Aleatória | AVL | 11 | 8.750 | 687 |
| Crescente | BST | 999 | 499.500 | — |
| Crescente | AVL | 9 | 8.977 | 990 |
| Decrescente | BST | 999 | 499.500 | — |
| Decrescente | AVL | 9 | 8.977 | 990 |

Com entrada ordenada, a BST forma uma cadeia e acumula `N(N−1)/2` visitas na construção. A AVL realiza rotações para manter altura logarítmica. 

### Experimento 3 — Consulta por intervalo

Para 10.000 registros e intervalo inclusivo [4.000, 6.000]:

| Estrutura | Registros encontrados | Inspeções | Saída naturalmente ordenada por ID |
| --- | ---: | ---: | --- |
| Hash | 2.001 | 10.000 | Não |
| BST | 2.001 | 2.025 | Sim |
| AVL | 2.001 | 2.009 | Sim |

A Hash examina todos os registros. As árvores aproveitam sua ordenação para restringir o percurso e produzem os resultados em ordem crescente, sem aplicar uma ordenação posterior.

### Experimento 4 — Crescimento da entrada

Para cada tamanho, foram realizadas 1.000 buscas: 800 por IDs existentes e 200 por inexistentes.

| Registros | Estrutura | Média de inspeções | Máximo de inspeções | Altura |
| --- | --- | ---: | ---: | ---: |
| 1.000 | Hash | 0,80 | 1 | — |
| 1.000 | BST | 12,50 | 24 | 23 |
| 1.000 | AVL | 9,36 | 12 | 11 |
| 5.000 | Hash | 1,00 | 1 | — |
| 5.000 | BST | 13,50 | 29 | 28 |
| 5.000 | AVL | 11,61 | 14 | 14 |
| 10.000 | Hash | 1,61 | 2 | — |
| 10.000 | BST | 15,75 | 35 | 35 |
| 10.000 | AVL | 12,48 | 16 | 15 |

| Registros | Capacidade da Hash | Colisões na construção | Fator de carga |
| --- | ---: | ---: | ---: |
| 1.000 | 5.000 | 0 | 0,20 |
| 5.000 | 5.000 | 0 | 1,00 |
| 10.000 | 5.000 | 5.000 | 2,00 |

A média de 0,80 na Hash com 1.000 registros ocorre porque as buscas inexistentes dessa carga atingem buckets vazios, que não geram inspeções de chaves. Com capacidade fixa, o crescimento da entrada aumenta o fator de carga e pode aumentar as cadeias. Nas árvores, o crescimento dos caminhos de busca está relacionado à altura e ao balanceamento.

## Cenários de uso e limitações

- **Busca exata intensiva:** a Hash é adequada quando as chaves se distribuem bem e consultas ordenadas são raras; o desempenho depende das colisões e do fator de carga.
- **Consultas ordenadas e por intervalo:** a AVL combina ordenação por ID com altura limitada, oferecendo caminhos de acesso previsíveis.
- **Atualizações frequentes:** a AVL preserva o balanceamento após inserções e remoções; a BST pode sofrer com a ordem de chegada dos registros.
- **Consulta por faixa de pontuação:** os índices atuais são organizados por ID. Um índice adicional, como uma AVL por `(pontuação, id)`, permitiria atender esse requisito, mas é apenas uma proposta conceitual do relatório.

O programa trabalha em memória, sem persistência em arquivos. A Hash não possui redimensionamento automático, e os resultados das cargas sintéticas não devem ser generalizados para qualquer distribuição de dados. A interpretação completa, as justificativas e as conclusões estão no relatório técnico do projeto.

## Verificação do programa

Após compilar, utilize o menu para verificar as operações nas três estruturas:

1. Carregue uma base pela opção 1 e confira os tamanhos pela opção 8.
2. Busque um ID existente e outro inexistente pela opção 3.
3. Tente inserir um ID já armazenado: as três estruturas devem rejeitá-lo sem sobrescrever o registro original.
4. Insira um novo registro, confirme a busca, remova-o e confira que ele deixou de ser encontrado.
5. Consulte um intervalo com resultados e outro sem resultados pela opção 6.
6. Confira o percurso crescente das árvores pela opção 5.
7. Execute os quatro experimentos pela opção 7 e compare as saídas com as tabelas deste README.

Os experimentos podem ser executados repetidamente: suas estruturas são reconstruídas e as sementes fixas permitem reproduzir as medições. A validação do projeto também contempla estruturas vazias, remoção da raiz e de nós com diferentes quantidades de filhos, colisões e rotações simples e duplas.
