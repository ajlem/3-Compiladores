package compilador.simbolos;

import java.util.*;

// Clase para la gestión de la tabla de símbolos con soporte de ámbitos anidados
public class SymbolTable {   
    // Pila de mapas, cada uno representa un ámbito
    private Stack<Map<String, SymbolB>> scopes;
    // Nivel de ámbito actual
    private int scopeLevel;
    // Constante para activar/desactivar impresión de ámbitos al salir
    public static final boolean PRINT_SCOPE_ON_EXIT = true;

    /**
     * Constructor. Inicializa la tabla con el ámbito global.
     */
    public SymbolTable() {
        scopes = new Stack<>();
        scopeLevel = 0;
        enterScope(); // Ámbito global
    }

    // Entra en un nuevo ámbito (por ejemplo, al entrar en una función o bloque)
    public void enterScope() {
        scopes.push(new HashMap<>());
        scopeLevel++;
    }

    // Sale del ámbito actual
    public void exitScope() {
        if (scopes.size() > 1) {
            if (PRINT_SCOPE_ON_EXIT) {
                System.out.println("Saliendo del ámbito: " + scopeLevel);
                for (Map.Entry<String, SymbolB> entry : scopes.peek().entrySet()) {
                    System.out.println("  " + entry.getKey() + " : " + entry.getValue());
                }
            }
            scopes.pop();
            scopeLevel--;
        }
    }

    // Inserta un símbolo en el ámbito actual
    public boolean insert(String name, SymbolB symbol) {
        Map<String, SymbolB> currentScope = scopes.peek();
        if (currentScope.containsKey(name)) {
            return false; // Ya declarado en este ámbito
        }
        currentScope.put(name, symbol);
        symbol.setScope(scopeLevel);
        return true;
    }

    // Busca un símbolo desde el ámbito más interno al más externo
    public SymbolB lookup(String name) {
        for (int i = scopes.size() - 1; i >= 0; i--) {
            SymbolB symbol = scopes.get(i).get(name);
            if (symbol != null) {
                return symbol;
            }
        }
        return null;
    }

    // Busca un símbolo solo en el ámbito actual
    public SymbolB lookupCurrentScope(String name) {
        return scopes.peek().get(name);
    }

    // Devuelve el nivel de ámbito actual
    public int getScopeLevel() {
        return scopeLevel;
    }

    /* --- FUNCIONES DE IMPRESIÓN --- */

    // Imprime los símbolos del ámbito actual
    public void printCurrentScope() {
        System.out.println("Ámbito actual: " + scopeLevel);
        for (Map.Entry<String, SymbolB> entry : scopes.peek().entrySet()) {
            System.out.println("  " + entry.getKey() + " : " + entry.getValue());
        }
    }

    // Imprime todos los ámbitos (solo útil si no se han salido de todos)
    public void printAllScopes() {
        System.out.println("Todos los ámbitos:");
        int level = 1;
        for (Map<String, SymbolB> scope : scopes) {
            System.out.println("Ámbito: " + level);
            for (Map.Entry<String, SymbolB> entry : scope.entrySet()) {
                System.out.println("  " + entry.getKey() + " : " + entry.getValue());
            }
            level++;
        }
    }
}