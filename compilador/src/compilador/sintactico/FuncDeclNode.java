package compilador.sintactico;
import compilador.intermedio.TACGenerator;
import compilador.simbolos.FuncSymbol;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;
import compilador.simbolos.VarSymbol;

import java.util.ArrayList;
import java.util.List;

public class FuncDeclNode extends ASTNode {
    // Tipo de retorno de la función
    private Type returnType;
    // Nombre de la función
    private String funcName;
    // Lista de parámetros
    private List<Param> params;
    // Cuerpo de la función
    private List<ASTNode> body;

    // Indica si la función tiene sentencia return
    private boolean hasReturnStmt;

    /**
     * Constructor para nodo de declaración de función.
     * @param returnType Tipo de retorno de la función
     * @param funcName Nombre de la función
     * @param params Lista de parámetros
     * @param body Cuerpo de la función
     * @param line Línea del código fuente
     */
    public FuncDeclNode(Type returnType, String funcName, List<Param> params, List<ASTNode> body, int line) {
        super(line);
        this.returnType = returnType;
        this.funcName = funcName;
        this.params = params;
        this.body = body;
    }

    // Comprueba si el "cuerpo" contiene una sentencia return
    private boolean checkForReturn(List<ASTNode> stmts) {
        for (ASTNode stmt : stmts) {
            if (stmt instanceof ReturnNode) {
                return true;
            }
        }
        return false;
    }

    // GETTERS
    public String getFuncName() { return funcName; }
    public Type getReturnType() { return returnType; }
    public List<Param> getParams() { return params; }
    public List<ASTNode> getBody() { return body; }

    @Override
    public void analyze(SymbolTable symTable) throws SemanticException {
        // Comprobar si la función ya está declarada
        if (symTable.lookupCurrentScope(funcName) != null) {
            throw new SemanticException("La función '" + funcName + "' ya está declarada", line);
        }

        List<Type> paramTypes = new ArrayList<>();
        List<String> paramNames = new ArrayList<>();
        for (Param p : params) {
            paramTypes.add(p.type);
            paramNames.add(p.name);
        }

        FuncSymbol funcSymbol = new FuncSymbol(funcName, returnType, paramTypes, paramNames);
        symTable.insert(funcName, funcSymbol);

        // Entrar en el ámbito de la función
        symTable.enterScope();

        // Insertar los parámetros en el ámbito de la función
        for (Param p : params) {
            VarSymbol paramSymbol = new VarSymbol(p.name, p.type);
            symTable.insert(p.name, paramSymbol);
        }

        // Analizar el cuerpo de la función
        for (ASTNode stmt : body) {
            stmt.analyzeSafe(symTable);
        }

        // Comprobar que las funciones no void tengan return
        hasReturnStmt = checkForReturn(body);
        if (returnType != Type.VOID && !hasReturnStmt) {
            throw new SemanticException(
                "La función no void '" + funcName + "' debe tener una sentencia return",
                line
            );
        }

        symTable.exitScope();
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        StringBuilder tac = new StringBuilder();
        tac.append("FUNC_").append(funcName).append(":\n");

        // Generar código para los parámetros
        /*for (Param p : params) {
            tac.append("  param_d ").append(p.name).append("\n"); //d de "desempilar"
        }*/

        for (int i = params.size() - 1; i >= 0; i--) { //Orden inverso para desempilar parámetros
            Param p = params.get(i);
            tac.append("  param_d ").append(p.name).append("\n"); //d de "desempilar"
        }

        // Generar cuerpo de la función
        for (ASTNode stmt : body) {
            tac.append(stmt.generateTAC(tacGen));
        }

        tac.append("END FUNC ").append(funcName).append("\n");
        return tac.toString();
    }

    
}
