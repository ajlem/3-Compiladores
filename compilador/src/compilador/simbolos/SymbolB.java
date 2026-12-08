
package compilador.simbolos;

// Clase base para todos los símbolos de la tabla de símbolos
public class SymbolB {
    // Nombre del símbolo
    protected String name;
    // Tipo del símbolo
    protected Type type;
    // Ámbito en el que está declarado
    protected int scope;
    // Desplazamiento en memoria
    protected int offset;

    /**
     * Constructor de símbolo base
     */
    public SymbolB(String name, Type type) {
        this.name = name;
        this.type = type;
    }

    // GETTERS y SETTERS
    public String getName() { return name; }
    public Type getType() { return type; }
    public int getScope() { return scope; }
    public void setScope(int scope) { this.scope = scope; }
    public int getOffset() { return offset; }
    public void setOffset(int offset) { this.offset = offset; }

    @Override
    public String toString() {
        return "Symbol{" + name + ", " + type + ", scope=" + scope + "}";
    }
}
