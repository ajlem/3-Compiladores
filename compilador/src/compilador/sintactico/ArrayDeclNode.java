package compilador.sintactico;
import compilador.intermedio.TACGenerator;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;
import compilador.simbolos.VarSymbol;

import java.util.List;

public class ArrayDeclNode extends ASTNode {
    // Tipo de los elementos del array
    private Type elemType;
    // Nombre del array
    private String arrayName;
    // Lista de expresiones para inicialización estática
    private List<ExprNode> initList;
    // Tamaño del array
    private int size;
    // Indica si la declaración es dinámica
    private boolean isDynamic;

    /**
     * Constructor para inicialización estática de arrays.
     * @param elemType Tipo de los elementos
     * @param arrayName Nombre del array
     * @param initList Lista de expresiones de inicialización
     * @param line Línea del código fuente
     */
    public ArrayDeclNode(Type elemType, String arrayName, List<ExprNode> initList, int line) {
        super(line);
        this.elemType = elemType;
        this.arrayName = arrayName;
        this.initList = initList;
        this.size = initList.size();
        this.isDynamic = false;
    }

    /**
     * Constructor para declaración dinámica de arrays.
     * @param elemType Tipo de los elementos
     * @param arrayName Nombre del array
     * @param size Tamaño del array
     * @param line Línea del código fuente
     */
    public ArrayDeclNode(Type elemType, String arrayName, int size, int line) {
        super(line);
        this.elemType = elemType;
        this.arrayName = arrayName;
        this.size = size;
        this.isDynamic = true;
    }

    // GETTERS
    public String getArrayName() { return arrayName; }
    public Type getElemType() { return elemType; }
    public int getSize() { return size; }
    public boolean isDynamic() { return isDynamic; }
    public List<ExprNode> getInitList() { return initList; }

    @Override
    public void analyze(SymbolTable symTable) throws SemanticException {
        // Comprobar que el array no esté ya declarado en el ámbito actual
        if (symTable.lookupCurrentScope(arrayName) != null) {
            throw new SemanticException("El array '" + arrayName + "' ya está declarado", line);
        }

        // Si es inicialización estática, analizar cada elemento
        if (!isDynamic) {
            for (ExprNode expr : initList) {
                expr.analyzeSafe(symTable);
                // Comprobar que el tipo de cada elemento coincide con el tipo del array
                if (expr.getType() != Type.ERROR && expr.getType() != elemType) {
                    throw new SemanticException("Tipo incompatible en la inicialización del array", line);
                }
            }
        }

        // A la tabla de símbolos
        VarSymbol symbol = new VarSymbol(arrayName, elemType, size);
        symTable.insert(arrayName, symbol);
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        // Reservar memoria para el array
        StringBuilder tac = new StringBuilder();
        int totalSize = size * elemType.getSize();
        tac.append(arrayName).append(" = ALLOC ").append(totalSize).append("\n");

        // Si es inicialización estática, asignar los valores
        if (!isDynamic) {
            for (int i = 0; i < initList.size(); i++) {
                String exprCode = initList.get(i).generateTAC(tacGen);
                String temp = tacGen.newTemp();
                tac.append(exprCode);
                tac.append(temp).append(" = ").append(arrayName).append(" + ").append(i * elemType.getSize()).append("\n");
                tac.append("*").append(temp).append(" = ").append(tacGen.getLastTemp()).append("\n");
            }
        }
        return tac.toString();
    }
}