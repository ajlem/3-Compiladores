package compilador.sintactico;

import compilador.intermedio.TACGenerator;
import compilador.simbolos.SymbolTable;

public class ProgramNode extends ASTNode {
    // Nodo que representa el bloque principal del programa
    private MainBlockNode mainBlock;

    /**
     * Constructor para el nodo principal del programa.
     *  @param mainBlock Bloque principal del programa
     * @param line Línea del código fuente
     */
    public ProgramNode(MainBlockNode mainBlock, int line) {
        super(line);
        this.mainBlock = mainBlock;
    }

    // GETTER
    public MainBlockNode getMainBlock() { return mainBlock; }

    @Override
    public void analyze(SymbolTable symTable) throws SemanticException {
        // Analizar el bloque principal del programa
        mainBlock.analyzeSafe(symTable);
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        // Generar TAC para el bloque principal
        return mainBlock.generateTAC(tacGen);
    }
}
