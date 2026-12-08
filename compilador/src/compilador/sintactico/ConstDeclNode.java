package compilador.sintactico;

import compilador.intermedio.TACGenerator;
import compilador.simbolos.ConstSymbol;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;

/**
 *
 * @author User
 */
public class ConstDeclNode extends ASTNode {
    // Tipo de la constante
    private Type constType;
    // Nombre de la constante
    private String constName;
    // Expresión de inicialización
    private ExprNode initExpr;

    /**
     * Constructor para declaración de constante.
     * @param constType Tipo de la constante
     * @param constName Nombre de la constante
     * @param initExpr Expresión de inicialización
     * @param line Línea del código fuente
     */
    public ConstDeclNode(Type constType, String constName, ExprNode initExpr, int line) {
        super(line);
        this.constType = constType;
        this.constName = constName;
        this.initExpr = initExpr;
        this.type = constType;
    }

    // GETTERS
    public Type getConstType() { return constType; }
    public String getConstName() { return constName; }
    public ExprNode getInitExpr() { return initExpr; }

    @Override
    public void analyze(SymbolTable symTable) throws SemanticException {
        // Comprobar si la constante ya está declarada en el ámbito actual
        if (symTable.lookupCurrentScope(constName) != null) {
            throw new SemanticException("La constante '" + constName + "' ya está declarada en este ámbito", line);
        }

        // Las constantes deben tener inicializador
        if (initExpr == null) {
            throw new SemanticException("La constante '" + constName + "' debe ser inicializada", line);
        }

        // Analizar la expresión de inicialización
        initExpr.analyzeSafe(symTable);

        // Comprobación de tipos
        if (initExpr.getType() != constType && initExpr.getType() != Type.ERROR) {
            throw new SemanticException("Incompatibilidad de tipos en la declaración de la constante '" + constName +
                "': se esperaba " + constType + ", se obtuvo " + initExpr.getType(), line);
        }

        // Las constantes deben inicializarse con valores literales
        if (!(initExpr instanceof LiteralNode) && !(initExpr instanceof CharLiteralNode)) {
            throw new SemanticException("Las constantes deben inicializarse con valores literales", line);
        }

        // Obtener el valor de la constante
        Object value;
        if (initExpr instanceof LiteralNode) {
            value = ((LiteralNode)initExpr).getValue();
        } else {
            value = ((CharLiteralNode)initExpr).getValue();
        }

        // Insertar en la tabla de símbolos como constante
        ConstSymbol symbol = new ConstSymbol(constName, constType, value);
        symTable.insert(constName, symbol);
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        // Las constantes en principio se deberían sustituir durante la compilación, pero bueno de momento generamos asignación
        String exprResult = initExpr.generateTAC(tacGen);
        return exprResult + constName + " = " + tacGen.getLastTemp() + "\n";
    }
}
