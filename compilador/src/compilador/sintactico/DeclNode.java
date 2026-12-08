package compilador.sintactico;
import compilador.intermedio.TACGenerator;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;
import compilador.simbolos.VarSymbol;
public class DeclNode extends ASTNode {
    // Tipo de la variable
    private Type varType;
    // Nombre de la variable
    private String varName;
    // Expresión de inicialización (puede ser null)
    private ExprNode initExpr;

    /**
     * Constructor para declaración de variable.
     * @param varType Tipo de la variable
     * @param varName Nombre de la variable
     * @param initExpr Expresión de inicialización (puede ser null)
     * @param line Línea del código fuente
     */
    public DeclNode(Type varType, String varName, ExprNode initExpr, int line) {
        super(line);
        this.varType = varType;
        this.varName = varName;
        this.initExpr = initExpr;
        this.type = varType;
    }

    // GETTERS
    public Type getVarType() { return varType; }
    public String getVarName() { return varName; }
    public ExprNode getInitExpr() { return initExpr; }

    @Override
    public void analyze(SymbolTable symTable) throws SemanticException {
        // Comprobar si la variable ya está declarada en el ámbito actual
        if (symTable.lookupCurrentScope(varName) != null) {
            throw new SemanticException(
                "La variable '" + varName + "' ya está declarada en este ámbito",
                line
            );
        }

        // Analizar la expresión de inicialización si existe
        if (initExpr != null) {
            initExpr.analyzeSafe(symTable);

            // Comprobación de tipos (si no hubo error en la inicialización)
            if (initExpr.getType() != Type.ERROR &&
                initExpr.getType() != varType) {
                throw new SemanticException(
                    "Incompatibilidad de tipos en la declaración de '" + varName +
                    "': se esperaba " + varType + ", se obtuvo " + initExpr.getType(),
                    line
                );
            }
        }

        // Insertar en la tabla de símbolos
        VarSymbol symbol = new VarSymbol(varName, varType);
        symTable.insert(varName, symbol);
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        // Si no hay inicialización, no se genera código
        if (initExpr == null) {
            return "";
        }
        String exprResult = initExpr.generateTAC(tacGen);
        return exprResult + varName + " = " + tacGen.getLastTemp() + "\n";
    }
}
