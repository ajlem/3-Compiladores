package compilador.simbolos;

// Símbolo para constantes (simples o arrays)
public class ConstSymbol extends SymbolB {
    private Object value;
    private boolean isArray;
    private int arraySize;

    /**
     * Constructor para constante simple
     */
    public ConstSymbol(String name, Type type, Object value) {
        super(name, type);
        this.value = value;
        this.isArray = false;
    }

    /**
     * Constructor para constante array
     */
    public ConstSymbol(String name, Type type, Object value, int arraySize) {
        super(name, type);
        this.value = value;
        this.isArray = true;
        this.arraySize = arraySize;
    }

    // GETTERS
    public Object getValue() { return value; }
    public boolean isArray() { return isArray; }
    public int getArraySize() { return arraySize; }

    @Override
    public String toString() {
        return "ConstSymbol{" + name + ", " + type + ", value=" + value + ", scope=" + scope + "}";
    }
}
