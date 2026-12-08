/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package compilador.sintactico;

import compilador.intermedio.TACGenerator;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;

/**
 *
 * @author User
 */
public class InputNode extends ExprNode {

    /**
     * Constructor para nodo de entrada (input).
     * @param line Línea del código fuente
     */
    public InputNode(int line) {
        super(line);
        // INPUT() devuelve un valor entero leído del teclado
        this.type = Type.INT;
    }

    @Override
    public void analyze(SymbolTable symTable) {
        // INPUT() siempre es válido, no tiene parámetros
        this.type = Type.INT;
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        // Instrucción especial de TAC para entrada
        // En M68k se traducirá a la TRAP correspondiente
        String temp = tacGen.newTemp();
        return temp + " = INPUT\n";
    }
}
