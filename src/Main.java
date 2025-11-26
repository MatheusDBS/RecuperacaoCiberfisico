// Classe principal do sistema de alocação de memória Buddy Binário
public class Main {
    
    public static void main(String[] args) {
        // Verifica se o arquivo foi passado como argumento
        String filename = "programas.txt";
        if (args.length > 0) {
            filename = args[0];
        }
        
        printHeader();
        System.out.println("Arquivo de entrada: " + filename);
        System.out.println();
        
        // Lê os programas do arquivo
        ProgramFileReader.Program[] programs = ProgramFileReader.readProgramsFromFile(filename);
        
        if (programs == null) {
            System.out.println("ERRO: Não foi possível ler o arquivo de programas.");
            return;
        }
        
        int programCount = ProgramFileReader.getProgramCount(programs);
        System.out.println("Total de programas lidos: " + programCount);
        System.out.println();
        
        // Cria o alocador
        BuddyAllocator allocator = new BuddyAllocator();
        
        // Tenta alocar cada programa
        System.out.println("=== INICIANDO ALOCAÇÕES ===");
        System.out.println();
        
        int successCount = 0;
        int failCount = 0;
        
        for (int i = 0; i < programCount; i++) {
            ProgramFileReader.Program prog = programs[i];
            System.out.print("Alocando programa " + prog.label + " (" + prog.sizeKB + " KB)... ");
            
            boolean success = allocator.allocate(prog.label, prog.sizeKB);
            
            if (success) {
                System.out.println("OK");
                successCount++;
            } else {
                System.out.println("FALHA - memória insuficiente");
                failCount++;
            }
        }
        
        System.out.println();
        System.out.println("Alocações bem-sucedidas: " + successCount);
        System.out.println("Alocações falhadas: " + failCount);
        System.out.println();
        
        // Gera relatório final
        printReport(allocator);
    }
    
    // Imprime o cabeçalho do programa
    private static void printHeader() {
        System.out.println("================================================================");
        System.out.println("    ALOCADOR DE MEMÓRIA - BUDDY BINÁRIO");
        System.out.println("    Memória Total: 4 MB (4194304 bytes)");
        System.out.println("    Bloco Mínimo: 1 KB (1024 bytes)");
        System.out.println("================================================================");
        System.out.println();
    }
    
    // Imprime o relatório final da memória
    private static void printReport(BuddyAllocator allocator) {
        System.out.println("================================================================");
        System.out.println("    RELATÓRIO FINAL DE MEMÓRIA");
        System.out.println("================================================================");
        System.out.println();
        
        // Memória livre total
        long freeMemory = allocator.getTotalFreeMemory();
        System.out.println("--- MEMÓRIA LIVRE ---");
        System.out.println("Total livre: " + freeMemory + " bytes (" + (freeMemory / 1024) + " KB)");
        System.out.println();
        
        // Fragmentação
        int freeBlockCount = allocator.getFreeBlockCount();
        System.out.println("--- FRAGMENTAÇÃO ---");
        System.out.println("Número de blocos livres: " + freeBlockCount);
        System.out.println();
        
        // Blocos alocados
        int allocatedCount = allocator.getAllocatedBlockCount();
        System.out.println("--- PROGRAMAS ALOCADOS ---");
        System.out.println("Número de programas alocados: " + allocatedCount);
        
        if (allocatedCount > 0) {
            System.out.println();
            MemoryBlock[] allocatedBlocks = allocator.getAllocatedBlocks();
            
            // Ordena blocos por posição (bubble sort - não pode usar Arrays.sort)
            sortBlocksByPosition(allocatedBlocks, allocatedCount);
            
            System.out.println("Detalhes dos programas alocados:");
            System.out.println("┌─────────┬──────────────┬──────────────┬──────────────┐");
            System.out.println("│ Programa│ Tamanho Real │ Bloco Alocado│   Posição    │");
            System.out.println("├─────────┼──────────────┼──────────────┼──────────────┤");
            
            for (int i = 0; i < allocatedCount; i++) {
                MemoryBlock block = allocatedBlocks[i];
                String label = block.getProgramLabel();
                long progSize = block.getProgramSize();
                long blockSize = block.getSize();
                long position = block.getStartPosition();
                
                // Formata a saída
                String labelStr = padRight(label, 8);
                String progSizeStr = padLeft(formatBytes(progSize), 13);
                String blockSizeStr = padLeft(formatBytes(blockSize), 13);
                String posStr = padLeft(String.valueOf(position), 13);
                
                System.out.println("│ " + labelStr + "│ " + progSizeStr + "│ " + blockSizeStr + "│ " + posStr + "│");
            }
            
            System.out.println("└─────────┴──────────────┴──────────────┴──────────────┘");
        }
        System.out.println();
        
        // Cálculo de desperdício
        long totalAllocated = 0;
        long totalUsed = 0;
        MemoryBlock[] allocatedBlocks = allocator.getAllocatedBlocks();
        
        for (int i = 0; i < allocatedCount; i++) {
            totalAllocated += allocatedBlocks[i].getSize();
            totalUsed += allocatedBlocks[i].getProgramSize();
        }
        
        long waste = totalAllocated - totalUsed;
        double wastePercent = (totalAllocated > 0) ? (waste * 100.0 / totalAllocated) : 0.0;
        
        System.out.println("--- ESTATÍSTICAS DE USO ---");
        System.out.println("Memória alocada (blocos): " + totalAllocated + " bytes (" + (totalAllocated / 1024) + " KB)");
        System.out.println("Memória efetivamente usada: " + totalUsed + " bytes (" + (totalUsed / 1024) + " KB)");
        System.out.println("Desperdício interno: " + waste + " bytes (" + (waste / 1024) + " KB)");
        System.out.println("Porcentagem de desperdício: " + formatDouble(wastePercent) + "%");
        System.out.println();
        
        System.out.println("================================================================");
    }
    
    // Ordena blocos por posição usando bubble sort
    private static void sortBlocksByPosition(MemoryBlock[] blocks, int count) {
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (blocks[j].getStartPosition() > blocks[j + 1].getStartPosition()) {
                    // Troca
                    MemoryBlock temp = blocks[j];
                    blocks[j] = blocks[j + 1];
                    blocks[j + 1] = temp;
                }
            }
        }
    }
    
    // Formata bytes para string legível
    private static String formatBytes(long bytes) {
        return bytes + " B (" + (bytes / 1024) + " KB)";
    }
    
    // Formata double com 2 casas decimais (implementação manual)
    private static String formatDouble(double value) {
        long intPart = (long) value;
        long decPart = (long) ((value - intPart) * 100);
        
        if (decPart < 0) {
            decPart = -decPart;
        }
        
        String decStr = String.valueOf(decPart);
        if (decPart < 10) {
            decStr = "0" + decStr;
        }
        
        return intPart + "." + decStr;
    }
    
    // Preenche string à direita com espaços
    private static String padRight(String str, int length) {
        if (str == null) {
            str = "";
        }
        
        char[] chars = str.toCharArray();
        int strLen = 0;
        for (int i = 0; i < chars.length; i++) {
            strLen++;
        }
        
        if (strLen >= length) {
            return str;
        }
        
        char[] result = new char[length];
        for (int i = 0; i < strLen; i++) {
            result[i] = chars[i];
        }
        for (int i = strLen; i < length; i++) {
            result[i] = ' ';
        }
        
        return new String(result);
    }
    
    // Preenche string à esquerda com espaços
    private static String padLeft(String str, int length) {
        if (str == null) {
            str = "";
        }
        
        char[] chars = str.toCharArray();
        int strLen = 0;
        for (int i = 0; i < chars.length; i++) {
            strLen++;
        }
        
        if (strLen >= length) {
            return str;
        }
        
        int padding = length - strLen;
        char[] result = new char[length];
        
        for (int i = 0; i < padding; i++) {
            result[i] = ' ';
        }
        for (int i = 0; i < strLen; i++) {
            result[padding + i] = chars[i];
        }
        
        return new String(result);
    }
}
