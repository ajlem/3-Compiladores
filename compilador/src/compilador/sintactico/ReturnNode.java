package compilador.sintactico;

import compilador.intermedio.TACGenerator;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;


public class ReturnNode extends ASTNode {
    // Expresión a devolver (puede ser null para return void)
    private ExprNode returnExpr;
    // Indica si el return tiene valor
    private boolean hasValue;

    /**
     * Constructor para return con valor.
     * @param returnExpr Expresión a devolver
     * @param line Línea del código fuente
     */
    public ReturnNode(ExprNode returnExpr, int line) {
        super(line);
        this.returnExpr = returnExpr;
        this.hasValue = true;
    }

    /**
     * Constructor para return sin valor (void).
     * @param line Línea del código fuente
     * 
     */
    public ReturnNode(int line) {
        super(line);
        this.returnExpr = null;
        this.hasValue = false;
    }

    // GETTERS
    public ExprNode getReturnExpr() { return returnExpr; }
    public boolean hasValue() { return hasValue; }

    @Override
    public void analyze(SymbolTable symTable) throws SemanticException {
        if (hasValue) {
            returnExpr.analyzeSafe(symTable);

            if (returnExpr.getType() == Type.ERROR) {
                this.type = Type.ERROR;
                return;
            }

            this.type = returnExpr.getType();
        } else {
            this.type = Type.VOID;
        }
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        if (hasValue) {
            String exprCode = returnExpr.generateTAC(tacGen);
            return exprCode + "return " + tacGen.getLastTemp() + "\n";
        } else {
            return "return\n";
        }
    }
}
