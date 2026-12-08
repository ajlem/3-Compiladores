/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package compilador.sintactico;

import compilador.intermedio.TACGenerator;
import compilador.simbolos.SymbolTable;
import compilador.simbolos.Type;
import java.util.List;

/**
 *
 * @author User
 */
public class IfNode extends ASTNode {
    // Condición del if
    private ExprNode condition;//private CondNode condition;
    // Cuerpo del if (then)
    private List<ASTNode> thenBody;
    // Cuerpo del else (puede ser null)
    private List<ASTNode> elseBody;
    // Indica si hay rama else
    private boolean hasElse;

    /**
     * Constructor para if sin else.
     */
    //public IfNode(CondNode condition, List<ASTNode> thenBody, int line) {
    public IfNode(ExprNode condition, List<ASTNode> thenBody, int line) {
        super(line);
        this.condition = condition;
        this.thenBody = thenBody;
        this.elseBody = null;
        this.hasElse = false;
    }

    /**
     * Constructor para if con else.
     */
    //public IfNode(CondNode condition, List<ASTNode> thenBody, List<ASTNode> elseBody, int line) {
    public IfNode(ExprNode condition, List<ASTNode> thenBody, List<ASTNode> elseBody, int line) {
        super(line);
        this.condition = condition;
        this.thenBody = thenBody;
        this.elseBody = elseBody;
        this.hasElse = true;
    }

    // GETTERS variopintos
    //public CondNode getCondition() { return condition; }
    public ExprNode getCondition() { return condition; }
    public List<ASTNode> getThenBody() { return thenBody; }
    public List<ASTNode> getElseBody() { return elseBody; }
    public boolean hasElse() { return hasElse; }

    @Override
    public void analyze(SymbolTable symTable) throws SemanticException {
        // Analizar condición
        condition.analyzeSafe(symTable);

        // Comprobar que la condición es de tipo booleano
        if (condition.getType() != Type.BOOL && condition.getType() != Type.ERROR) {
            throw new SemanticException("La condición del if debe ser de tipo booleano", line);
        }

        // Analizar rama then en nuevo ámbito
        symTable.enterScope();
        for (ASTNode stmt : thenBody) {
            stmt.analyzeSafe(symTable);
        }
        symTable.exitScope();

        // Analizar rama else si existe
        if (hasElse) {
            symTable.enterScope();
            for (ASTNode stmt : elseBody) {
                stmt.analyzeSafe(symTable);
            }
            symTable.exitScope();
        }
    }

    @Override
    public String generateTAC(TACGenerator tacGen) {
        String elseLabel = tacGen.newLabel();
        String endLabel = tacGen.newLabel();

        StringBuilder tac = new StringBuilder();

        // Evaluar condición
        tac.append(condition.generateTAC(tacGen));
        String condTemp = tacGen.getLastTemp();

        // Salto a else si la condición es falsa
        tac.append("ifFalse ").append(condTemp).append(" goto ").append(elseLabel).append("\n");

        // Rama then
        for (ASTNode stmt : thenBody) {
            tac.append(stmt.generateTAC(tacGen));
        }

        // Si hay else, saltar al final
        if (hasElse) {
            tac.append("goto ").append(endLabel).append("\n");
        }

        // Etiqueta else
        tac.append(elseLabel).append(":\n");

        // Rama else (si existe)
        if (hasElse) {
            for (ASTNode stmt : elseBody) {
                tac.append(stmt.generateTAC(tacGen));
            }
            tac.append(endLabel).append(":\n");
        }

        return tac.toString();
    }
}
