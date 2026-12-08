package compilador.simbolos;

import java.util.List;

// Símbolo para funciones
public class FuncSymbol extends SymbolB {
    private List<Type> paramTypes;
    private List<String> paramNames;

    /**
     * Constructor para símbolo de función
     * @param name Nombre de la función
     * @param returnType Tipo de retorno
     * @param paramTypes Lista de tipos de parámetros
     * @param paramNames Lista de nombres de parámetros
     * 
     */
    public FuncSymbol(String name, Type returnType, List<Type> paramTypes, List<String> paramNames) {
        super(name, returnType);
        this.paramTypes = paramTypes;
        this.paramNames = paramNames;
    }

    // GETTERS
    public List<Type> getParamTypes() { return paramTypes; }
    public List<String> getParamNames() { return paramNames; }

    @Override
    public String toString() {
        return "FuncSymbol{" + name + ", returns " + type + ", params=" + paramTypes + "}";
    }
}
