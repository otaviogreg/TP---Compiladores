/**
 * Erro semantico associado a linha em que foi detectado.
 */
class SemanticException extends Exception {
    private int line;

    /**
     * Cria um erro semantico com sua linha e mensagem.
     *
     * @param line    linha em que o erro foi detectado
     * @param message descricao do erro
     */
    public SemanticException(int line, String message) {
        super(message);
        this.line = line;
    }

    public int getLine() {
        return line;
    }
}

/**
 * Analisador semantico.
 *
 * Percorre a arvore sintatica na ordem do programa-fonte. Nas declaracoes,
 * registra o tipo de cada variavel na Tabela de Simbolos; nos comandos,
 * verifica se as variaveis foram declaradas e se os tipos das expressoes sao
 * compativeis. O tipo calculado para cada expressao fica anotado no proprio
 * no da arvore e e usado depois pelo gerador de codigo.
 */
public class SemanticAnalyzer {
    public static final String INT = "int";
    public static final String FLOAT = "float";
    public static final String CHAR = "char";
    /** Tipo das comparacoes e das operacoes logicas; nao pode ser declarado. */
    public static final String BOOLEAN = "logico";
    /** Marca, na Tabela de Simbolos, o identificador que da nome ao programa. */
    public static final String PROGRAM = "programa";

    /**
     * Executa a analise semantica a partir da raiz da arvore.
     *
     * Program ::= program identifier DeclList begin StmtList end "."
     *
     * @param program raiz da arvore sintatica
     * @throws SemanticException no primeiro erro semantico encontrado
     */
    public void runSemanticAnalysis(TreeNode program) throws SemanticException {
        Word programName = (Word) program.getChild(1).getToken();
        programName.setType(PROGRAM);
        checkDeclList(program.getChild(2));
        checkStmtList(program.getChild(4));
    }

    /**
     * DeclList ::= Decl ";" | DeclList Decl ";"
     */
    private void checkDeclList(TreeNode node) throws SemanticException {
        if (node.getChildren().size() == 2) {
            checkDecl(node.getChild(0));
        } else {
            checkDeclList(node.getChild(0));
            checkDecl(node.getChild(1));
        }
    }

    /**
     * Decl ::= Type IdentList, com Type ::= int | float | char
     */
    private void checkDecl(TreeNode node) throws SemanticException {
        String type = node.getChild(0).getChild(0).getSymbol();
        declareIdentList(node.getChild(1), type);
    }

    /**
     * IdentList ::= identifier | IdentList "," identifier
     *
     * Registra o tipo de cada identificador. Um identificador que ja tem tipo
     * foi declarado antes, ou e o nome do programa.
     */
    private void declareIdentList(TreeNode node, String type) throws SemanticException {
        TreeNode identifier;
        if (node.getChildren().size() == 1) {
            identifier = node.getChild(0);
        } else {
            declareIdentList(node.getChild(0), type);
            identifier = node.getChild(2);
        }

        Word word = (Word) identifier.getToken();
        if (word.getType() != null) {
            throw new SemanticException(
                    identifier.getLine(),
                    "identificador '" + word.getLexeme() + "' ja declarado");
        }
        word.setType(type);
    }

    /**
     * StmtList ::= Stmt | StmtList ";" Stmt
     */
    private void checkStmtList(TreeNode node) throws SemanticException {
        if (node.getChildren().size() == 1) {
            checkStmt(node.getChild(0));
        } else {
            checkStmtList(node.getChild(0));
            checkStmt(node.getChild(2));
        }
    }

    /**
     * Stmt ::= AssignStmt | IfStmt | WhileStmt | RepeatStmt | ReadStmt | WriteStmt
     */
    private void checkStmt(TreeNode node) throws SemanticException {
        TreeNode stmt = node.getChild(0);
        switch (stmt.getSymbol()) {
            case "AssignStmt":
                checkAssign(stmt);
                break;
            case "IfStmt":
                // if Condition then StmtList end | if Condition then StmtList else StmtList end
                checkCondition(stmt.getChild(1));
                checkStmtList(stmt.getChild(3));
                if (stmt.getChildren().size() == 7) {
                    checkStmtList(stmt.getChild(5));
                }
                break;
            case "WhileStmt":
                // StmtPrefix StmtList end, com StmtPrefix ::= while Condition do
                checkCondition(stmt.getChild(0).getChild(1));
                checkStmtList(stmt.getChild(1));
                break;
            case "RepeatStmt":
                // repeat StmtList StmtSuffix, com StmtSuffix ::= until Condition
                checkStmtList(stmt.getChild(1));
                checkCondition(stmt.getChild(2).getChild(1));
                break;
            case "ReadStmt":
                // read "(" identifier ")"
                checkVariable(stmt.getChild(2));
                break;
            case "WriteStmt":
                checkWrite(stmt);
                break;
            default:
                throw new IllegalStateException("Comando desconhecido: " + stmt.getSymbol());
        }
    }

    /**
     * AssignStmt ::= identifier "=" SimpleExpr
     *
     * Os tipos devem ser iguais. A unica conversao permitida e de int para
     * float; o inverso, e qualquer outra combinacao, e incompativel.
     */
    private void checkAssign(TreeNode node) throws SemanticException {
        TreeNode identifier = node.getChild(0);
        String variableType = checkVariable(identifier);
        String expressionType = checkExpression(node.getChild(2));

        if (!isAssignable(variableType, expressionType)) {
            throw new SemanticException(
                    identifier.getLine(),
                    "tipos incompativeis na atribuicao: '" + identifier.getToken()
                            + "' e do tipo " + variableType
                            + " e a expressao e do tipo " + expressionType);
        }
    }

    /**
     * Condition ::= Expression
     *
     * A condicao de if, while e repeat deve ser uma expressao logica, isto e,
     * uma comparacao ou uma combinacao de comparacoes.
     */
    private void checkCondition(TreeNode node) throws SemanticException {
        String type = checkExpression(node.getChild(0));
        node.setType(type);
        if (!type.equals(BOOLEAN)) {
            throw new SemanticException(
                    node.getLine(),
                    "a condicao deve ser uma expressao logica, mas e do tipo " + type);
        }
    }

    /**
     * WriteStmt ::= write "(" Writable ")", com Writable ::= SimpleExpr | literal
     *
     * Um literal pode ser escrito diretamente; uma expressao deve ser int,
     * float ou char.
     */
    private void checkWrite(TreeNode node) throws SemanticException {
        TreeNode writable = node.getChild(2);
        TreeNode content = writable.getChild(0);
        if (content.getSymbol().equals("literal")) {
            writable.setType("literal");
            return;
        }

        String type = checkExpression(content);
        writable.setType(type);
        if (type.equals(BOOLEAN)) {
            throw new SemanticException(
                    writable.getLine(),
                    "write nao aceita expressao logica");
        }
    }

    /**
     * Verifica o uso de um identificador como variavel.
     *
     * @param identifier folha com o identificador
     * @return tipo da variavel registrado na Tabela de Simbolos
     * @throws SemanticException se a variavel nao foi declarada ou se o
     *                           identificador e o nome do programa
     */
    private String checkVariable(TreeNode identifier) throws SemanticException {
        Word word = (Word) identifier.getToken();
        String type = word.getType();
        if (type == null) {
            throw new SemanticException(
                    identifier.getLine(),
                    "identificador '" + word.getLexeme() + "' nao declarado");
        }
        if (type.equals(PROGRAM)) {
            throw new SemanticException(
                    identifier.getLine(),
                    "'" + word.getLexeme() + "' e o nome do programa e nao pode ser usado como variavel");
        }
        identifier.setType(type);
        return type;
    }

    /**
     * Calcula e anota o tipo de uma expressao.
     *
     * Expression ::= SimpleExpr | SimpleExpr Relop SimpleExpr
     * SimpleExpr ::= Term | SimpleExpr Addop Term
     * Term       ::= FactorA | Term Mulop FactorA
     * FactorA    ::= Factor | "!" Factor | "-" Factor
     * Factor     ::= identifier | Constant | "(" Expression ")"
     *
     * Os operandos sao avaliados da esquerda para a direita, de modo que o
     * primeiro erro reportado e o primeiro na ordem do programa-fonte.
     *
     * @param node no de expressao
     * @return tipo da expressao
     * @throws SemanticException se algum operador receber tipos incompativeis
     */
    private String checkExpression(TreeNode node) throws SemanticException {
        String type;
        switch (node.getSymbol()) {
            case "Expression":
            case "SimpleExpr":
            case "Term":
                if (node.getChildren().size() == 1) {
                    type = checkExpression(node.getChild(0));
                } else {
                    String leftType = checkExpression(node.getChild(0));
                    String rightType = checkExpression(node.getChild(2));
                    type = checkBinaryOperator(node.getChild(1), leftType, rightType);
                }
                break;
            case "FactorA":
                if (node.getChildren().size() == 1) {
                    type = checkExpression(node.getChild(0));
                } else {
                    String operandType = checkExpression(node.getChild(1));
                    type = checkUnaryOperator(node.getChild(0), operandType);
                }
                break;
            case "Factor":
                if (node.getChildren().size() == 3) {
                    type = checkExpression(node.getChild(1));
                } else if (node.getChild(0).getSymbol().equals("identifier")) {
                    type = checkVariable(node.getChild(0));
                } else {
                    type = checkExpression(node.getChild(0));
                }
                break;
            case "Constant":
                type = getConstantType(node.getChild(0));
                break;
            default:
                throw new IllegalStateException("No de expressao desconhecido: " + node.getSymbol());
        }

        node.setType(type);
        return type;
    }

    /**
     * Aplica as regras de tipo dos operadores binarios.
     *
     * - "+", "-", "*": operandos numericos; resultado int se ambos forem int,
     *   e float caso contrario.
     * - "/": operandos numericos; o resultado e sempre float.
     * - "%": operandos int; resultado int.
     * - "&&", "||": operandos logicos; resultado logico.
     * - relacionais: dois numericos ou dois char; resultado logico.
     *
     * @param operatorNode no Relop, Addop ou Mulop
     * @param leftType     tipo do operando esquerdo
     * @param rightType    tipo do operando direito
     * @return tipo do resultado
     * @throws SemanticException se os operandos forem incompativeis com o operador
     */
    private String checkBinaryOperator(TreeNode operatorNode, String leftType, String rightType)
            throws SemanticException {
        String operator = getOperator(operatorNode);
        String operands = " (recebeu " + leftType + " e " + rightType + ")";

        switch (operator) {
            case "+":
            case "-":
            case "*":
                if (!isNumeric(leftType) || !isNumeric(rightType)) {
                    throw operatorError(operatorNode, operator, "operandos numericos" + operands);
                }
                return leftType.equals(INT) && rightType.equals(INT) ? INT : FLOAT;
            case "/":
                if (!isNumeric(leftType) || !isNumeric(rightType)) {
                    throw operatorError(operatorNode, operator, "operandos numericos" + operands);
                }
                return FLOAT;
            case "%":
                if (!leftType.equals(INT) || !rightType.equals(INT)) {
                    throw operatorError(operatorNode, operator, "operandos int" + operands);
                }
                return INT;
            case "&&":
            case "||":
                if (!leftType.equals(BOOLEAN) || !rightType.equals(BOOLEAN)) {
                    throw operatorError(operatorNode, operator, "operandos logicos" + operands);
                }
                return BOOLEAN;
            default:
                boolean numbers = isNumeric(leftType) && isNumeric(rightType);
                boolean characters = leftType.equals(CHAR) && rightType.equals(CHAR);
                if (!numbers && !characters) {
                    throw operatorError(
                            operatorNode,
                            operator,
                            "dois operandos numericos ou dois char" + operands);
                }
                return BOOLEAN;
        }
    }

    /**
     * Aplica as regras de tipo dos operadores unarios: "!" exige operando
     * logico e "-" exige operando numerico. O tipo do operando e mantido.
     */
    private String checkUnaryOperator(TreeNode operatorNode, String operandType)
            throws SemanticException {
        String operator = operatorNode.getSymbol();
        if (operator.equals("!") && !operandType.equals(BOOLEAN)) {
            throw operatorError(operatorNode, operator, "operando logico (recebeu " + operandType + ")");
        }
        if (operator.equals("-") && !isNumeric(operandType)) {
            throw operatorError(operatorNode, operator, "operando numerico (recebeu " + operandType + ")");
        }
        return operandType;
    }

    private SemanticException operatorError(TreeNode operatorNode, String operator, String requirement) {
        return new SemanticException(
                operatorNode.getLine(),
                "operador '" + operator + "' exige " + requirement);
    }

    /**
     * Retorna o simbolo do operador guardado em um no Relop, Addop ou Mulop.
     */
    public static String getOperator(TreeNode operatorNode) {
        return operatorNode.getChild(0).getSymbol();
    }

    /**
     * Constant ::= integer_const | float_const | char_const
     */
    private String getConstantType(TreeNode constant) {
        switch (constant.getSymbol()) {
            case "integer_const":
                return INT;
            case "float_const":
                return FLOAT;
            default:
                return CHAR;
        }
    }

    private boolean isNumeric(String type) {
        return type.equals(INT) || type.equals(FLOAT);
    }

    /**
     * Verifica se um valor do tipo da expressao pode ser atribuido a uma
     * variavel: tipos iguais, ou int atribuido a float.
     */
    public static boolean isAssignable(String variableType, String expressionType) {
        return variableType.equals(expressionType)
                || (variableType.equals(FLOAT) && expressionType.equals(INT));
    }
}
