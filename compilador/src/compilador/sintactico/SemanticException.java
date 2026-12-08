package compilador.sintactico;

// Excepción para errores semánticos detectados durante el análisis
public class SemanticException extends Exception {
    private int line;

    /**
     * Constructor con mensaje y línea
     * @param message Mensaje de error
     * @param line Línea del código fuente donde ocurrió el error
     */
    public SemanticException(String message, int line) {
        super(message);
        this.line = line;
    }

    /**
     * Constructor solo con mensaje (en teoría no debería usarse)
     * @param message Mensaje de error
     * 
     */
    public SemanticException(String message) {
        this(message, -1);
    }

    // GETTER
    public int getLine() { return line; }
}
