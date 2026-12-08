
package compilador;

import compilador.ensamblador.TACToM68K;
import compilador.intermedio.TACGenerator;
import compilador.lexico.Lexer;
import compilador.simbolos.SymbolTable;
import compilador.sintactico.ErrorRecovery;
import compilador.sintactico.ProgramNode;
import compilador.sintactico.SemanticException;
import compilador.sintactico.parser;
import java.io.*;
import java_cup.runtime.Symbol;


public class Compiler {
    // Tabla de símbolos global
    private SymbolTable symTable;
    // Generador de código intermedio (TAC)
    private TACGenerator tacGen;
    // Nodo raíz del AST
    private ProgramNode ast;

    // Gestión de errores y generador de ensamblador
    private ErrorRecovery errorRecovery;
    //private M68kGenerator m68kGen;
    private TACToM68K tacToM68k;

    /**
     * Constructor principal. Inicializa todos los componentes del compilador.
     */
    public Compiler() {
        symTable = new SymbolTable();
        tacGen = new TACGenerator();
        errorRecovery = new ErrorRecovery();
        tacToM68k = new TACToM68K();
    }

    /**
     * Ejecuta el proceso completo de compilación sobre un archivo fuente.
     * @param filename nombre del archivo fuente
     * @return true si la compilación fue exitosa, false si hubo errores
     */
    public boolean compile(String filename) {
        try {
            // Determinar si el archivo está en CODE_IN/ y preparar rutas de salida
            String outputPrefix = "";
            if (filename.replace('\\', '/').startsWith("CODE_IN/")) {
                File outDir = new File("CODE_OUT");
                if (!outDir.exists()) outDir.mkdirs();
                String baseName = new File(filename).getName();
                int dot = baseName.lastIndexOf('.');
                String nameNoExt = (dot > 0) ? baseName.substring(0, dot) : baseName;
                outputPrefix = "CODE_OUT/" + nameNoExt;
            }

            // Fase 1: Análisis léxico y sintáctico
            System.out.println("=== FASE 1: ANÁLISIS LÉXICO ===");
            PrintWriter tokensFileOut = outputPrefix.isEmpty() ? new PrintWriter("tokens.txt") : new PrintWriter(outputPrefix + "_tokens.txt");
            PrintWriter tokensOut = new PrintWriter(System.out, true) {
                @Override
                public void println(String x) {
                    super.println(x);
                    tokensFileOut.println(x);
                }
            };
            Lexer lexer = new Lexer(new FileReader(filename), tokensOut);
            lexer.setErrorRecovery(errorRecovery); // Para el lexer

            parser p = new parser(lexer);
            p.setErrorRecovery(errorRecovery); // Para el parser
            p.setSymbolTable(symTable);
            p.setTACGenerator(tacGen);

            Symbol parseResult = p.parse();
            tokensFileOut.close();

            // Comprobar errores léxicos/sintácticos
            if (errorRecovery.hasErrors()) {
                System.out.println("Error: el análisis sintáctico falló con errores\n");
                errorRecovery.printAllErrors();
                return false;
            }

            ast = (ProgramNode) parseResult.value;
            System.out.println("Análisis sintáctico completado correctamente");

            // Fase 2: Análisis semántico
            System.out.println("\n=== FASE 2: ANÁLISIS SEMÁNTICO ===");
            try {
                ast.analyzeSafe(symTable);
            } catch (Exception e) {
                System.err.println("Error inesperado durante el análisis semántico: " + e.getMessage());
            }

            // Comprobar errores semánticos
            if (errorRecovery.hasErrors()) {
                System.out.println("Error: el análisis semántico falló con errores\n");
                errorRecovery.printAllErrors();
                return false;
            }

            System.out.println("Análisis semántico completado correctamente");

            // Fase 3: Imprimir tabla de símbolos
            System.out.println("\n=== TABLA DE SÍMBOLOS ===");
            try (PrintWriter symTableOut = outputPrefix.isEmpty() ? new PrintWriter("symbolTable.txt") : new PrintWriter(outputPrefix + "_symbolTable.txt")) {
                PrintStream originalOut = System.out;
                PrintStream multiOut = new PrintStream(new OutputStream() {
                    @Override
                    public void write(int b) throws IOException {
                        originalOut.write(b);
                        symTableOut.write(b);
                    }
                });
                System.setOut(multiOut);
                printSymbolTable();
                System.setOut(originalOut);
            }

            // Fase 4: Generación de TAC
            System.out.println("\n=== FASE 3: GENERACIÓN DE TAC ===");
            String tac = ast.generateTAC(tacGen);
            System.out.println(tac);
            System.out.println("Generación de TAC completada correctamente");
            try (PrintWriter tacOut = outputPrefix.isEmpty() ? new PrintWriter("tac.txt") : new PrintWriter(outputPrefix + "_tac.txt")) {
                tacOut.print(tac);
            }

            // Fase 5: Optimización de TAC
            //System.out.println("\n=== FASE 4: OPTIMIZACIÓN ===");
            // TO-DO

            // Fase 6: Generación de código ensamblador (M68k)
            TACToM68K translator = new TACToM68K();
            String tacCode = String.join("\n", tac);
            String m68kCode = translator.translate(tacCode);
            System.out.println(m68kCode);
            if (!outputPrefix.isEmpty()) {
                try (PrintWriter m68kOut = new PrintWriter(outputPrefix + ".X68")) {
                    m68kOut.print(m68kCode);
                }
            }
            return true;

        } catch (SemanticException e) {
            System.err.println("\nERROR SEMÁNTICO: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.err.println("\nERROR DE COMPILACIÓN: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Imprime la tabla de símbolos completa (todos los ámbitos).
     */
    private void printSymbolTable() {
        symTable.printAllScopes();
    }

    public SymbolTable getSymbolTable() {
        return symTable;
    }

    public TACGenerator getTACGenerator() {
        return tacGen;
    }

    public ProgramNode getAST() {
        return ast;
    }

    /**
     * Método principal. Recibe el nombre del archivo fuente y ejecuta la compilación.
     * @param args Argumentos de línea de comandos
     */
    public static void main(String[] args) {
        // Si no hay argumentos, usar el valor por defecto (NetBeans)
        String fileNameDefault = "test.txt";
        String inputFile;
        if (args.length == 0) {
            // Opción: preguntar por archivo en CODE_IN/ si se desea
            System.out.println("No se proporcionó archivo. Usando archivo por defecto: " + fileNameDefault);
            System.out.println("¿Desea usar otro archivo de CODE_IN/? (s/n)");
            try {
                BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
                String resp = reader.readLine();
                if (resp != null && resp.trim().equalsIgnoreCase("s")) {
                    System.out.print("Introduzca el nombre del archivo (debe estar en CODE_IN/): ");
                    String nombre = reader.readLine();
                    if (nombre != null && !nombre.trim().isEmpty()) {
                        inputFile = "CODE_IN/" + nombre.trim();
                    } else {
                        inputFile = fileNameDefault;
                    }
                } else {
                    inputFile = fileNameDefault;
                }
            } catch (IOException e) {
                inputFile = fileNameDefault;
            }
        } else {
            // Si hay argumento, se asume que es el nombre del archivo en CODE_IN/
            inputFile = "CODE_IN/" + args[0];
        }

        Compiler compiler = new Compiler();
        boolean success = compiler.compile(inputFile);

        if (success) {
            System.out.println("\nCompilación finalizada correctamente.");
            System.exit(0);
        } else {
            System.out.println("\nCompilación fallida.");
            System.exit(1);
        }
    }
}
