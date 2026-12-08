package compilador.sintactico;

import compilador.intermedio.TACGenerator;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;


public class OutputNode extends ASTNode {
    // Expresión a mostrar por salida estándar
    private ExprNode outputExpr;

    /**
     * Constructor para nodo de salida (output).
     * @param outputExpr Expresión a mostrar
     * @param line Línea del código fuente
     */
    public OutputNode(ExprNode outputExpr, int line) {
        super(line);
        this.outputExpr = outputExpr;
    }

    // GETTER
    public ExprNode getOutputExpr() { return outputExpr; }

    @Override
    public void analyze(SymbolTable symTable)  throws SemanticException {
        // Analizar la expresión a mostrar
        outputExpr.analyze(symTable); 

        if (outputExpr.getType() == Type.ERROR) {
            this.type = Type.ERROR;
            return;
        }
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        // Generar código para la expresión
        String exprCode = outputExpr.generateTAC(tacGen);
        String exprTemp = tacGen.getLastTemp();

        // Generar instrucción OUTPUT (en el código ensamblador de Motorola 68K para Easy68K será TRAP #15)
        return exprCode + "OUTPUT " + exprTemp + "\n";
    }
}
