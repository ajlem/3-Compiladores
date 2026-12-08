package compilador.sintactico;

import compilador.intermedio.TACGenerator;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;

import java.util.List;

public class WhileNode extends ASTNode {
    // Condición del bucle while
    private ExprNode condition; //private CondNode condition;
    // Cuerpo del bucle
    private List<ASTNode> body;

    /**
     * Constructor para nodo de bucle while.
     * @param condition Condición del bucle
     * @param body Cuerpo del bucle
     * @param line Línea del código fuente
     */
    public WhileNode(ExprNode condition, List<ASTNode> body, int line) { //public WhileNode(CondNode condition, List<ASTNode> body, int line) {
        super(line);
        this.condition = condition;
        this.body = body;
    }

    // GETTERS
    public ExprNode getCondition() { return condition; }//public CondNode getCondition() { return condition; }
    public List<ASTNode> getBody() { return body; }

    @Override
    public void analyze(SymbolTable symTable) throws SemanticException { 
        // Entrar en un nuevo ámbito para el bucle
        symTable.enterScope();
        // Analizar la condición
        condition.analyzeSafe(symTable);

        // Comprobar que la condición es de tipo booleano
        if (condition.getType() != Type.BOOL && condition.getType() != Type.ERROR) {
            throw new SemanticException("La condición del bucle while debe ser de tipo booleano", line);
        }

        // Analizar el cuerpo del bucle
        for (ASTNode stmt : body) {
            stmt.analyzeSafe(symTable);
        }
        symTable.exitScope();
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        // Generar TAC para el bucle while
        String startLabel = tacGen.newLabel();
        String endLabel = tacGen.newLabel();

        StringBuilder tac = new StringBuilder();
        tac.append(startLabel).append(":\n");
        tac.append(condition.generateTAC(tacGen));
        tac.append("ifFalse ").append(tacGen.getLastTemp()).append(" goto ").append(endLabel).append("\n");

        for (ASTNode stmt : body) {
            tac.append(stmt.generateTAC(tacGen));
        }

        tac.append("goto ").append(startLabel).append("\n");
        tac.append(endLabel).append(":\n");

        return tac.toString();
    }
}
