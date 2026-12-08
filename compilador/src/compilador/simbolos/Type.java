package compilador.simbolos;

// Tipos de datos soportados por el compilador
public enum Type {
    INT, FLOAT, BOOL, CHAR, VOID, ERROR;

    // Conversión desde string a tipo
    public static Type fromString(String s) {
        switch(s.toUpperCase()) {
            case "INT": return INT;
            case "FLOAT": return FLOAT;
            case "BOOL": return BOOL;
            case "CHAR": return CHAR;
            default: return ERROR;
        }
    }

    // Tamaño en bytes de cada tipo
    public int getSize() {
        switch(this) {
            case INT: return 4;
            case FLOAT: return 4;
            case BOOL: return 1;
            case CHAR: return 1;
            default: return 0;
        }
    }
}
