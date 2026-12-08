package compilador.sintactico;

import compilador.intermedio.TACGenerator;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;

public class LiteralNode extends ExprNode {
    // Valor del literal (puede ser int, float o boolean)
    private Object value;

    /**
     * Constructor para literal entero.
     * @param value Valor entero
     *  @param line Línea del código fuente
     */
    public LiteralNode(int value, int line) {
        super(line);
        this.value = value;
        this.type = Type.INT;
    }

    /**
     * Constructor para literal float.
     * @param value Valor float
     * @param line Línea del código fuente
     */
    public LiteralNode(float value, int line) {
        super(line);
        this.value = value;
        this.type = Type.FLOAT;
    }

    /**
     * Constructor para literal booleano.
     * @param value Valor booleano
     * @param line Línea del código fuente
     */
    public LiteralNode(boolean value, int line) {
        super(line);
        this.value = value;
        this.type = Type.BOOL;
    }

    // GETTER
    public Object getValue() { return value; }

    @Override
    public void analyze(SymbolTable symTable) {
        // Los literales siempre son válidos
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        // Generar TAC para el valor literal
        String temp = tacGen.newTemp();
        return temp + " = " + value + "\n";
    }
}
