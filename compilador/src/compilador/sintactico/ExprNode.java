package compilador.sintactico;

// Clase abstracta base para todas las expresiones del árbol sintáctico
public abstract class ExprNode extends ASTNode {
    public ExprNode(int line) {
        super(line);
    }
}
