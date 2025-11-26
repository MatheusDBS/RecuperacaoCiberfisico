// Classe auxiliar para leitura do arquivo de entrada
// Esta classe PODE usar recursos da biblioteca padrão Java (BufferedReader, etc.)
// pois é código de suporte isolado da lógica do alocador
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class ProgramFileReader {
    
    // Classe interna simples para representar um programa lido do arquivo
    public static class Program {
        public String label;
        public long sizeKB;
        
        public Program(String label, long sizeKB) {
            this.label = label;
            this.sizeKB = sizeKB;
        }
    }
    
    // Lê o arquivo e retorna array de programas
    // Retorna null em caso de erro
    public static Program[] readProgramsFromFile(String filename) {
        Program[] programs = new Program[100]; // Capacidade máxima de 100 programas
        int count = 0;
        
        BufferedReader reader = null;
        
        try {
            reader = new BufferedReader(new FileReader(filename));
            String line;
            
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                
                // Ignora linhas vazias
                if (line.isEmpty()) {
                    continue;
                }
                
                // Parse da linha: formato "LABEL SIZE"
                String[] parts = line.split("\\s+");
                
                if (parts.length >= 2) {
                    String label = parts[0];
                    long sizeKB = Long.parseLong(parts[1]);
                    
                    if (count < 100) {
                        programs[count] = new Program(label, sizeKB);
                        count++;
                    }
                }
            }
            
        } catch (IOException e) {
            System.out.println("Erro ao ler arquivo: " + filename);
            return null;
        } catch (NumberFormatException e) {
            System.out.println("Erro ao converter tamanho do programa");
            return null;
        } finally {
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    // Ignora erro ao fechar
                }
            }
        }
        
        // Cria array do tamanho exato
        Program[] result = new Program[count];
        for (int i = 0; i < count; i++) {
            result[i] = programs[i];
        }
        
        return result;
    }
    
    // Retorna o número de programas em um array
    public static int getProgramCount(Program[] programs) {
        if (programs == null) {
            return 0;
        }
        
        int count = 0;
        for (int i = 0; i < programs.length; i++) {
            count++;
        }
        return count;
    }
}
