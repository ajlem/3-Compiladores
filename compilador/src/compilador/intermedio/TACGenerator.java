package compilador.intermedio;

/**
 * Clase encargada de generar el código intermedio (Three Address Code, TAC) para el compilador.
 */
public class TACGenerator {
    // Contador para variables temporales
    private int tempCounter;
    // Contador para etiquetas
    private int labelCounter;
    // Última variable temporal generada
    private String lastTemp;
    // Acumulador de instrucciones TAC generadas
    private StringBuilder code;

    /**
     * Constructor. Inicializa los contadores y el acumulador de código.
     */
    public TACGenerator() {
        tempCounter = 0;
        labelCounter = 0;
        code = new StringBuilder();
    }

    /**
     * Genera una nueva variable temporal (t0, t1, ...).
     * @return nombre de la variable temporal
     */
    public String newTemp() {
        lastTemp = "t" + tempCounter++;
        return lastTemp;
    }

    /**
     * Genera una nueva etiqueta (L0, L1, ...).
     * @return nombre de la etiqueta
     */
    public String newLabel() {
        return "L" + labelCounter++;
    }

    /**
     * Devuelve la última variable temporal generada.
     */
    public String getLastTemp() {
        return lastTemp;
    }

    /**
     * Añade una instrucción TAC al acumulador de código.
     * @param instruction instrucción en formato texto
     */
    public void emit(String instruction) {
        code.append(instruction).append("\n");
    }

    /**
     * Devuelve el código TAC generado hasta el momento.
     */
    public String getCode() {
        return code.toString();
    }

    /**
     * Reinicia los contadores y el acumulador de código.
     */
    public void reset() {
        tempCounter = 0;
        labelCounter = 0;
        code = new StringBuilder();
    }
}
