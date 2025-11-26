# Roteiro para o Vídeo de Demonstração
## Duração máxima: 10 minutos

---

## 1. INTRODUÇÃO (1 minuto)
**Responsável: [Integrante 1]**

- Apresentar os integrantes do grupo
- Explicar o objetivo do trabalho: sistema de alocação de memória Buddy Binário
- Mencionar que gerencia 4 MB de memória com blocos de potência de 2

---

## 2. EXPLICAÇÃO DO ALGORITMO BUDDY BINÁRIO (2 minutos)
**Responsável: [Integrante 2]**

### Pontos a abordar:
- **Conceito básico**: 
  - Memória dividida em blocos de tamanhos potência de 2 (1KB, 2KB, 4KB, ..., 4MB)
  - Cada bloco pode ser dividido em dois "buddies" (companheiros) de tamanho igual
  
- **Funcionamento**:
  - Quando um programa precisa de memória, encontra-se o menor bloco potência de 2 que o comporte
  - Se não houver bloco do tamanho exato, divide-se um bloco maior recursivamente
  - Quando blocos são liberados, buddies adjacentes podem ser mesclados de volta
  
- **Vantagens**:
  - Rápida alocação e liberação
  - Reduz fragmentação externa
  - Fácil de implementar

- **Desvantagens**:
  - Fragmentação interna (desperdício dentro dos blocos)
  - Exemplo: programa de 65 KB precisa de bloco de 128 KB (desperdício de 63 KB)

---

## 3. EXPLICAÇÃO DA MODELAGEM (2 minutos)
**Responsável: [Integrante 1]**

### Estrutura de dados (mostrar código):

**MemoryBlock.java**:
- Representa um bloco de memória
- Atributos: posição inicial, tamanho, livre/ocupado, rótulo do programa
- Método `isBuddyOf()`: verifica se dois blocos são buddies

**BuddyAllocator.java**:
- Array simples de blocos (sem ArrayList ou estruturas de alto nível)
- Contador manual `blockCount` (não usa `.length`)
- Estratégia **First Fit**: primeiro bloco adequado encontrado

**Decisões importantes**:
- Tamanho mínimo de bloco: 1 KB
- Não usa exceções, estruturas complexas, arrays multidimensionais
- Gerenciamento manual de tamanhos e posições

---

## 4. EXPLICAÇÃO DO CÓDIGO - PARTE 1 (2 minutos)
**Responsável: [Integrante 3]**

### Mostrar e explicar:

**Método `allocate()` em BuddyAllocator.java**:
```java
public boolean allocate(String programLabel, long programSizeKB)
```
- Converte KB para bytes
- Calcula próxima potência de 2 necessária
- Busca bloco livre adequado
- Divide blocos maiores se necessário
- Aloca o programa

**Método `splitBlock()`**:
- Remove bloco original
- Cria dois buddies de metade do tamanho
- Adiciona ambos à lista de blocos

**Método `nextPowerOfTwo()`**:
- Calcula menor potência de 2 ≥ valor solicitado
- Usa operações bitwise para eficiência

---

## 5. EXPLICAÇÃO DO CÓDIGO - PARTE 2 (1 minuto)
**Responsável: [Integrante 1]**

### Mostrar e explicar:

**Método `mergeBuddies()` em BuddyAllocator.java**:
- Percorre todos os blocos livres
- Identifica pares de buddies adjacentes
- Mescla buddies em bloco maior
- Repete até não haver mais buddies para mesclar

**Método `isBuddyOf()` em MemoryBlock.java**:
- Verifica se dois blocos têm o mesmo tamanho
- Calcula se são adjacentes na memória
- Usa matemática de endereços para determinar buddy

---

## 6. DEMONSTRAÇÃO DA EXECUÇÃO (2 minutos)
**Responsável: [Integrante 2]**

### Executar o programa:

1. **Mostrar o arquivo de entrada** `programas.txt`:
   - 20 programas com tamanhos variados
   - Formato: ROTULO TAMANHO_KB

2. **Executar**: `java -cp src Main`

3. **Acompanhar a saída**:
   - Processo de alocação programa por programa
   - Sucessos e falhas

4. **Analisar relatório final**:
   - Memória livre total
   - Número de blocos livres (fragmentação)
   - Detalhes dos blocos livres
   - Tabela de programas alocados
   - Estatísticas de desperdício

5. **Destacar pontos interessantes**:
   - Quais programas não couberam na memória
   - Nível de fragmentação resultante
   - Porcentagem de desperdício interno
   - Distribuição dos blocos na memória

---

## 7. CONCLUSÃO (30 segundos)
**Responsável: [Integrante 3]**

- Resumir o funcionamento do sistema
- Mencionar conformidade com todas as restrições do trabalho
- Agradecer pela atenção

---

## DICAS PARA GRAVAÇÃO

### Antes de gravar:
- ✅ Testar o programa completamente
- ✅ Preparar o código para mostrar (trechos importantes)
- ✅ Ensaiar a explicação de cada parte
- ✅ Verificar que o áudio está claro
- ✅ Preparar um ambiente sem ruídos

### Durante a gravação:
- 📹 Usar gravação de tela (OBS Studio, SimpleScreenRecorder, etc.)
- 🎤 Cada integrante deve aparecer falando (câmera ou apenas voz)
- ⏱️ Controlar o tempo rigorosamente (máximo 10 minutos)
- 💬 Falar de forma clara e pausada
- 🖱️ Destacar trechos de código com cursor/zoom quando explicar

### Estrutura visual:
- Mostrar código-fonte ao explicar
- Alternar entre código e execução
- Usar zoom quando necessário
- Destacar linhas importantes

### Edição:
- Adicionar legendas com nome de cada integrante quando falar
- Adicionar timer no canto da tela (opcional)
- Cortar pausas muito longas
- Garantir que não ultrapasse 10 minutos

---

## DIVISÃO DE RESPONSABILIDADES

| Integrante | Responsabilidades | Tempo aproximado |
|------------|-------------------|------------------|
| **Integrante 1** | Introdução + Modelagem + Merge | ~3 minutos |
| **Integrante 2** | Algoritmo Buddy + Demo | ~4 minutos |
| **Integrante 3** | Código allocate/split + Conclusão | ~3 minutos |

**Total**: ~10 minutos

---

## CHECKLIST FINAL

Antes de enviar, verificar:

- [ ] Todos os integrantes aparecem/falam no vídeo
- [ ] Explicação clara do buddy binário
- [ ] Modelagem e estratégia first fit explicadas
- [ ] Trechos relevantes do código mostrados e explicados
- [ ] Demonstração do programa executando
- [ ] Análise do relatório de memória
- [ ] Duração não excede 10 minutos
- [ ] Áudio audível e claro
- [ ] Código visível e legível na tela
- [ ] Link do YouTube no README.md
- [ ] Repositório GitHub público e organizado
