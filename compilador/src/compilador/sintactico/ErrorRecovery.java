package compilador.sintactico;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Clase para la gestión y recuperación de errores del compilador
public class ErrorRecovery {
    private List<CompilerError> errors;
    private boolean recoveryMode;

    /**
     * Constructor. Inicializa la lista de errores y el modo de recuperación.
     */
    public ErrorRecovery() {
        this.errors = new ArrayList<>();
        this.recoveryMode = false;
    }

    // Reportar error léxico
    public void reportLexicalError(String message, int line, int column) {
        errors.add(new CompilerError(CompilerError.ErrorType.LEXICO, message, line, column));
    }

    // Reportar error sintáctico
    public void reportSyntaxError(String message, int line, int column) {
        errors.add(new CompilerError(CompilerError.ErrorType.SINTACTICO, message, line, column));
    }

    // Reportar error semántico
    public void reportSemanticError(String message, int line) {
        errors.add(new CompilerError(CompilerError.ErrorType.SEMANTICO, message, line, -1));
    }

    // ¿Hay errores?
    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    // Número de errores
    public int getErrorCount() {
        return errors.size();
    }

    // Obtener lista de errores
    public List<CompilerError> getErrors() {
        return new ArrayList<>(errors);
    }

    // Imprimir todos los errores agrupados por tipo
    public void printAllErrors() {
        if (errors.isEmpty()) {
            return;
        }

        System.err.println("\n" + "=".repeat(60));
        System.err.println("ERRORES DE COMPILACIÓN ENCONTRADOS: " + errors.size());
        System.err.println("=".repeat(60));

        // Agrupar por tipo
        Map<CompilerError.ErrorType, List<CompilerError>> grouped = new HashMap<>();
        for (CompilerError error : errors) {
            grouped.computeIfAbsent(error.getType(), k -> new ArrayList<>()).add(error);
        }

        // Imprimir errores léxicos
        if (grouped.containsKey(CompilerError.ErrorType.LEXICO)) {
            System.err.println("\nERRORES LÉXICOS:");
            for (CompilerError error : grouped.get(CompilerError.ErrorType.LEXICO)) {
                System.err.println("  " + error);
            }
        }

        // Imprimir errores sintácticos
        if (grouped.containsKey(CompilerError.ErrorType.SINTACTICO)) {
            System.err.println("\nERRORES SINTÁCTICOS:");
            for (CompilerError error : grouped.get(CompilerError.ErrorType.SINTACTICO)) {
                System.err.println("  " + error);
            }
        }

        // Imprimir errores semánticos
        if (grouped.containsKey(CompilerError.ErrorType.SEMANTICO)) {
            System.err.println("\nERRORES SEMÁNTICOS:");
            for (CompilerError error : grouped.get(CompilerError.ErrorType.SEMANTICO)) {
                System.err.println("  " + error);
            }
        }

        System.err.println("\n" + "=".repeat(60));
    }

    // Limpiar todos los errores
    public void clear() {
        errors.clear();
        recoveryMode = false;
    }
}
