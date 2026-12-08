package compilador.sintactico;

import compilador.intermedio.TACGenerator;
import compilador.simbolos.SymbolB;
import compilador.simbolos.SymbolTable;

public class VarRefNode extends ExprNode {
    // Nombre de la variable referenciada
    private String varName;

    /**
     * Constructor para nodo de referencia a variable.
     * @param varName Nombre de la variable
     * @param line Línea del código fuente
     */
    public VarRefNode(String varName, int line) {
        super(line);
        this.varName = varName;
    }

    // GETTER
    public String getVarName() { return varName; }

    @Override
    public void analyze(SymbolTable symTable) throws SemanticException {
        // Buscar la variable en la tabla de símbolos
        SymbolB symbol = symTable.lookup(varName);
        if (symbol == null) {
            throw new SemanticException("La variable '" + varName + "' no está declarada", line);
        }
        this.type = symbol.getType();
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        // Generar TAC para poner el valor de la variable
        String temp = tacGen.newTemp();
        return temp + " = " + varName + "\n";
    }
}
