package compilador.sintactico;

import compilador.intermedio.TACGenerator;
import compilador.simbolos.FuncSymbol;
import compilador.simbolos.SymbolB;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author User
 */
public class FuncCallNode extends ExprNode {
    // Nombre de la función a llamar
    private String funcName;
    // Lista de argumentos de la llamada
    private List<ExprNode> arguments;

    /**
     * Constructor para nodo de llamada a función.
     * @param funcName Nombre de la función
     * @param arguments Lista de argumentos
     * @param line Línea del código fuente
     */
    public FuncCallNode(String funcName, List<ExprNode> arguments, int line) {
        super(line);
        this.funcName = funcName;
        this.arguments = arguments;
    }

    // GETTERS
    public String getFuncName() { return funcName; }
    public List<ExprNode> getArguments() { return arguments; }

    @Override
    public void analyze(SymbolTable symTable) throws SemanticException {
        // Buscar la función en la tabla de símbolos
        SymbolB symbol = symTable.lookup(funcName);

        if (symbol == null) {
            throw new SemanticException("La función '" + funcName + "' no está declarada", line);
        }

        if (!(symbol instanceof FuncSymbol)) {
            throw new SemanticException("'" + funcName + "' no es una función", line);
        }

        FuncSymbol funcSymbol = (FuncSymbol) symbol;

        // Comprobar número de argumentos
        if (arguments.size() != funcSymbol.getParamTypes().size()) {
            throw new SemanticException(
                "La función '" + funcName + "' espera " +
                funcSymbol.getParamTypes().size() + " argumentos pero se recibieron " +
                arguments.size(),
                line
            );
        }

        // Comprobar tipos de los argumentos
        for (int i = 0; i < arguments.size(); i++) {
            arguments.get(i).analyzeSafe(symTable);

            if (arguments.get(i).getType() == Type.ERROR) {
                this.type = Type.ERROR;
                return;
            }

            Type expectedType = funcSymbol.getParamTypes().get(i);
            Type actualType = arguments.get(i).getType();

            if (expectedType != actualType && actualType != Type.ERROR) {
                throw new SemanticException(
                    "Incompatibilidad de tipos en el argumento " + (i+1) +
                    " de la función '" + funcName + "': se esperaba " +
                    expectedType + ", se obtuvo " + actualType,
                    line
                );
            }
        }

        // Establecer el tipo de retorno
        this.type = funcSymbol.getType();
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        // Generar código para cada argumento y apilar parámetros
        StringBuilder tac = new StringBuilder();

        List<String> argTemps = new ArrayList<>();
        for (ExprNode arg : arguments) {
            tac.append(arg.generateTAC(tacGen));
            argTemps.add(tacGen.getLastTemp());
        }

        // Apilar parámetros en orden
        for (String argTemp : argTemps) {
            tac.append("param_e ").append(argTemp).append("\n"); //param_e: e de "empilar"
        }

        // Llamada a la función
        String resultTemp = tacGen.newTemp();
        tac.append(resultTemp).append(" = call ").append(funcName)
           .append(", ").append(arguments.size()).append("\n");
        /*tac.append(resultTemp).append(" = call ").append(funcName)
           .append("\n");*/

        return tac.toString();
    }
}
