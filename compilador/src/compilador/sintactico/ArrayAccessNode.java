package compilador.sintactico;

import compilador.intermedio.TACGenerator;
import compilador.simbolos.SymbolB;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;
import compilador.simbolos.VarSymbol;

public class ArrayAccessNode extends ExprNode {
    // Nombre del array al que se accede
    private String arrayName;
    // Expresión que representa el índice de acceso
    private ExprNode index;

    /**
     * Constructor del nodo de acceso a array.
     * @param arrayName Nombre del array
     * @param index Índice
     * @param line Línea del código fuente
     */
    public ArrayAccessNode(String arrayName, ExprNode index, int line) {
        super(line);
        this.arrayName = arrayName;
        this.index = index;
    }

    // GETTERS
    public String getArrayName() { return arrayName; }
    public ExprNode getIndex() { return index; }

    @Override
    public void analyze(SymbolTable symTable) throws SemanticException {
        // Comprobar que el array existe en la tabla de símbolos
        SymbolB symbol = symTable.lookup(arrayName);
        if (symbol == null) {
            throw new SemanticException("El array '" + arrayName + "' no está declarado", line);
        }
        // Comprobar que es realmente un array
        if (!(symbol instanceof VarSymbol) || !((VarSymbol)symbol).isArray()) {
            throw new SemanticException("'" + arrayName + "' no es un array", line);
        }

        // Analizar el índice y comprobar que es de tipo entero
        index.analyzeSafe(symTable);
        if (index.getType() != Type.INT && index.getType() != Type.ERROR) {
            throw new SemanticException("El índice del array debe ser entero", line);
        }

        // Poner el tipo del ArrayAccessNode al tipo del símbolo del array
        this.type = symbol.getType();
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        // Generar TAC para el índice y calcular la dirección de acceso
        String indexCode = index.generateTAC(tacGen);
        String indexTemp = tacGen.getLastTemp();
        String addrTemp = tacGen.newTemp();
        String resultTemp = tacGen.newTemp();
        return indexCode +
               addrTemp + " = " + arrayName + " + " + indexTemp + "\n" +
               resultTemp + " = *" + addrTemp + "\n";
    }
}
