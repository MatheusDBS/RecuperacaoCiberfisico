// Alocador de memória usando o algoritmo Buddy Binário
// Gerencia uma memória de 4 MB dividida em blocos de potências de 2
// Implementado SEM usar estruturas de alto nível, ArrayList, Vector, etc.
public class BuddyAllocator {
    private static final long TOTAL_MEMORY = 4L * 1024L * 1024L; // 4 MB
    private static final long MIN_BLOCK_SIZE = 1024L; // 1 KB (tamanho mínimo)
    
    private MemoryBlock[] blocks; // Array simples de blocos
    private int blockCount; // Contador manual de blocos (não usar .length)
    private int maxBlocks; // Capacidade máxima do array
    
    // Construtor: inicializa o alocador com um único bloco livre de 4 MB
    public BuddyAllocator() {
        // Calcula capacidade máxima: no pior caso, toda memória dividida em blocos mínimos
        // 4 MB / 1 KB = 4096 blocos, mas com buddy precisamos de espaço para divisões
        // Usamos 8192 para segurança
        this.maxBlocks = 8192;
        this.blocks = new MemoryBlock[maxBlocks];
        this.blockCount = 0;
        
        // Cria o bloco inicial: toda a memória livre
        addBlock(new MemoryBlock(0, TOTAL_MEMORY, true));
    }
    
    // Adiciona um bloco ao array (gerenciamento manual)
    private void addBlock(MemoryBlock block) {
        if (blockCount < maxBlocks) {
            blocks[blockCount] = block;
            blockCount++;
        }
    }
    
    // Remove um bloco do array por índice
    private void removeBlock(int index) {
        if (index >= 0 && index < blockCount) {
            // Shift: move todos os elementos posteriores uma posição à esquerda
            for (int i = index; i < blockCount - 1; i++) {
                blocks[i] = blocks[i + 1];
            }
            blocks[blockCount - 1] = null;
            blockCount--;
        }
    }
    
    // Calcula a menor potência de 2 maior ou igual ao valor dado
    private long nextPowerOfTwo(long value) {
        if (value <= 0) {
            return MIN_BLOCK_SIZE;
        }
        
        // Se já é potência de 2, retorna o próprio valor
        if ((value & (value - 1)) == 0) {
            return value;
        }
        
        // Encontra a próxima potência de 2
        long power = 1;
        while (power < value) {
            power = power << 1; // Multiplica por 2
        }
        return power;
    }
    
    // Divide um bloco em dois buddies
    private void splitBlock(int blockIndex) {
        MemoryBlock block = blocks[blockIndex];
        long newSize = block.getSize() / 2;
        
        // Cria dois novos blocos buddies
        MemoryBlock leftBuddy = new MemoryBlock(block.getStartPosition(), newSize, true);
        MemoryBlock rightBuddy = new MemoryBlock(block.getStartPosition() + newSize, newSize, true);
        
        // Remove o bloco original
        removeBlock(blockIndex);
        
        // Adiciona os dois buddies
        addBlock(leftBuddy);
        addBlock(rightBuddy);
    }
    
    // Aloca memória para um programa
    public boolean allocate(String programLabel, long programSizeKB) {
        // Converte KB para bytes
        long programSizeBytes = programSizeKB * 1024L;
        
        // Calcula o tamanho do bloco necessário (próxima potência de 2)
        long requiredBlockSize = nextPowerOfTwo(programSizeBytes);
        
        // Garante que não seja menor que o bloco mínimo
        if (requiredBlockSize < MIN_BLOCK_SIZE) {
            requiredBlockSize = MIN_BLOCK_SIZE;
        }
        
        // Busca um bloco livre adequado usando findSuitableBlock
        int blockIndex = findSuitableBlock(requiredBlockSize);
        
        if (blockIndex == -1) {
            return false; // Não há memória disponível
        }
        
        // Se o bloco encontrado é maior que o necessário, divide até o tamanho certo
        while (blocks[blockIndex].getSize() > requiredBlockSize) {
            long currentPosition = blocks[blockIndex].getStartPosition();
            splitBlock(blockIndex);
            
            // Após dividir, busca o buddy esquerdo na mesma posição
            blockIndex = -1;
            for (int i = 0; i < blockCount; i++) {
                if (blocks[i] != null && blocks[i].isFree() && 
                    blocks[i].getStartPosition() == currentPosition &&
                    blocks[i].getSize() >= requiredBlockSize) {
                    blockIndex = i;
                    break;
                }
            }
            
            if (blockIndex == -1) {
                return false; // Erro: não encontrou o bloco após split
            }
        }
        
        // Aloca o programa no bloco
        blocks[blockIndex].allocate(programLabel, programSizeBytes);
        return true;
    }

    // Encontra um bloco adequado para alocação (First Fit)
    private int findSuitableBlock(long requiredSize) {
        int bestIndex = -1;
        long bestSize = TOTAL_MEMORY + 1; // Maior que qualquer bloco possível
        
        // Procura o menor bloco LIVRE que seja >= requiredSize
        for (int i = 0; i < blockCount; i++) {
            if (blocks[i] != null && blocks[i].isFree()) {
                long blockSize = blocks[i].getSize();
                
                // Se encontrar um bloco exatamente do tamanho necessário, use-o
                if (blockSize == requiredSize) {
                    return i;
                }
                
                // Se for maior que o necessário mas menor que o melhor encontrado
                if (blockSize >= requiredSize && blockSize < bestSize) {
                    bestSize = blockSize;
                    bestIndex = i;
                }
            }
        }
        
        return bestIndex;
    }
    
    // Libera a memória alocada por um programa
    public boolean free(String programLabel) {
        // Procura o bloco alocado para este programa
        for (int i = 0; i < blockCount; i++) {
            if (blocks[i] != null && !blocks[i].isFree()) {
                String label = blocks[i].getProgramLabel();
                if (label != null && equals(label, programLabel)) {
                    blocks[i].free();
                    mergeBuddies();
                    return true;
                }
            }
        }
        return false;
    }
    
    // Compara duas strings manualmente (não pode usar String.equals diretamente)
    private boolean equals(String s1, String s2) {
        if (s1 == null && s2 == null) return true;
        if (s1 == null || s2 == null) return false;
        
        char[] chars1 = s1.toCharArray();
        char[] chars2 = s2.toCharArray();
        
        int len1 = 0;
        int len2 = 0;
        
        // Conta caracteres manualmente
        for (int i = 0; i < chars1.length; i++) {
            len1++;
        }
        for (int i = 0; i < chars2.length; i++) {
            len2++;
        }
        
        if (len1 != len2) return false;
        
        for (int i = 0; i < len1; i++) {
            if (chars1[i] != chars2[i]) return false;
        }
        
        return true;
    }
    
    // Mescla buddies livres adjacentes
    private void mergeBuddies() {
        boolean merged = true;
        
        // Continua mesclando até não haver mais buddies para mesclar
        while (merged) {
            merged = false;
            
            for (int i = 0; i < blockCount && !merged; i++) {
                if (blocks[i] == null || !blocks[i].isFree()) {
                    continue;
                }
                
                for (int j = i + 1; j < blockCount && !merged; j++) {
                    if (blocks[j] == null || !blocks[j].isFree()) {
                        continue;
                    }
                    
                    // Verifica se são buddies
                    if (blocks[i].isBuddyOf(blocks[j])) {
                        // Determina qual é o buddy da esquerda
                        MemoryBlock left, right;
                        int leftIndex, rightIndex;
                        
                        if (blocks[i].getStartPosition() < blocks[j].getStartPosition()) {
                            left = blocks[i];
                            right = blocks[j];
                            leftIndex = i;
                            rightIndex = j;
                        } else {
                            left = blocks[j];
                            right = blocks[i];
                            leftIndex = j;
                            rightIndex = i;
                        }
                        
                        // Cria novo bloco mesclado
                        long newSize = left.getSize() + right.getSize();
                        MemoryBlock mergedBlock = new MemoryBlock(left.getStartPosition(), newSize, true);
                        
                        // Remove os dois buddies (remove o de índice maior primeiro)
                        if (leftIndex < rightIndex) {
                            removeBlock(rightIndex);
                            removeBlock(leftIndex);
                        } else {
                            removeBlock(leftIndex);
                            removeBlock(rightIndex);
                        }
                        
                        // Adiciona o bloco mesclado
                        addBlock(mergedBlock);
                        merged = true;
                    }
                }
            }
        }
    }
    
    // Calcula o total de memória livre
    public long getTotalFreeMemory() {
        long total = 0;
        for (int i = 0; i < blockCount; i++) {
            if (blocks[i] != null && blocks[i].isFree()) {
                total = total + blocks[i].getSize();
            }
        }
        return total;
    }
    
    // Conta o número de blocos livres (fragmentação)
    public int getFreeBlockCount() {
        int count = 0;
        for (int i = 0; i < blockCount; i++) {
            if (blocks[i] != null && blocks[i].isFree()) {
                count++;
            }
        }
        return count;
    }
    
    // Retorna array de blocos livres
    public MemoryBlock[] getFreeBlocks() {
        int freeCount = getFreeBlockCount();
        MemoryBlock[] freeBlocks = new MemoryBlock[freeCount];
        int index = 0;
        
        for (int i = 0; i < blockCount; i++) {
            if (blocks[i] != null && blocks[i].isFree()) {
                freeBlocks[index] = blocks[i];
                index++;
            }
        }
        
        return freeBlocks;
    }
    
    // Retorna array de blocos ocupados
    public MemoryBlock[] getAllocatedBlocks() {
        int allocatedCount = 0;
        
        // Conta blocos ocupados
        for (int i = 0; i < blockCount; i++) {
            if (blocks[i] != null && !blocks[i].isFree()) {
                allocatedCount++;
            }
        }
        
        MemoryBlock[] allocatedBlocks = new MemoryBlock[allocatedCount];
        int index = 0;
        for (int i = 0; i < blockCount; i++) {
            if (blocks[i] != null && !blocks[i].isFree()) {
                allocatedBlocks[index] = blocks[i];
                index++;
            }
        }
        
        return allocatedBlocks;
    }
    
    // Retorna o número de blocos alocados
    public int getAllocatedBlockCount() {
        int count = 0;
        for (int i = 0; i < blockCount; i++) {
            if (blocks[i] != null && !blocks[i].isFree()) {
                count++;
            }
        }
        return count;
    }
}
