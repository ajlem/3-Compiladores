package compilador.sintactico;
import compilador.intermedio.TACGenerator;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;
public class BinaryExprNode extends ExprNode {
    // Expresión izquierda
    private ExprNode left;
    // Expresión derecha
    private ExprNode right;
    // Operador binario (+, -, *, /, etc.)
    private String operator;

    /**
     * Constructor para nodo de expresión binaria.
     * @param left Expresión izquierda
     * @param operator Operador binario
     * @param right Expresión derecha
     * @param line Línea del código fuente
     */
    public BinaryExprNode(ExprNode left, String operator, ExprNode right, int line) {
        super(line);
        this.left = left;
        this.operator = operator;
        this.right = right;
    }

    // GETTERS
    public ExprNode getLeft() { return left; }
    public ExprNode getRight() { return right; }
    public String getOperator() { return operator; }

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
        if (left.getType() != right.getType() &&
            left.getType() != Type.ERROR && right.getType() != Type.ERROR) {
            throw new SemanticException("Incompatibilidad de tipos en operación binaria", line);
        }

        // El tipo del resultado es el del operando izquierdo
        this.type = left.getType();
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        // Generar TAC para ambos operandos y la operación
        String leftCode = left.generateTAC(tacGen);
        String leftTemp = tacGen.getLastTemp();
        String rightCode = right.generateTAC(tacGen);
        String rightTemp = tacGen.getLastTemp();
        String resultTemp = tacGen.newTemp();

        return leftCode + rightCode +
               resultTemp + " = " + leftTemp + " " + operator + " " + rightTemp + "\n";
    }
}
