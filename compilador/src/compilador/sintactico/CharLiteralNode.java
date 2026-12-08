package compilador.sintactico;

import compilador.intermedio.TACGenerator;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;


public class CharLiteralNode extends ExprNode {
    // Valor del literal carácter
    private char value;

    /**
     * Constructor para nodo de literal carácter.
     * @param value Valor del carácter
     * @param line Línea del código fuente
     */
    public CharLiteralNode(char value, int line) {
        super(line);
        this.value = value;
        this.type = Type.CHAR;
    }

    // GETTER
    public char getValue() { return value; }

    @Override
    public void analyze(SymbolTable symTable) {
        // Los literales carácter siempre son válidos
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        // Generar TAC para el valor ASCII del carácter
        String temp = tacGen.newTemp();
        return temp + " = " + (int)value + "\n";
    }
}
