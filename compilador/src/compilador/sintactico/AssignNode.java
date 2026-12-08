package compilador.sintactico;
import compilador.intermedio.TACGenerator;
import compilador.simbolos.ConstSymbol;
import compilador.simbolos.SymbolB;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;

public class AssignNode extends ASTNode {
    // Nombre de la variable a la que se asigna
    private String varName;
    // Expresión cuyo valor se asigna
    private ExprNode expr;
    // Nodo de acceso a array (si la asignación es a un elemento de array)
    private ArrayAccessNode arrayAccess;
    // Indica si la asignación es a un array
    private boolean isArrayAssign;

    /**
     * Constructor para asignación a variable simple.
     * @param varName Nombre de la variable
     * @param expr Expresión a asignar
     * @param line Línea del código fuente
     */
    public AssignNode(String varName, ExprNode expr, int line) {
        super(line);
        this.varName = varName;
        this.expr = expr;
        this.isArrayAssign = false;
    }

    /**
     * Constructor para asignación a un elemento de array.
     * @param arrayAccess Nodo de acceso a array
     * @param expr Expresión a asignar
     * @param line Línea del código fuente
     */
    public AssignNode(ArrayAccessNode arrayAccess, ExprNode expr, int line) {
        super(line);
        this.arrayAccess = arrayAccess;
        this.varName = arrayAccess.getArrayName();
        this.expr = expr;
        this.isArrayAssign = true;
    }

    // GETTERS
    public String getVarName() { return varName; }
    public ExprNode getExpr() { return expr; }
    public ArrayAccessNode getArrayAccess() { return arrayAccess; }
    public boolean isArrayAssign() { return isArrayAssign; }

    @Override
    public void analyze(SymbolTable symTable) throws SemanticException {
        // Comprobar que la variable existe
        SymbolB symbol = symTable.lookup(varName);
        if (symbol == null) {
            throw new SemanticException("La variable '" + varName + "' no está declarada", line);
        }

        // No se puede asignar a una constante
        if (symbol instanceof ConstSymbol) {
            throw new SemanticException("No se puede asignar a la constante '" + varName + "'", line);
        }

        // Si es asignación a array, analizar el acceso
        if (isArrayAssign) {
            arrayAccess.analyzeSafe(symTable);
        }

        // Analizar la expresión a asignar
        expr.analyzeSafe(symTable);

        if (expr.getType() == Type.ERROR) {
            this.type = Type.ERROR;
            return;
        }

        // Comprobación de tipos
        if (symbol.getType() != expr.getType() && expr.getType() != Type.ERROR) {
            throw new SemanticException(
                "Incompatibilidad de tipos en la asignación a '" + varName +
                "': se esperaba " + symbol.getType() + ", se obtuvo " + expr.getType(),
                line
            );
        }
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        // Generar TAC para la expresión a asignar
        String exprCode = expr.generateTAC(tacGen);
        if (isArrayAssign) {
            // Asignación a un elemento de array
            String indexCode = arrayAccess.getIndex().generateTAC(tacGen);
            String indexTemp = tacGen.getLastTemp();
            String addrTemp = tacGen.newTemp();
            return exprCode + indexCode +
                   addrTemp + " = " + varName + " + " + indexTemp + "\n" +
                   "*" + addrTemp + " = " + tacGen.getLastTemp() + "\n";
        } else {
            // Asignación a variable simple
            return exprCode + varName + " = " + tacGen.getLastTemp() + "\n";
        }
    }
}
