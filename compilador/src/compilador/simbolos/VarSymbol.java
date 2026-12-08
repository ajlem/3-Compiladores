package compilador.simbolos;

// Símbolo para variables (simples o arrays)
public class VarSymbol extends SymbolB {
    private boolean isArray;
    private int arraySize;

    /**
     * Constructor para variable simple
     * @param name Nombre de la variable
     * @param type Tipo de la variable
     */
    public VarSymbol(String name, Type type) {
        super(name, type);
        this.isArray = false;
    }

    /**
     * Constructor para array
     *  @param name Nombre del array
     * @param type Tipo de los elementos del array
     * @param arraySize Tamaño del array
     */
    public VarSymbol(String name, Type type, int arraySize) {
        super(name, type);
        this.isArray = true;
        this.arraySize = arraySize;
    }

    // GETTERS
    public boolean isArray() { return isArray; }
    public int getArraySize() { return arraySize; }

    @Override
    public String toString() {
        if (isArray) {
            return "VarSymbol{" + name + ", " + type + "[], size=" + arraySize + ", scope=" + scope + "}";
        }
        return "VarSymbol{" + name + ", " + type + ", scope=" + scope + "}";
    }
}