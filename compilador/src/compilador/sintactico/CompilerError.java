package compilador.sintactico;

// Clase que representa un error detectado por el compilador
public class CompilerError {
    // Tipos de error posibles
    public enum ErrorType {
        LEXICO, SINTACTICO, SEMANTICO
    }

    private ErrorType type;
    private String message;
    private int line;
    private int column;

    /**
     * Constructor con línea y columna
     * @param type Tipo de error
     * @param message Mensaje de error
     * @param line Línea del código fuente donde ocurrió el error
     * @param column Columna del código fuente donde ocurrió el error
     */
    public CompilerError(ErrorType type, String message, int line, int column) {
        this.type = type;
        this.message = message;
        this.line = line;
        this.column = column;
    }

    /**
     * Constructor solo con línea
     * @param type Tipo de error
     * @param message Mensaje de error
     * @param line Línea del código fuente donde ocurrió el error
     */
    public CompilerError(ErrorType type, String message, int line) {
        this(type, message, line, -1);
    }

    // GETTERS
    public ErrorType getType() { return type; }
    public String getMessage() { return message; }
    public int getLine() { return line; }
    public int getColumn() { return column; }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(type).append(" ERROR] ");
        sb.append("Línea ").append(line);
        if (column >= 0) {
            sb.append(":").append(column);
        }
        sb.append(" - ").append(message);
        return sb.toString();
    }
}
