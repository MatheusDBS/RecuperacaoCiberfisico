// Classe para representar um bloco de memória no sistema buddy binário
// Não usa classes de alto nível do Java, apenas tipos primitivos e String
public class MemoryBlock {
    private long startPosition;     // Posição inicial do bloco na memória
    private long size;               // Tamanho do bloco em bytes
    private boolean isFree;          // true = livre, false = ocupado
    private String programLabel;     // Rótulo do programa alocado (null se livre)
    private long programSize;        // Tamanho real do programa alocado (0 se livre)

    // Construtor
    public MemoryBlock(long startPosition, long size, boolean isFree) {
        this.startPosition = startPosition;
        this.size = size;
        this.isFree = isFree;
        this.programLabel = null;
        this.programSize = 0;
    }

    // Getters
    public long getStartPosition() {
        return startPosition;
    }

    public long getSize() {
        return size;
    }

    public boolean isFree() {
        return isFree;
    }

    public String getProgramLabel() {
        return programLabel;
    }

    public long getProgramSize() {
        return programSize;
    }

    // Setters
    public void setStartPosition(long startPosition) {
        this.startPosition = startPosition;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public void setFree(boolean free) {
        this.isFree = free;
    }

    public void setProgramLabel(String programLabel) {
        this.programLabel = programLabel;
    }

    public void setProgramSize(long programSize) {
        this.programSize = programSize;
    }

    // Método para alocar um programa neste bloco
    public void allocate(String label, long progSize) {
        this.isFree = false;
        this.programLabel = label;
        this.programSize = progSize;
    }

    // Método para liberar este bloco
    public void free() {
        this.isFree = true;
        this.programLabel = null;
        this.programSize = 0;
    }

    // Verifica se este bloco é buddy de outro bloco
    public boolean isBuddyOf(MemoryBlock other) {
        // Buddies têm o mesmo tamanho
        if (this.size != other.size) {
            return false;
        }
        
        // Calcula o endereço do buddy esperado
        long buddyAddress;
        if ((this.startPosition / this.size) % 2 == 0) {
            // Este bloco está em posição par, buddy está à direita
            buddyAddress = this.startPosition + this.size;
        } else {
            // Este bloco está em posição ímpar, buddy está à esquerda
            buddyAddress = this.startPosition - this.size;
        }
        
        return other.startPosition == buddyAddress;
    }
}
