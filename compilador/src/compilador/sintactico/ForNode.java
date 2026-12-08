package compilador.sintactico;

import compilador.intermedio.TACGenerator;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;
import java.util.List;


public class ForNode extends ASTNode {
    // Inicialización (puede ser declaración o asignación)
    private ASTNode init;
    // Condición del bucle
    private ExprNode condition;//private CondNode condition;
    // Incremento (típicamente una asignación)
    private ASTNode increment;
    // Cuerpo del bucle
    private List<ASTNode> body;

    /**
     * Constructor para nodo de bucle for.
     * @param init Inicialización (declaración o asignación)
     * @param condition Condición del bucle
     * @param increment Incremento (asignación)
     * @param body Cuerpo del bucle
     * @param line Línea del código fuente
     */
    //public ForNode(ASTNode init, CondNode condition, ASTNode increment, List<ASTNode> body, int line) {
    public ForNode(ASTNode init, ExprNode condition, ASTNode increment, List<ASTNode> body, int line) {
        super(line);
        this.init = init;
        this.condition = condition;
        this.increment = increment;
        this.body = body;
    }

    // GETTERS
    public ASTNode getInit() { return init; }
    //public CondNode getCondition() { return condition; }
    public ExprNode getCondition() { return condition; }
    public ASTNode getIncrement() { return increment; }
    public List<ASTNode> getBody() { return body; }

    @Override
    public void analyze(SymbolTable symTable) throws SemanticException {
        // Entrar en un nuevo ámbito para todo el bucle for
        symTable.enterScope();

        // Analizar inicialización
        if (init != null) {
            init.analyzeSafe(symTable);
        }

        // Analizar condición
        if (condition != null) {
            condition.analyzeSafe(symTable);
            // Comprobar que la condición es de tipo booleano
            if (condition.getType() != Type.BOOL && condition.getType() != Type.ERROR) {
                throw new SemanticException("La condición del bucle for debe ser de tipo booleano", line);
            }
        }

        // Analizar incremento
        if (increment != null) {
            increment.analyzeSafe(symTable);
        }

        // Analizar cuerpo del bucle
        for (ASTNode stmt : body) {
            stmt.analyzeSafe(symTable);
        }

        symTable.exitScope();
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        String startLabel = tacGen.newLabel();
        String endLabel = tacGen.newLabel();

        StringBuilder tac = new StringBuilder();

        // Inicialización
        if (init != null) {
            tac.append(init.generateTAC(tacGen));
        }

        // Etiqueta de inicio
        tac.append(startLabel).append(":\n");

        // Comprobación de la condición
        if (condition != null) {
            tac.append(condition.generateTAC(tacGen));
            tac.append("ifFalse ").append(tacGen.getLastTemp()).append(" goto ").append(endLabel).append("\n");
        }

        // Cuerpo del bucle
        for (ASTNode stmt : body) {
            tac.append(stmt.generateTAC(tacGen));
        }

        // Incremento
        if (increment != null) {
            tac.append(increment.generateTAC(tacGen));
        }

        // Salto al inicio
        tac.append("goto ").append(startLabel).append("\n");

        // Etiqueta de fin
        tac.append(endLabel).append(":\n");

        return tac.toString();
    }
}
