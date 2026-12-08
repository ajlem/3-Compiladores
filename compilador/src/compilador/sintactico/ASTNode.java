package compilador.sintactico;

import compilador.intermedio.TACGenerator;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;

/**
 * Clase abstracta base para todos los nodos del AST (Abstract Syntax Tree).
 * Proporciona la estructura necesaria y métodos para análisis semántico y generación de código intermedio.
 */
public abstract class ASTNode {
    protected int line; // Línea del código fuente donde se encuentra el nodo. 
    protected Type type;     // Tipo de dato del nodo, utilizado para comprobación de tipos. 
    protected static ErrorRecovery errorRecovery; // Para gestión de errores y recuperación.
    
    /**
     * Constructor del nodo AST.
     * @param line Línea del código fuente asociada al nodo.
     */
    public ASTNode(int line) {
        this.line = line;
    }
    
    /**
     * Establece gestión de errores y recuperación.
     * @param recovery Instancia de ErrorRecovery.
     */
    public static void setErrorRecovery(ErrorRecovery recovery) {
        errorRecovery = recovery;
    }
    
    // Devuelve el tipo de dato del nodo.
    public Type getType() { return type; }
    //Establece el tipo de dato del nodo.
    public void setType(Type type) { this.type = type; }
    // Devuelve la línea del código fuente asociada al nodo.
    public int getLine() { return line; }
    
    /**
     * Realiza el análisis semántico "seguro" del nodo. Captura excepciones y reporta errores semánticos.
     * @param symTable Tabla de símbolos actual.
     */
    public final void analyzeSafe(SymbolTable symTable) {
        try {
            analyze(symTable);
        } catch (SemanticException e) {
            if (errorRecovery != null) {
                int errorLine = e.getLine() >= 0 ? e.getLine() : this.line;
                errorRecovery.reportSemanticError(e.getMessage(), errorLine);
            } else {
                System.err.println("Error semántico en la línea " + line + ": " + e.getMessage());
            }
            // Se asigna el tipo ERROR
            this.type = Type.ERROR;
        }
    }
    
    /**
     * Método abstracto para realizar el análisis semántico del nodo.
     * Debe ser implementado por cada subclase.
     * @param symTable Tabla de símbolos actual.
     * @throws SemanticException Si se detecta un error semántico.
     */
    public abstract void analyze(SymbolTable symTable) throws SemanticException;

    /**
     * Método abstracto para generar el código intermedio (3@) correspondiente al nodo.
     * Debe ser implementado por cada subclase.
     * @param tacGen Generador de código intermedio.
     * @return Código 3@ generado en formato String
     */
    public abstract String generateTAC(TACGenerator tacGen);
}