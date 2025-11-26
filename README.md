# Alocador de Memória - Buddy Binário

> 📚 **Documentação Completa**: Veja o [INDICE.md](INDICE.md) para navegar por toda a documentação do projeto.

## Descrição

Sistema de alocação de memória implementado em Java utilizando o algoritmo **Buddy Binário** para gerenciar uma memória principal de **4 MB** (4.194.304 bytes).

O alocador recebe uma lista de programas a partir de um arquivo TXT e realiza alocação dinâmica durante a execução, seguindo o esquema buddy binário (blocos de tamanho potência de 2, com divisões e fusões de "buddies").

## Características da Implementação

### Conformidade com Restrições

O código **não utiliza**:
- ❌ Estruturas de dados de alto nível (Vector, ArrayList, LinkedList, HashMap, etc.)
- ❌ StringBuilder ou classes similares
- ❌ Arrays multidimensionais
- ❌ Propriedade `.length` de arrays e strings (gerenciamento manual de tamanhos)
- ❌ Tratamento de exceções (try/catch/throws) no código principal
- ✅ Apenas tipos primitivos (int, long, boolean, char, double) e String

**Observação:** O código de leitura do arquivo (`ProgramFileReader.java`) pode utilizar recursos da biblioteca padrão Java (BufferedReader, FileReader) conforme permitido pela especificação.

## Estrutura do Projeto

```
RecuperacaoCiberfisico/
├── src/
│   ├── Main.java                  # Classe principal e geração de relatórios
│   ├── BuddyAllocator.java        # Lógica do alocador buddy binário
│   ├── MemoryBlock.java           # Representação de blocos de memória
│   └── ProgramFileReader.java     # Leitura do arquivo de entrada
├── programas.txt                  # Arquivo de exemplo com 20 programas
└── README.md                      # Este arquivo
```

## Como Compilar

### Opção 1: Compilação manual
```bash
cd src
javac Main.java BuddyAllocator.java MemoryBlock.java ProgramFileReader.java
```

### Opção 2: Compilação de uma vez
```bash
javac src/*.java
```

## Como Executar

### Executar com o arquivo padrão (programas.txt)
```bash
java -cp src Main
```

### Executar com um arquivo customizado
```bash
java -cp src Main caminho/para/arquivo.txt
```

## Formato do Arquivo de Entrada

O arquivo TXT deve conter uma lista de programas, um por linha, no formato:

```
ROTULO TAMANHO_KB
```

**Exemplo:**
```
A 512
B 1024
C 256
D 300
```

Onde:
- **ROTULO**: identificador do programa (ex: A, B, C, ...)
- **TAMANHO_KB**: tamanho do programa em kilobytes (entre 1 e 2048)

## Funcionamento do Algoritmo Buddy Binário

### Conceito

O algoritmo Buddy Binário divide a memória em blocos de tamanhos que são potências de 2. Quando um programa precisa ser alocado:

1. **Encontra o menor bloco** de potência de 2 que comporte o tamanho solicitado
2. Se não houver bloco do tamanho exato, **divide um bloco maior** recursivamente em dois "buddies" (companheiros)
3. Aloca o programa no bloco adequado
4. Quando blocos são liberados, **mescla buddies adjacentes** livres de volta

### Estrutura de Dados

- **Array simples de blocos**: Sem uso de ArrayList ou outras estruturas de alto nível
- **Gerenciamento manual de contadores**: Variável `blockCount` controla o número de blocos
- **Blocos livres e ocupados**: Cada `MemoryBlock` tem um flag `isFree`

### Estratégia de Alocação

**First Fit**: O alocador percorre a lista de blocos e seleciona o **primeiro bloco livre** que seja adequado para o tamanho solicitado. Se o bloco for maior que o necessário, ele é dividido até o tamanho correto.

### Divisão de Blocos

Quando um bloco precisa ser dividido:
1. O bloco é removido da lista
2. Dois novos blocos de tamanho igual (metade do original) são criados
3. Os dois "buddies" são adicionados à lista

### Fusão de Buddies

Quando um bloco é liberado:
1. O sistema procura por seu "buddy" (bloco adjacente de mesmo tamanho)
2. Se o buddy também estiver livre, os dois são mesclados em um bloco maior
3. Este processo continua recursivamente até não haver mais buddies livres adjacentes

## Saída do Programa

O programa gera um relatório completo contendo:

### 1. Processo de Alocação
- Lista de cada programa sendo alocado
- Status de sucesso ou falha de cada alocação

### 2. Memória Livre
- Total de memória livre em bytes e KB
- Número de blocos livres (fragmentação)
- Detalhes de cada bloco livre (posição e tamanho)

### 3. Programas Alocados
Tabela detalhada com:
- **Rótulo do programa** (A, B, C, ...)
- **Tamanho real do programa** (bytes solicitados)
- **Tamanho do bloco alocado** (potência de 2)
- **Posição na memória** (endereço inicial)

### 4. Estatísticas de Uso
- Memória total alocada em blocos
- Memória efetivamente usada pelos programas
- Desperdício interno (fragmentação interna)
- Porcentagem de desperdício

## Decisões de Projeto

### 1. Representação da Memória
- **Abordagem**: Lista de blocos em vez de bitmap ou árvore binária
- **Vantagem**: Simplicidade de implementação sem estruturas complexas
- **Desvantagem**: Busca linear (O(n)) para encontrar blocos livres

### 2. Estratégia First Fit
- **Escolha**: Primeira adequada (first fit) em vez de melhor adequada (best fit)
- **Razão**: Reduz tempo de busca e funciona bem com o buddy system
- **Alternativa considerada**: Best fit seria mais eficiente em uso de memória, mas requer mais busca

### 3. Tamanho Mínimo de Bloco
- **Valor**: 1 KB (1024 bytes)
- **Razão**: Balanceia entre granularidade e desperdício de memória
- **Impacto**: Programas muito pequenos (< 1KB) desperdiçam espaço, mas reduz fragmentação

### 4. Gerenciamento Manual de Arrays
- **Implementação**: Variável `blockCount` mantida manualmente
- **Operações**: `addBlock()` e `removeBlock()` com shift manual de elementos
- **Complexidade**: O(n) para remoção, mas mantém conformidade com restrições

### 5. Comparação de Strings
- **Método personalizado**: Implementação manual de `equals()` para strings
- **Razão**: Evita uso direto de métodos de String que usam `.length` internamente
- **Abordagem**: Conversão para array de chars e iteração manual

## Exemplo de Saída

```
================================================================
    ALOCADOR DE MEMÓRIA - BUDDY BINÁRIO
    Memória Total: 4 MB (4194304 bytes)
    Bloco Mínimo: 1 KB (1024 bytes)
================================================================

Arquivo de entrada: programas.txt

Total de programas lidos: 20

=== INICIANDO ALOCAÇÕES ===

Alocando programa A (512 KB)... OK
Alocando programa B (1024 KB)... OK
Alocando programa C (256 KB)... OK
...

Alocações bem-sucedidas: 18
Alocações falhadas: 2

================================================================
    RELATÓRIO FINAL DE MEMÓRIA
================================================================

--- MEMÓRIA LIVRE ---
Total livre: 131072 bytes (128 KB)

--- FRAGMENTAÇÃO ---
Número de blocos livres: 3

--- PROGRAMAS ALOCADOS ---
Número de programas alocados: 18

Detalhes dos programas alocados:
┌─────────┬──────────────┬──────────────┬──────────────┐
│ Programa│ Tamanho Real │ Bloco Alocado│   Posição    │
├─────────┼──────────────┼──────────────┼──────────────┤
│ A       │ 524288 B ... │ 524288 B ... │             0│
│ B       │ 1048576 B ...│ 1048576 B ...│        524288│
...
└─────────┴──────────────┴──────────────┴──────────────┘

--- ESTATÍSTICAS DE USO ---
Memória alocada (blocos): 4063232 bytes (3968 KB)
Memória efetivamente usada: 3850240 bytes (3760 KB)
Desperdício interno: 212992 bytes (208 KB)
Porcentagem de desperdício: 5.24%

================================================================
```

## Testes

O arquivo `programas.txt` contém 20 programas de teste com tamanhos variados:
- Pequenos (1-256 KB)
- Médios (300-1024 KB)  
- Grandes (1025-2048 KB)

Isso permite testar diversos cenários de alocação, fragmentação e divisão de blocos.

## Autores

[Incluir nomes dos integrantes do trio aqui]

## Vídeo de Demonstração

[Incluir link do YouTube aqui - máximo 10 minutos]

O vídeo deve conter:
- ✅ Explicação do buddy binário
- ✅ Modelagem da memória e estratégia first fit
- ✅ Explicação de trechos de código (cada integrante)
- ✅ Demonstração do programa em execução
- ✅ Análise do relatório de memória

## Possíveis Melhorias

1. **Otimização de busca**: Implementar listas segregadas por tamanho de bloco
2. **Visualização**: Adicionar representação gráfica da memória
3. **Liberação de memória**: Interface para liberar programas e demonstrar fusão de buddies
4. **Estatísticas avançadas**: Gráficos de fragmentação ao longo do tempo
5. **Diferentes estratégias**: Implementar best fit e worst fit para comparação

## Licença

Este projeto é parte de uma atividade acadêmica da disciplina de Sistemas Operacionais.
