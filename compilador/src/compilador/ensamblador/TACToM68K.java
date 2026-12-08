package compilador.ensamblador;

import java.util.*;
import java.util.regex.*;

/**
 * Traductor de TAC a ensamblador Motorola 68000 para EASy68K
 * 
 * Convierte código de tres direcciones (TAC) a lenguaje ensamblador Motorola 68000
 * compatible con el simulador EASy68K.
 */
public class TACToM68K {
    private Map<String, String> tempToRegister;
    private Map<String, Integer> labelMap;
    private Set<String> variables;
    private Set<String> arrays;
    private List<String> dataSection;
    private int registerCounter;
    private int labelCounter;
    private static final int MAX_DATA_REGS = 8; // D0-D7
    private static final int MAX_ADDR_REGS = 7; // A0-A6 (A7 es el puntero de pila)
    
    public TACToM68K() {
        tempToRegister = new HashMap<>();
        labelMap = new HashMap<>();
        variables = new HashSet<>();
        arrays = new HashSet<>();
        dataSection = new ArrayList<>();
        registerCounter = 0;
        labelCounter = 0;
    }
    
    /**
     * Método principal de traducción
     */
    public String translate(String tacCode) {
        StringBuilder asm = new StringBuilder();

        // Analiza el TAC para identificar variables y arrays
        preProcess(tacCode);

        // Divide el TAC en código de funciones y código principal, rastreando nombres de parámetros
        List<String> functionLines = new ArrayList<>();
        List<String> mainLines = new ArrayList<>();
        boolean inFunction = false;
        boolean hasReturn = false;
        int currentFuncParams = 0;
        List<String> currentFuncParamsNames = new ArrayList<>();
        for (String line : tacCode.split("\n")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("FUNC_")) {
                inFunction = true;
                hasReturn = false;
                currentFuncParams = 0;
                currentFuncParamsNames.clear();
            }
            if (inFunction) {
                functionLines.add(line);
                if (trimmed.startsWith("param_d ")) {
                    currentFuncParams++;
                    currentFuncParamsNames.add(trimmed.substring(8).trim());
                }
                if (trimmed.startsWith("return")) {
                    hasReturn = true;
                }
            } else {
                mainLines.add(line);
            }
            if (trimmed.startsWith("END FUNC")) {
                // Marca el final de la función con información de parámetros
                functionLines.add("END_FUNC_MARKER" + (hasReturn ? "_RETURNED" : "") + "_PARAMS_" + currentFuncParams + "_NAMES_" + String.join(",", currentFuncParamsNames));
                inFunction = false;
            }
        }

        // Añade encabezado
        asm.append("    ORG    $1000\n");

        // Emite todo el código de funciones primero (antes de START:)
        for (String line : functionLines) {
            String trimmed = line.trim();
            // Prólogo de función: LINK A6,#0 y desempaquetado de parámetros
            if (trimmed.startsWith("FUNC_")) {
                String funcLabel = trimmed.substring(0, trimmed.endsWith(":") ? trimmed.length() - 1 : trimmed.length());
                asm.append(funcLabel).append(":\n    LINK    A6,#0\n");
                // Emite desempaquetado de parámetros usando MOVE.W n(A6),Dx
                Pattern paramNamesPattern = Pattern.compile("FUNC_.*");
                // Necesitamos extraer el número de parámetros del END_FUNC_MARKER más adelante, así que lo buscamos
                // Por ahora, escaneamos hacia adelante para encontrar el END_FUNC_MARKER correspondiente
                int paramsCount = 0;
                String[] paramNames = new String[0];
                for (String futureLine : functionLines) {
                    String ft = futureLine.trim();
                    if (ft.startsWith("END_FUNC_MARKER")) {
                        Pattern p = Pattern.compile("END_FUNC_MARKER.*_PARAMS_(\\d+)_NAMES_(.*)");
                        Matcher m = p.matcher(ft);
                        if (m.find()) {
                            paramsCount = Integer.parseInt(m.group(1));
                            String namesStr = m.group(2);
                            if (!namesStr.isEmpty()) {
                                paramNames = namesStr.split(",");
                            }
                        }
                        break;
                    }
                }
                // Emite desempaquetado de parámetros y almacena en memoria si es variable
                int offset = 8;
                for (int i = 0; i < paramsCount; i++) {
                    String reg = "D" + i;
                    String paramName = (i < paramNames.length) ? paramNames[i] : ("param" + i);
                    asm.append("    MOVE.W  ").append(offset).append("(A6),").append(reg).append(" ; param ").append(paramName).append("\n");
                    // Si el parámetro es una variable global/local, almacena en memoria
                    if (variables.contains(paramName)) {
                        asm.append("    MOVE.W ").append(reg).append(",").append(paramName).append("\n");
                    }
                    offset += 2;
                }
                continue;
            }
            if (trimmed.startsWith("END_FUNC_MARKER")) {
                // Solo emite RTS si la función es void (sin return explícito)
                if (!trimmed.contains("_RETURNED")) {
                    asm.append("    UNLK    A6\n    RTS\n");
                }
                // Si la función tiene return, la instrucción return maneja UNLK y RTS
                continue;
            }
            String instruction = translateInstruction(trimmed);
            if (instruction != null && !instruction.isEmpty()) {
                asm.append(instruction);
            }
        }

        // Ahora emite el código principal después de START:
        asm.append("START:\n");
        asm.append("* Traducción de TAC a M68K\n\n");
        for (String line : mainLines) {
            String instruction = translateInstruction(line.trim());
            if (instruction != null && !instruction.isEmpty()) {
                asm.append(instruction);
            }
        }

        // Añade SIMHALT
        asm.append("\n    SIMHALT\n\n");

        // Añade sección de datos
        asm.append("* Variables y Constantes\n");
        for (String data : dataSection) {
            asm.append(data).append("\n");
        }

        asm.append("\n    END    START\n");

        return asm.toString();
    }
    
    /**
     * Preprocesa el TAC para identificar variables y arrays
     */
    private void preProcess(String tacCode) {
        String[] lines = tacCode.split("\n");
        Pattern varPattern = Pattern.compile("^([a-zA-Z_][a-zA-Z0-9_]*)\\s*=");
        Pattern arrayPattern = Pattern.compile("([a-zA-Z_][a-zA-Z0-9_]*)\\[");
        Pattern allocPattern = Pattern.compile("([a-zA-Z_][a-zA-Z0-9_]*)\\s*=\\s*ALLOC");

        boolean inFunction = false;
        Set<String> globalVars = new HashSet<>();
        Set<String> globalArrays = new HashSet<>();

        for (String line : lines) {
            line = line.trim();
            if (line.startsWith("FUNC_")) inFunction = true;
            if (line.startsWith("END FUNC")) inFunction = false;

            // Solo recolecta variables globales fuera de funciones
            if (!inFunction) {
                // Verifica asignación de arrays
                Matcher allocMatcher = allocPattern.matcher(line);
                if (allocMatcher.find()) {
                    String arrayName = allocMatcher.group(1);
                    globalArrays.add(arrayName);
                    continue;
                }

                // Verifica acceso a arrays
                Matcher arrayMatcher = arrayPattern.matcher(line);
                if (arrayMatcher.find()) {
                    String arrayName = arrayMatcher.group(1);
                    globalArrays.add(arrayName);
                }

                // Verifica asignación de variables (no temporales)
                Matcher varMatcher = varPattern.matcher(line);
                if (varMatcher.find()) {
                    String varName = varMatcher.group(1);
                    if (!varName.startsWith("t") && !varName.matches("t\\d+")) {
                        globalVars.add(varName);
                    }
                }
            }
        }

        variables = globalVars;
        arrays = globalArrays;
        dataSection.clear();
        for (String var : variables) {
            dataSection.add(var + "    DC.W    0    ; variable");
        }
        for (String arr : arrays) {
            dataSection.add(arr + "    DS.W    100  ; array (100 palabras)");
        }
    }
    
    /**
     * Traduce una instrucción TAC
     */
    private String translateInstruction(String line) {
        StringBuilder asm = new StringBuilder();
        
        // Maneja etiquetas
        if (line.endsWith(":")) {
            return line + "\n";
        }
        
        // Maneja declaraciones de funciones (usando prefijo FUNC_)
        if (line.startsWith("FUNC_")) {
            String funcName = line.substring(5).trim();
            if (funcName.endsWith(":")) {
                funcName = funcName.substring(0, funcName.length() - 1);
            }
            // Reinicia la asignación de registros para cada función
            registerCounter = 0;
            tempToRegister.clear();
            return funcName + ":\n";
        }

        // END FUNC se maneja en translate(), no hacer nada aquí
        if (line.startsWith("END FUNC")) {
            return "";
        }
        
        // Maneja goto
        if (line.startsWith("goto ")) {
            String label = line.substring(5).trim();
            return "    BRA    " + label + "\n";
        }
        
        // Maneja ifFalse
        if (line.startsWith("ifFalse ")) {
            Pattern p = Pattern.compile("ifFalse\\s+(\\S+)\\s+goto\\s+(\\S+)");
            Matcher m = p.matcher(line);
            if (m.find()) {
                String temp = m.group(1);
                String label = m.group(2);
                String reg = getRegister(temp);
                return "    TST.W  " + reg + "\n" +
                       "    BEQ    " + label + "\n";
            }
        }
        
        // Maneja return
        if (line.startsWith("return")) {
            if (line.equals("return")) {
                // Return void - solo emite UNLK y RTS una vez
                return "    UNLK    A6\n    RTS\n";
            } else {
                Pattern p = Pattern.compile("return\\s+(\\S+)");
                Matcher m = p.matcher(line);
                if (m.find()) {
                    String temp = m.group(1);
                    String reg = getRegister(temp);
                    // Coloca el valor de retorno en D0, luego UNLK y RTS
                    return "    MOVE.W " + reg + ",D0\n    UNLK    A6\n    RTS\n";
                }
            }
        }
        
        // Maneja OUTPUT
        if (line.startsWith("OUTPUT ")) {
            String temp = line.substring(7).trim();
            String reg = getRegister(temp);
            return "    MOVE.W " + reg + ",D1\n" +
                   "    MOVE.B #3,D0\n" +
                   "    TRAP   #15\n";
        }
        
        // Maneja INPUT
        Pattern inputPattern = Pattern.compile("(\\S+)\\s*=\\s*INPUT");
        Matcher inputMatcher = inputPattern.matcher(line);
        if (inputMatcher.matches()) {
            String dest = inputMatcher.group(1);
            String reg = getRegister(dest);
            return "    MOVE.B #4,D0\n" +
                   "    TRAP   #15\n" +
                   "    MOVE.W D1," + reg + "\n";
        }
        
        // Maneja param_e (empilara)
        if (line.startsWith("param_e ")) {
            String temp = line.substring(8).trim();
            String reg = getRegister(temp);
            return "    MOVE.W " + reg + ",-(SP)\n";
        }

        // Elimina param_d (desempilar, no se maneja aquí)
        if (line.startsWith("param_d ")) {
            return "";
        }
        
        // Maneja llamada a función (usa prefijo FUNC_ para etiqueta)
        Pattern callPattern = Pattern.compile("(\\S+)\\s*=\\s*call\\s+(\\S+)(?:,\\s*(\\d+))?");
        Matcher callMatcher = callPattern.matcher(line);
        if (callMatcher.matches()) {
            String result = callMatcher.group(1);
            String funcName = callMatcher.group(2);
            String paramCountStr = callMatcher.group(3);
            String reg = getRegister(result);
            String label = funcName.startsWith("FUNC_") ? funcName : ("FUNC_" + funcName);
            
            // Determina número de parámetros
            int nParams = 0;
            if (paramCountStr != null && !paramCountStr.isEmpty()) {
                nParams = Integer.parseInt(paramCountStr);
            }
            
            StringBuilder sb = new StringBuilder();
            sb.append("    JSR    ").append(label).append("\n");
            if (nParams > 0) {
                sb.append("    ADDQ.L #").append(2 * nParams).append(",SP\n");
            }
            sb.append("    MOVE.W D0,").append(reg).append("\n");
            return sb.toString();
        }
        
        // Maneja asignación de arrays
        Pattern allocPattern = Pattern.compile("(\\S+)\\s*=\\s*ALLOC\\s+(\\d+)");
        Matcher allocMatcher = allocPattern.matcher(line);
        if (allocMatcher.matches()) {
            // Array ya asignado en la sección de datos
            return "* Array " + allocMatcher.group(1) + " asignado\n";
        }
        
        // Maneja asignación de elemento de array: array[indice] = valor
        Pattern arrayAssignPattern = Pattern.compile("(\\S+)\\[(\\d+)\\]\\s*=\\s*(\\S+)");
        Matcher arrayAssignMatcher = arrayAssignPattern.matcher(line);
        if (arrayAssignMatcher.matches()) {
            String arrayName = arrayAssignMatcher.group(1);
            int index = Integer.parseInt(arrayAssignMatcher.group(2));
            String value = arrayAssignMatcher.group(3);
            String valueReg = getRegister(value);
            int offset = index * 2; // 2 bytes per word
            return "    MOVE.W " + valueReg + "," + arrayName + "+" + offset + "\n";
        }
        
        // Maneja cálculo de dirección de array: tx = array + ty
        Pattern arrayAddrPattern = Pattern.compile("(\\S+)\\s*=\\s*(\\S+)\\s*\\+\\s*(\\S+)");
        Matcher arrayAddrMatcher = arrayAddrPattern.matcher(line);
        if (arrayAddrMatcher.matches()) {
            String result = arrayAddrMatcher.group(1);
            String operand1 = arrayAddrMatcher.group(2);
            String operand2 = arrayAddrMatcher.group(3);
            
            // Verifica si operand1 es un array
            if (arrays.contains(operand1)) {
                String indexReg = getRegister(operand2);
                String resultReg = getRegisterAddr(result);
                return "    LEA    " + operand1 + "," + resultReg + "\n" +
                       "    LSL.W  #1," + indexReg + "\n" +
                       "    ADD.W  " + indexReg + "," + resultReg + "\n";
            }
        }
        
        // Maneja desreferenciación de memoria: tx = *ty
        Pattern derefPattern = Pattern.compile("(\\S+)\\s*=\\s*\\*(\\S+)");
        Matcher derefMatcher = derefPattern.matcher(line);
        if (derefMatcher.matches()) {
            String result = derefMatcher.group(1);
            String pointer = derefMatcher.group(2);
            String ptrReg = getRegisterAddr(pointer);
            String resultReg = getRegister(result);
            return "    MOVE.W (" + ptrReg + ")," + resultReg + "\n";
        }
        
        // Maneja operaciones binarias: tx = ty op tz
        Pattern binOpPattern = Pattern.compile("(\\S+)\\s*=\\s*(\\S+)\\s*([+\\-*/%<>=!&|]+)\\s*(\\S+)");
        Matcher binOpMatcher = binOpPattern.matcher(line);
        if (binOpMatcher.matches()) {
            String result = binOpMatcher.group(1);
            String left = binOpMatcher.group(2);
            String op = binOpMatcher.group(3);
            String right = binOpMatcher.group(4);
            
            return translateBinaryOp(result, left, op, right);
        }
        
        // Maneja asignación simple: dest = source
        Pattern assignPattern = Pattern.compile("(\\S+)\\s*=\\s*(\\S+)");
        Matcher assignMatcher = assignPattern.matcher(line);
        if (assignMatcher.matches()) {
            String dest = assignMatcher.group(1);
            String source = assignMatcher.group(2);

            // Si el destino es una variable (no temporal), almacena en memoria
            if (variables.contains(dest)) {
                // El origen puede ser inmediato, variable o temporal
                if (source.matches("-?\\d+")) {
                    return "    MOVE.W #" + source + "," + dest + "\n";
                } else if (variables.contains(source)) {
                    return "    MOVE.W " + source + "," + dest + "\n";
                } else {
                    String sourceReg = getRegister(source);
                    return "    MOVE.W " + sourceReg + "," + dest + "\n";
                }
            } else {
                // El destino es temporal, así que asigna a registro
                String destReg = getRegister(dest);
                if (source.matches("-?\\d+")) {
                    return "    MOVE.W #" + source + "," + destReg + "\n";
                } else if (variables.contains(source)) {
                    // Carga desde memoria a registro
                    return "    MOVE.W " + source + "," + destReg + "\n";
                } else {
                    String sourceReg = getRegister(source);
                    return "    MOVE.W " + sourceReg + "," + destReg + "\n";
                }
            }
        }
        
        return "* Instrucción desconocida: " + line + "\n";
    }
    
    /**
     * Traduce operaciones binarias
     */
    private String translateBinaryOp(String result, String left, String op, String right) {
        String leftReg = getRegister(left);
        String rightReg = getRegister(right);
        String resultReg = getRegister(result);
        
        // Carga el operando izquierdo
        StringBuilder asm = new StringBuilder();
        if (left.matches("-?\\d+")) {
            asm.append("    MOVE.W #").append(left).append(",").append(resultReg).append("\n");
        } else if (variables.contains(left)) {
            asm.append("    MOVE.W ").append(left).append(",").append(resultReg).append("\n");
        } else {
            asm.append("    MOVE.W ").append(leftReg).append(",").append(resultReg).append("\n");
        }
        
        // Aplica la operación
        switch (op) {
            case "&&": {
                // AND lógico: result = (left != 0) && (right != 0)
                String andFalse = "AND_FALSE" + (labelCounter++);
                String andEnd = "AND_END" + (labelCounter++);
                // Prueba operando izquierdo
                asm.append("    TST.W  ").append(leftReg).append("\n");
                asm.append("    BEQ    ").append(andFalse).append("\n");
                // Prueba operando derecho
                asm.append("    TST.W  ").append(rightReg).append("\n");
                asm.append("    BEQ    ").append(andFalse).append("\n");
                // Ambos distintos de cero: verdadero
                asm.append("    MOVE.W #1,").append(resultReg).append("\n");
                asm.append("    BRA    ").append(andEnd).append("\n");
                // Rama falso
                asm.append(andFalse).append(":\n");
                asm.append("    MOVE.W #0,").append(resultReg).append("\n");
                // Etiqueta final
                asm.append(andEnd).append(":\n");
                break;
            }
            case "||": {
                // OR lógico: result = (left != 0) || (right != 0)
                String orTrue = "OR_TRUE" + (labelCounter++);
                String orEnd = "OR_END" + (labelCounter++);
                // Prueba operando izquierdo
                asm.append("    TST.W  ").append(leftReg).append("\n");
                asm.append("    BNE    ").append(orTrue).append("\n");
                // Prueba operando derecho
                asm.append("    TST.W  ").append(rightReg).append("\n");
                asm.append("    BNE    ").append(orTrue).append("\n");
                // Ambos cero: falso
                asm.append("    MOVE.W #0,").append(resultReg).append("\n");
                asm.append("    BRA    ").append(orEnd).append("\n");
                // Rama verdadero
                asm.append(orTrue).append(":\n");
                asm.append("    MOVE.W #1,").append(resultReg).append("\n");
                // Etiqueta final
                asm.append(orEnd).append(":\n");
                break;
            }
            case "+":
                if (right.matches("-?\\d+")) {
                    asm.append("    ADD.W  #").append(right).append(",").append(resultReg).append("\n");
                } else if (variables.contains(right)) {
                    asm.append("    ADD.W  ").append(right).append(",").append(resultReg).append("\n");
                } else {
                    asm.append("    ADD.W  ").append(rightReg).append(",").append(resultReg).append("\n");
                }
                break;
                
            case "-":
                if (right.matches("-?\\d+")) {
                    asm.append("    SUB.W  #").append(right).append(",").append(resultReg).append("\n");
                } else if (variables.contains(right)) {
                    asm.append("    SUB.W  ").append(right).append(",").append(resultReg).append("\n");
                } else {
                    asm.append("    SUB.W  ").append(rightReg).append(",").append(resultReg).append("\n");
                }
                break;
                
            case "*":
                if (right.matches("-?\\d+")) {
                    asm.append("    MULS.W #").append(right).append(",").append(resultReg).append("\n");
                } else if (variables.contains(right)) {
                    asm.append("    MULS.W ").append(right).append(",").append(resultReg).append("\n");
                } else {
                    asm.append("    MULS.W ").append(rightReg).append(",").append(resultReg).append("\n");
                }
                break;
                
            case "/":
                if (right.matches("-?\\d+")) {
                    asm.append("    EXT.L  ").append(resultReg).append("\n");
                    asm.append("    DIVS.W #").append(right).append(",").append(resultReg).append("\n");
                } else if (variables.contains(right)) {
                    asm.append("    EXT.L  ").append(resultReg).append("\n");
                    asm.append("    DIVS.W ").append(right).append(",").append(resultReg).append("\n");
                } else {
                    asm.append("    EXT.L  ").append(resultReg).append("\n");
                    asm.append("    DIVS.W ").append(rightReg).append(",").append(resultReg).append("\n");
                }
                break;
                
            // Operadores relacionales
            case "<":
            case ">":
            case "==":
            case "!=":
                return translateRelationalOp(result, left, op, right);
                
            default:
                asm.append("* Operador no soportado: ").append(op).append("\n");
        }
        
        return asm.toString();
    }
    
    /**
     * Traduce operaciones relacionales
     */
    private String translateRelationalOp(String result, String left, String op, String right) {
        StringBuilder asm = new StringBuilder();
        String leftReg = getRegister(left);
        String rightReg = getRegister(right);
        String resultReg = getRegister(result);
        
        // Carga el operando izquierdo
        if (left.matches("-?\\d+")) {
            asm.append("    MOVE.W #").append(left).append(",").append(leftReg).append("\n");
        } else if (variables.contains(left)) {
            asm.append("    MOVE.W ").append(left).append(",").append(leftReg).append("\n");
        }
        
        // Compara
        if (right.matches("-?\\d+")) {
            asm.append("    CMP.W  #").append(right).append(",").append(leftReg).append("\n");
        } else if (variables.contains(right)) {
            asm.append("    CMP.W  ").append(right).append(",").append(leftReg).append("\n");
        } else {
            asm.append("    CMP.W  ").append(rightReg).append(",").append(leftReg).append("\n");
        }
        
        // Establece el resultado según la condición
        String trueLabel = "TRUE" + (labelCounter++);
        String endLabel = "END" + (labelCounter++);
        
        switch (op) {
            case "<":
                asm.append("    BLT    ").append(trueLabel).append("\n");
                break;
            case ">":
                asm.append("    BGT    ").append(trueLabel).append("\n");
                break;
            case "==":
                asm.append("    BEQ    ").append(trueLabel).append("\n");
                break;
            case "!=":
                asm.append("    BNE    ").append(trueLabel).append("\n");
                break;
        }
        
        asm.append("    MOVE.W #0,").append(resultReg).append("\n");
        asm.append("    BRA    ").append(endLabel).append("\n");
        asm.append(trueLabel).append(":\n");
        asm.append("    MOVE.W #1,").append(resultReg).append("\n");
        asm.append(endLabel).append(":\n");
        
        return asm.toString();
    }
    
    /**
     * Obtiene o asigna un registro de datos para un temporal/variable
     */
    private String getRegister(String name) {
        if (tempToRegister.containsKey(name)) {
            return tempToRegister.get(name);
        }
        
        // Asigna nuevo registro
        int regNum = registerCounter % MAX_DATA_REGS;
        registerCounter++;
        String reg = "D" + regNum;
        tempToRegister.put(name, reg);
        return reg;
    }
    
    /**
     * Obtiene o asigna un registro de dirección para punteros
     */
    private String getRegisterAddr(String name) {
        if (tempToRegister.containsKey(name)) {
            return tempToRegister.get(name);
        }
        
        // Asigna registro de dirección
        int regNum = registerCounter % MAX_ADDR_REGS;
        registerCounter++;
        String reg = "A" + regNum;
        tempToRegister.put(name, reg);
        return reg;
    }
}