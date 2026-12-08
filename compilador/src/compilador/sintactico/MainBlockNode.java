package compilador.sintactico;

import compilador.intermedio.TACGenerator;
import compilador.simbolos.SymbolTable;
import java.util.List;

public class MainBlockNode extends ASTNode {
    // Lista de sentencias del bloque principal
    private List<ASTNode> statements;

    /**
     * Constructor para el nodo del bloque principal (main).
     * @param statements Lista de sentencias
     * @param line Línea del código fuente
     */
    public MainBlockNode(List<ASTNode> statements, int line) {
        super(line);
        this.statements = statements;
    }

    // GETTER
    public List<ASTNode> getStatements() { return statements; }

    @Override
    public void analyze(SymbolTable symTable) throws SemanticException {
        // Analizar todas las sentencias del bloque principal
        for (ASTNode stmt : statements) {
            stmt.analyzeSafe(symTable);
        }
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        // Generar TAC para todas las sentencias del main
        StringBuilder tac = new StringBuilder();
        for (ASTNode stmt : statements) {
            tac.append(stmt.generateTAC(tacGen));
        }
        return tac.toString();
    }
}
