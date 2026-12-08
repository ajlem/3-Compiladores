package compilador.sintactico;

import compilador.intermedio.TACGenerator;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;

public class CondNode extends ExprNode {
    // Expresión izquierda de la condición
    private ExprNode left;
    // Expresión derecha de la condición
    private ExprNode right;
    // Operador relacional (==, !=, <, >, etc.)
    private String relop;

    /**
     * Constructor para nodo de condición relacional.
     * @param left Expresión izquierda
     * @param relop Operador relacional
     * @param right Expresión derecha
     * @param line Línea del código fuente
     */
    public CondNode(ExprNode left, String relop, ExprNode right, int line) {
        super(line);
        this.left = left;
        this.relop = relop;
        this.right = right;
        this.type = Type.BOOL;
    }

    // GETTERS
    public ExprNode getLeft() { return left; }
    public ExprNode getRight() { return right; }
    public String getRelop() { return relop; }

    @Override
    public void analyze(SymbolTable symTable) throws SemanticException {
        // Analizar operandos izquierdo y derecho
        left.analyzeSafe(symTable);
        right.analyzeSafe(symTable);

        if (left.getType() == Type.ERROR || right.getType() == Type.ERROR) {
            this.type = Type.ERROR;
            return;
        }

        // Comprobar que ambos operandos sean del mismo tipo
        if (left.getType() != right.getType()) {
            throw new SemanticException("Incompatibilidad de tipos en la condición", line);
        }

        // El tipo del resultado es booleano
        this.type = Type.BOOL;
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        // Generar TAC para ambos operandos y la comparación
        String leftCode = left.generateTAC(tacGen);
        String leftTemp = tacGen.getLastTemp();
        String rightCode = right.generateTAC(tacGen);
        String rightTemp = tacGen.getLastTemp();
        String resultTemp = tacGen.newTemp();

        return leftCode + rightCode +
               resultTemp + " = " + leftTemp + " " + relop + " " + rightTemp + "\n";
    }
}
