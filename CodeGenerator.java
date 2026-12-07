import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Gerador de codigo para a JVM.
 *
 * Percorre a arvore sintatica ja verificada pelo analisador semantico e
 * traduz o programa para o metodo main de uma classe Java com o nome do
 * programa. Cada variavel ocupa uma variavel local do metodo; int e char usam
 * instrucoes de inteiro e float usa instrucoes de float. Os valores logicos
 * das condicoes sao representados por 0 (falso) e 1 (verdadeiro).
 *
 * O resultado e gravado em dois arquivos no diretorio atual:
 * - NOME.class: bytecode da JVM, montado pelo proprio gerador;
 * - NOME.j: listagem do codigo objeto em formato de montagem (sintaxe do
 *   Jasmin), com comentarios que indicam a linha do programa-fonte.
 */
public class CodeGenerator {
    // Opcodes da JVM usados pelo gerador.
    private static final int ICONST_0 = 3, FCONST_0 = 11, BIPUSH = 16, SIPUSH = 17;
    private static final int LDC = 18, LDC_W = 19;
    private static final int ILOAD = 21, FLOAD = 23, ALOAD = 25, ALOAD_0 = 42;
    private static final int ISTORE = 54, FSTORE = 56, ASTORE = 58, DUP = 89;
    private static final int IADD = 96, FADD = 98, ISUB = 100, FSUB = 102;
    private static final int IMUL = 104, FMUL = 106, FDIV = 110, IREM = 112;
    private static final int INEG = 116, FNEG = 118, IAND = 126, IOR = 128, IXOR = 130;
    private static final int I2F = 134, FCMPL = 149, IFEQ = 153, IF_ICMPEQ = 159, GOTO = 167;
    private static final int RETURN = 177, GETSTATIC = 178, INVOKEVIRTUAL = 182;
    private static final int INVOKESPECIAL = 183, INVOKESTATIC = 184, NEW = 187;

    /** Operadores relacionais na ordem dos opcodes ifeq..ifle e if_icmpeq..if_icmple. */
    private static final String[] RELOPS = {"==", "!=", "<", ">=", ">", "<="};
    private static final String[] CONDITIONS = {"eq", "ne", "lt", "ge", "gt", "le"};

    private ConstantPool constantPool;
    private List<Instruction> instructions;
    private Map<String, Integer> variableSlots;
    private Map<String, String> variableTypes;
    private int scannerSlot;
    private int nextLabel;
    private int stackDepth;
    private int maxStack;
    private String className;

    /**
     * Gera o codigo objeto do programa e grava os arquivos .class e .j.
     *
     * @param program    raiz da arvore sintatica, com os tipos ja anotados
     * @param sourceFile caminho do programa-fonte, citado na listagem
     * @return nome da classe gerada (o nome do programa)
     * @throws IOException se nao for possivel gravar os arquivos
     */
    public String generateCode(TreeNode program, String sourceFile) throws IOException {
        constantPool = new ConstantPool();
        instructions = new ArrayList<>();
        variableSlots = new LinkedHashMap<>();
        variableTypes = new LinkedHashMap<>();
        nextLabel = 1;
        stackDepth = 0;
        maxStack = 0;

        // Program ::= program identifier DeclList begin StmtList end "."
        className = ((Word) program.getChild(1).getToken()).getLexeme();
        declareVariables(program.getChild(2));
        scannerSlot = variableSlots.size() + 1;

        generateInitialization();
        generateStmtList(program.getChild(4));
        emit(RETURN, "return", 0);

        String sourceName = new File(sourceFile).getName();
        writeListing(sourceName);
        writeClassFile(sourceName);
        return className;
    }

    /**
     * Atribui uma variavel local a cada variavel declarada, na ordem das
     * declaracoes. A variavel local 0 guarda o parametro args do main.
     *
     * DeclList ::= Decl ";" | DeclList Decl ";", com Decl ::= Type IdentList
     */
    private void declareVariables(TreeNode declList) {
        TreeNode decl;
        if (declList.getChildren().size() == 2) {
            decl = declList.getChild(0);
        } else {
            declareVariables(declList.getChild(0));
            decl = declList.getChild(1);
        }

        String type = decl.getChild(0).getChild(0).getSymbol();
        for (TreeNode identifier : collectIdentifiers(decl.getChild(1))) {
            String name = identifier.getToken().toString();
            variableSlots.put(name, variableSlots.size() + 1);
            variableTypes.put(name, type);
        }
    }

    /**
     * IdentList ::= identifier | IdentList "," identifier
     */
    private List<TreeNode> collectIdentifiers(TreeNode identList) {
        List<TreeNode> identifiers = new ArrayList<>();
        if (identList.getChildren().size() == 1) {
            identifiers.add(identList.getChild(0));
        } else {
            identifiers.addAll(collectIdentifiers(identList.getChild(0)));
            identifiers.add(identList.getChild(2));
        }
        return identifiers;
    }

    /**
     * Inicializa todas as variaveis com zero, como exige o verificador da JVM
     * antes de qualquer leitura, e cria o Scanner usado pelo comando read.
     */
    private void generateInitialization() {
        comment("inicializacao das variaveis");
        for (String name : variableSlots.keySet()) {
            if (variableTypes.get(name).equals(SemanticAnalyzer.FLOAT)) {
                emit(FCONST_0, "fconst_0", 1);
            } else {
                emit(ICONST_0, "iconst_0", 1);
            }
            store(name);
        }

        comment("Scanner para o comando read");
        emitU2(NEW, "new java/util/Scanner", constantPool.addClass("java/util/Scanner"), 1);
        emit(DUP, "dup", 1);
        emitU2(
                GETSTATIC,
                "getstatic java/lang/System/in Ljava/io/InputStream;",
                constantPool.addFieldref("java/lang/System", "in", "Ljava/io/InputStream;"),
                1);
        invoke(INVOKESPECIAL, "java/util/Scanner", "<init>", "(Ljava/io/InputStream;)V", -2);
        emitU1(ASTORE, "astore " + scannerSlot, scannerSlot, -1);
    }

    /**
     * StmtList ::= Stmt | StmtList ";" Stmt
     */
    private void generateStmtList(TreeNode node) {
        if (node.getChildren().size() == 1) {
            generateStmt(node.getChild(0));
        } else {
            generateStmtList(node.getChild(0));
            generateStmt(node.getChild(2));
        }
    }

    /**
     * Gera o codigo de um comando. Cada comando comeca e termina com a pilha
     * de operandos vazia.
     */
    private void generateStmt(TreeNode node) {
        TreeNode stmt = node.getChild(0);
        switch (stmt.getSymbol()) {
            case "AssignStmt":
                generateAssign(stmt);
                break;
            case "IfStmt":
                generateIf(stmt);
                break;
            case "WhileStmt":
                generateWhile(stmt);
                break;
            case "RepeatStmt":
                generateRepeat(stmt);
                break;
            case "ReadStmt":
                generateRead(stmt);
                break;
            case "WriteStmt":
                generateWrite(stmt);
                break;
            default:
                throw new IllegalStateException("Comando desconhecido: " + stmt.getSymbol());
        }
    }

    /**
     * AssignStmt ::= identifier "=" SimpleExpr
     */
    private void generateAssign(TreeNode stmt) {
        comment("linha " + stmt.getLine() + ": " + sourceText(stmt));
        String name = stmt.getChild(0).getToken().toString();
        String expressionType = generateExpression(stmt.getChild(2));
        convert(expressionType, variableTypes.get(name));
        store(name);
    }

    /**
     * IfStmt ::= if Condition then StmtList end
     *          | if Condition then StmtList else StmtList end
     *
     * A condicao deixa 0 ou 1 na pilha; ifeq desvia para o else (ou para o
     * fim) quando ela e falsa.
     */
    private void generateIf(TreeNode stmt) {
        TreeNode condition = stmt.getChild(1);
        comment("linha " + stmt.getLine() + ": if " + sourceText(condition) + " then");
        String elseLabel = newLabel();
        generateExpression(condition.getChild(0));
        emitBranch(IFEQ, "ifeq", elseLabel, -1);
        generateStmtList(stmt.getChild(3));

        if (stmt.getChildren().size() == 7) {
            String endLabel = newLabel();
            emitBranch(GOTO, "goto", endLabel, 0);
            comment("else");
            placeLabel(elseLabel);
            generateStmtList(stmt.getChild(5));
            placeLabel(endLabel);
        } else {
            placeLabel(elseLabel);
        }
    }

    /**
     * WhileStmt ::= StmtPrefix StmtList end, com StmtPrefix ::= while Condition do
     *
     * A condicao e testada no inicio de cada repeticao.
     */
    private void generateWhile(TreeNode stmt) {
        TreeNode condition = stmt.getChild(0).getChild(1);
        comment("linha " + stmt.getLine() + ": while " + sourceText(condition) + " do");
        String startLabel = newLabel();
        String endLabel = newLabel();
        placeLabel(startLabel);
        generateExpression(condition.getChild(0));
        emitBranch(IFEQ, "ifeq", endLabel, -1);
        generateStmtList(stmt.getChild(1));
        emitBranch(GOTO, "goto", startLabel, 0);
        placeLabel(endLabel);
    }

    /**
     * RepeatStmt ::= repeat StmtList StmtSuffix, com StmtSuffix ::= until Condition
     *
     * O corpo executa ao menos uma vez e volta ao inicio enquanto a condicao
     * for falsa.
     */
    private void generateRepeat(TreeNode stmt) {
        TreeNode condition = stmt.getChild(2).getChild(1);
        comment("linha " + stmt.getLine() + ": repeat");
        String startLabel = newLabel();
        placeLabel(startLabel);
        generateStmtList(stmt.getChild(1));
        comment("linha " + condition.getLine() + ": until " + sourceText(condition));
        generateExpression(condition.getChild(0));
        emitBranch(IFEQ, "ifeq", startLabel, -1);
    }

    /**
     * ReadStmt ::= read "(" identifier ")"
     *
     * Le a proxima palavra da entrada com Scanner.next() e a converte para o
     * tipo da variavel: Integer.parseInt, Float.parseFloat ou o primeiro
     * caractere, no caso de char.
     */
    private void generateRead(TreeNode stmt) {
        comment("linha " + stmt.getLine() + ": " + sourceText(stmt));
        String name = stmt.getChild(2).getToken().toString();
        String type = variableTypes.get(name);

        emitU1(ALOAD, "aload " + scannerSlot, scannerSlot, 1);
        invoke(INVOKEVIRTUAL, "java/util/Scanner", "next", "()Ljava/lang/String;", 0);
        if (type.equals(SemanticAnalyzer.INT)) {
            invoke(INVOKESTATIC, "java/lang/Integer", "parseInt", "(Ljava/lang/String;)I", 0);
        } else if (type.equals(SemanticAnalyzer.FLOAT)) {
            invoke(INVOKESTATIC, "java/lang/Float", "parseFloat", "(Ljava/lang/String;)F", 0);
        } else {
            emit(ICONST_0, "iconst_0", 1);
            invoke(INVOKEVIRTUAL, "java/lang/String", "charAt", "(I)C", -1);
        }
        store(name);
    }

    /**
     * WriteStmt ::= write "(" Writable ")", com Writable ::= SimpleExpr | literal
     *
     * Um literal e escrito com System.out.print, sem quebra de linha, para
     * servir de rotulo ao valor ou a leitura seguinte. Um valor e escrito com
     * System.out.println, usando o descritor do seu tipo.
     */
    private void generateWrite(TreeNode stmt) {
        comment("linha " + stmt.getLine() + ": " + sourceText(stmt));
        TreeNode writable = stmt.getChild(2);
        TreeNode content = writable.getChild(0);

        emitU2(
                GETSTATIC,
                "getstatic java/lang/System/out Ljava/io/PrintStream;",
                constantPool.addFieldref("java/lang/System", "out", "Ljava/io/PrintStream;"),
                1);

        String method = "println";
        String descriptor;
        if (content.getSymbol().equals("literal")) {
            String text = content.getToken().toString();
            loadConstant(constantPool.addString(text), "\"" + text.replace("\"", "\\\"") + "\"");
            method = "print";
            descriptor = "(Ljava/lang/String;)V";
        } else {
            String type = generateExpression(content);
            if (type.equals(SemanticAnalyzer.FLOAT)) {
                descriptor = "(F)V";
            } else if (type.equals(SemanticAnalyzer.CHAR)) {
                descriptor = "(C)V";
            } else {
                descriptor = "(I)V";
            }
        }
        invoke(INVOKEVIRTUAL, "java/io/PrintStream", method, descriptor, -2);
    }

    /**
     * Gera o codigo de uma expressao, deixando seu valor no topo da pilha.
     *
     * @param node no de expressao com o tipo anotado pelo analisador semantico
     * @return tipo do valor empilhado
     */
    private String generateExpression(TreeNode node) {
        switch (node.getSymbol()) {
            case "Expression":
            case "SimpleExpr":
            case "Term":
                if (node.getChildren().size() == 1) {
                    generateExpression(node.getChild(0));
                } else {
                    generateBinary(node);
                }
                break;
            case "FactorA":
                // FactorA ::= Factor | "!" Factor | "-" Factor
                if (node.getChildren().size() == 1) {
                    generateExpression(node.getChild(0));
                } else {
                    String operandType = generateExpression(node.getChild(1));
                    if (node.getChild(0).getSymbol().equals("!")) {
                        emit(ICONST_0 + 1, "iconst_1", 1);
                        emit(IXOR, "ixor", -1);
                    } else if (operandType.equals(SemanticAnalyzer.FLOAT)) {
                        emit(FNEG, "fneg", 0);
                    } else {
                        emit(INEG, "ineg", 0);
                    }
                }
                break;
            case "Factor":
                // Factor ::= identifier | Constant | "(" Expression ")"
                if (node.getChildren().size() == 3) {
                    generateExpression(node.getChild(1));
                } else if (node.getChild(0).getSymbol().equals("identifier")) {
                    load(node.getChild(0).getToken().toString());
                } else {
                    generateExpression(node.getChild(0));
                }
                break;
            case "Constant":
                generateConstant(node.getChild(0));
                break;
            default:
                throw new IllegalStateException("No de expressao desconhecido: " + node.getSymbol());
        }
        return node.getType();
    }

    /**
     * Gera uma operacao binaria. Os operandos sao convertidos para o tipo da
     * operacao antes de ser usados: int vira float quando o outro operando e
     * float e, na divisao, os dois viram float.
     */
    private void generateBinary(TreeNode node) {
        TreeNode left = node.getChild(0);
        TreeNode right = node.getChild(2);
        String operator = SemanticAnalyzer.getOperator(node.getChild(1));
        String operandType = getOperandType(operator, left.getType(), right.getType());

        convert(generateExpression(left), operandType);
        convert(generateExpression(right), operandType);

        boolean isFloat = operandType.equals(SemanticAnalyzer.FLOAT);
        switch (operator) {
            case "+":
                emit(isFloat ? FADD : IADD, isFloat ? "fadd" : "iadd", -1);
                break;
            case "-":
                emit(isFloat ? FSUB : ISUB, isFloat ? "fsub" : "isub", -1);
                break;
            case "*":
                emit(isFloat ? FMUL : IMUL, isFloat ? "fmul" : "imul", -1);
                break;
            case "/":
                emit(FDIV, "fdiv", -1);
                break;
            case "%":
                emit(IREM, "irem", -1);
                break;
            case "&&":
                emit(IAND, "iand", -1);
                break;
            case "||":
                emit(IOR, "ior", -1);
                break;
            default:
                generateComparison(operator, isFloat);
                break;
        }
    }

    /**
     * Define em que tipo a operacao e feita. Comparacoes entre char usam as
     * instrucoes de inteiro, e valores logicos sao inteiros 0 ou 1.
     */
    private String getOperandType(String operator, String leftType, String rightType) {
        if (operator.equals("/")) {
            return SemanticAnalyzer.FLOAT;
        }
        if (leftType.equals(SemanticAnalyzer.FLOAT) || rightType.equals(SemanticAnalyzer.FLOAT)) {
            return SemanticAnalyzer.FLOAT;
        }
        return SemanticAnalyzer.INT;
    }

    /**
     * Compara os dois valores do topo da pilha e deixa 1 se a relacao for
     * verdadeira e 0 caso contrario. Para float, fcmpl reduz a comparacao a
     * um inteiro (-1, 0 ou 1) testado contra zero.
     */
    private void generateComparison(String operator, boolean isFloat) {
        int index = 0;
        while (!RELOPS[index].equals(operator)) {
            index++;
        }

        String trueLabel = newLabel();
        String endLabel = newLabel();
        if (isFloat) {
            emit(FCMPL, "fcmpl", -1);
            emitBranch(IFEQ + index, "if" + CONDITIONS[index], trueLabel, -1);
        } else {
            emitBranch(IF_ICMPEQ + index, "if_icmp" + CONDITIONS[index], trueLabel, -2);
        }
        emit(ICONST_0, "iconst_0", 1);
        emitBranch(GOTO, "goto", endLabel, 0);
        // No rotulo verdadeiro a pilha ainda nao tem o 0 empilhado no caminho falso.
        stackDepth--;
        placeLabel(trueLabel);
        emit(ICONST_0 + 1, "iconst_1", 1);
        placeLabel(endLabel);
    }

    /**
     * Constant ::= integer_const | float_const | char_const
     */
    private void generateConstant(TreeNode constant) {
        Token token = constant.getToken();
        switch (constant.getSymbol()) {
            case "integer_const":
                pushInt((int) ((Num) token).floatValue);
                break;
            case "float_const":
                pushFloat((float) ((Num) token).floatValue);
                break;
            default:
                pushInt(token.toString().charAt(0));
                break;
        }
    }

    /** Empilha um inteiro com a instrucao mais curta que o representa. */
    private void pushInt(int value) {
        if (value >= -1 && value <= 5) {
            emit(ICONST_0 + value, value == -1 ? "iconst_m1" : "iconst_" + value, 1);
        } else if (value >= -128 && value <= 127) {
            emitU1(BIPUSH, "bipush " + value, value & 0xFF, 1);
        } else if (value >= -32768 && value <= 32767) {
            emitU2(SIPUSH, "sipush " + value, value & 0xFFFF, 1);
        } else {
            loadConstant(constantPool.addInteger(value), String.valueOf(value));
        }
    }

    /** Empilha um float; 0, 1 e 2 tem instrucoes proprias, os demais vem do pool. */
    private void pushFloat(float value) {
        if (value == 0.0f || value == 1.0f || value == 2.0f) {
            emit(FCONST_0 + (int) value, "fconst_" + (int) value, 1);
        } else {
            loadConstant(constantPool.addFloat(value), String.valueOf(value));
        }
    }

    /** Empilha uma constante do pool com ldc ou, se o indice for grande, ldc_w. */
    private void loadConstant(int index, String text) {
        if (index < 256) {
            emitU1(LDC, "ldc " + text, index, 1);
        } else {
            emitU2(LDC_W, "ldc_w " + text, index, 1);
        }
    }

    /** Converte o valor do topo da pilha de int (ou char) para float, se preciso. */
    private void convert(String fromType, String toType) {
        if (toType.equals(SemanticAnalyzer.FLOAT) && !fromType.equals(SemanticAnalyzer.FLOAT)) {
            emit(I2F, "i2f", 0);
        }
    }

    private void load(String name) {
        int slot = variableSlots.get(name);
        if (variableTypes.get(name).equals(SemanticAnalyzer.FLOAT)) {
            emitU1(FLOAD, "fload " + slot + "    ; " + name, slot, 1);
        } else {
            emitU1(ILOAD, "iload " + slot + "    ; " + name, slot, 1);
        }
    }

    private void store(String name) {
        int slot = variableSlots.get(name);
        if (variableTypes.get(name).equals(SemanticAnalyzer.FLOAT)) {
            emitU1(FSTORE, "fstore " + slot + "    ; " + name, slot, -1);
        } else {
            emitU1(ISTORE, "istore " + slot + "    ; " + name, slot, -1);
        }
    }

    private void invoke(int opcode, String owner, String name, String descriptor, int stackChange) {
        String mnemonic = opcode == INVOKESTATIC
                ? "invokestatic"
                : opcode == INVOKESPECIAL ? "invokespecial" : "invokevirtual";
        emitU2(
                opcode,
                mnemonic + " " + owner + "/" + name + descriptor,
                constantPool.addMethodref(owner, name, descriptor),
                stackChange);
    }

    private String newLabel() {
        return "L" + nextLabel++;
    }

    // Registro das instrucoes. A altura da pilha e acompanhada a cada emissao
    // para calcular o max_stack exigido pelo atributo Code.

    private void emit(int opcode, String text, int stackChange) {
        add(new Instruction(opcode, text, Instruction.NO_OPERAND, 0, null), stackChange);
    }

    private void emitU1(int opcode, String text, int operand, int stackChange) {
        add(new Instruction(opcode, text, Instruction.U1, operand, null), stackChange);
    }

    private void emitU2(int opcode, String text, int operand, int stackChange) {
        add(new Instruction(opcode, text, Instruction.U2, operand, null), stackChange);
    }

    private void emitBranch(int opcode, String mnemonic, String label, int stackChange) {
        add(new Instruction(opcode, mnemonic + " " + label, Instruction.BRANCH, 0, label), stackChange);
    }

    private void add(Instruction instruction, int stackChange) {
        instructions.add(instruction);
        stackDepth += stackChange;
        maxStack = Math.max(maxStack, stackDepth);
    }

    private void placeLabel(String label) {
        instructions.add(Instruction.label(label));
    }

    private void comment(String text) {
        instructions.add(Instruction.comment(text));
    }

    /**
     * Reconstroi o trecho do programa-fonte coberto por um no, para os
     * comentarios da listagem.
     */
    private String sourceText(TreeNode node) {
        List<String> parts = new ArrayList<>();
        collectSourceText(node, parts);

        StringBuilder text = new StringBuilder();
        for (int i = 0; i < parts.size(); i++) {
            String part = parts.get(i);
            boolean noSpace = i == 0
                    || parts.get(i - 1).equals("(")
                    || part.equals(")")
                    || part.equals(",");
            if (!noSpace) {
                text.append(' ');
            }
            text.append(part);
        }
        return text.toString();
    }

    private void collectSourceText(TreeNode node, List<String> parts) {
        if (node.getToken() == null) {
            for (TreeNode child : node.getChildren()) {
                collectSourceText(child, parts);
            }
            return;
        }

        Token token = node.getToken();
        switch (node.getSymbol()) {
            case "literal":
                parts.add("\"" + token + "\"");
                break;
            case "char_const":
                parts.add("'" + token + "'");
                break;
            case "integer_const":
                parts.add(String.valueOf((long) ((Num) token).floatValue));
                break;
            default:
                parts.add(token.toString());
                break;
        }
    }

    /**
     * Calcula o deslocamento de cada instrucao e de cada rotulo no metodo main.
     *
     * @return rotulos e seus deslocamentos
     */
    private Map<String, Integer> computeOffsets() {
        Map<String, Integer> labels = new LinkedHashMap<>();
        int offset = 0;
        for (Instruction instruction : instructions) {
            instruction.offset = offset;
            if (instruction.labelName != null) {
                labels.put(instruction.labelName, offset);
            }
            offset += instruction.size();
        }
        return labels;
    }

    /**
     * Grava a listagem do codigo objeto (arquivo .j).
     */
    private void writeListing(String sourceName) throws IOException {
        File file = new File(className + ".j");
        try (PrintWriter out = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8))) {
            out.println("; Codigo objeto gerado a partir de " + sourceName);
            out.println("; Classe da JVM: " + className + " (bytecode em " + className + ".class)");
            out.println(";");
            out.println("; Variaveis locais do metodo main:");
            out.println(";   0  args (String[])");
            for (Map.Entry<String, Integer> variable : variableSlots.entrySet()) {
                out.println(";   " + variable.getValue() + "  " + variable.getKey()
                        + " (" + variableTypes.get(variable.getKey()) + ")");
            }
            out.println(";   " + scannerSlot + "  Scanner do comando read");
            out.println();
            out.println(".class public " + className);
            out.println(".super java/lang/Object");
            out.println(".source " + sourceName);
            out.println();
            out.println(".method public <init>()V");
            out.println("    aload_0");
            out.println("    invokespecial java/lang/Object/<init>()V");
            out.println("    return");
            out.println(".end method");
            out.println();
            out.println(".method public static main([Ljava/lang/String;)V");
            out.println("    .limit stack " + maxStack);
            out.println("    .limit locals " + (scannerSlot + 1));
            for (Instruction instruction : instructions) {
                if (instruction.labelName != null) {
                    out.println(instruction.labelName + ":");
                } else if (instruction.commentText != null) {
                    out.println();
                    out.println("    ; " + instruction.commentText);
                } else {
                    out.println("    " + instruction.text);
                }
            }
            out.println(".end method");
        }
    }

    /**
     * Monta e grava o arquivo .class. A versao 49.0 do formato dispensa o
     * atributo StackMapTable; a JVM verifica o bytecode por inferencia de tipos.
     */
    private void writeClassFile(String sourceName) throws IOException {
        Map<String, Integer> labels = computeOffsets();

        int thisClass = constantPool.addClass(className);
        int superClass = constantPool.addClass("java/lang/Object");
        int objectInit = constantPool.addMethodref("java/lang/Object", "<init>", "()V");
        int codeName = constantPool.addUtf8("Code");
        int initName = constantPool.addUtf8("<init>");
        int initDescriptor = constantPool.addUtf8("()V");
        int mainName = constantPool.addUtf8("main");
        int mainDescriptor = constantPool.addUtf8("([Ljava/lang/String;)V");
        int sourceFileName = constantPool.addUtf8("SourceFile");
        int sourceNameIndex = constantPool.addUtf8(sourceName);

        byte[] mainCode = assemble(labels);

        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(className + ".class"))) {
            out.writeInt(0xCAFEBABE);
            out.writeShort(0);
            out.writeShort(49);
            constantPool.write(out);
            out.writeShort(0x0021); // ACC_PUBLIC | ACC_SUPER
            out.writeShort(thisClass);
            out.writeShort(superClass);
            out.writeShort(0); // interfaces
            out.writeShort(0); // campos
            out.writeShort(2); // metodos

            // Construtor padrao: aload_0; invokespecial Object.<init>; return
            byte[] initCode = {
                (byte) ALOAD_0, (byte) INVOKESPECIAL, (byte) (objectInit >> 8), (byte) objectInit, (byte) RETURN
            };
            writeMethod(out, 0x0001, initName, initDescriptor, codeName, 1, 1, initCode);
            writeMethod(out, 0x0009, mainName, mainDescriptor, codeName, maxStack, scannerSlot + 1, mainCode);

            out.writeShort(1); // atributos da classe
            out.writeShort(sourceFileName);
            out.writeInt(2);
            out.writeShort(sourceNameIndex);
        }
    }

    private void writeMethod(DataOutputStream out, int access, int name, int descriptor, int codeName,
            int stack, int locals, byte[] code) throws IOException {
        out.writeShort(access);
        out.writeShort(name);
        out.writeShort(descriptor);
        out.writeShort(1); // atributo Code
        out.writeShort(codeName);
        out.writeInt(12 + code.length);
        out.writeShort(stack);
        out.writeShort(locals);
        out.writeInt(code.length);
        out.write(code);
        out.writeShort(0); // tabela de excecoes
        out.writeShort(0); // atributos do Code
    }

    /**
     * Converte as instrucoes em bytes, resolvendo os desvios como
     * deslocamentos relativos de 16 bits.
     */
    private byte[] assemble(Map<String, Integer> labels) {
        List<Byte> bytes = new ArrayList<>();
        for (Instruction instruction : instructions) {
            if (instruction.size() == 0) {
                continue;
            }
            bytes.add((byte) instruction.opcode);
            switch (instruction.operandKind) {
                case Instruction.U1:
                    bytes.add((byte) instruction.operand);
                    break;
                case Instruction.U2:
                    bytes.add((byte) (instruction.operand >> 8));
                    bytes.add((byte) instruction.operand);
                    break;
                case Instruction.BRANCH:
                    int jump = labels.get(instruction.target) - instruction.offset;
                    bytes.add((byte) (jump >> 8));
                    bytes.add((byte) jump);
                    break;
                default:
                    break;
            }
        }

        byte[] code = new byte[bytes.size()];
        for (int i = 0; i < code.length; i++) {
            code[i] = bytes.get(i);
        }
        return code;
    }

    /**
     * Instrucao do metodo main, rotulo de desvio ou comentario da listagem.
     */
    private static class Instruction {
        private static final int NO_OPERAND = 0, U1 = 1, U2 = 2, BRANCH = 3;

        private int opcode;
        private String text;
        private int operandKind;
        private int operand;
        private String target;
        private String labelName;
        private String commentText;
        private int offset;

        private Instruction(int opcode, String text, int operandKind, int operand, String target) {
            this.opcode = opcode;
            this.text = text;
            this.operandKind = operandKind;
            this.operand = operand;
            this.target = target;
        }

        private static Instruction label(String name) {
            Instruction instruction = new Instruction(0, null, NO_OPERAND, 0, null);
            instruction.labelName = name;
            return instruction;
        }

        private static Instruction comment(String text) {
            Instruction instruction = new Instruction(0, null, NO_OPERAND, 0, null);
            instruction.commentText = text;
            return instruction;
        }

        /** Tamanho em bytes; rotulos e comentarios nao ocupam espaco. */
        private int size() {
            if (labelName != null || commentText != null) {
                return 0;
            }
            switch (operandKind) {
                case U1:
                    return 2;
                case U2:
                case BRANCH:
                    return 3;
                default:
                    return 1;
            }
        }
    }

    /**
     * Pool de constantes do arquivo .class. Cada constante e incluida uma
     * unica vez e identificada pelo seu indice.
     */
    private static class ConstantPool {
        private Map<String, Integer> indexes = new LinkedHashMap<>();
        private List<byte[]> entries = new ArrayList<>();

        private int add(String key, byte[] entry) {
            Integer index = indexes.get(key);
            if (index == null) {
                entries.add(entry);
                index = entries.size();
                indexes.put(key, index);
            }
            return index;
        }

        /** CONSTANT_Utf8, com a codificacao UTF-8 modificada da JVM. */
        private int addUtf8(String value) {
            List<Byte> bytes = new ArrayList<>();
            for (char c : value.toCharArray()) {
                if (c >= 0x01 && c <= 0x7F) {
                    bytes.add((byte) c);
                } else if (c <= 0x7FF) {
                    bytes.add((byte) (0xC0 | (c >> 6)));
                    bytes.add((byte) (0x80 | (c & 0x3F)));
                } else {
                    bytes.add((byte) (0xE0 | (c >> 12)));
                    bytes.add((byte) (0x80 | ((c >> 6) & 0x3F)));
                    bytes.add((byte) (0x80 | (c & 0x3F)));
                }
            }

            byte[] entry = new byte[3 + bytes.size()];
            entry[0] = 1;
            entry[1] = (byte) (bytes.size() >> 8);
            entry[2] = (byte) bytes.size();
            for (int i = 0; i < bytes.size(); i++) {
                entry[3 + i] = bytes.get(i);
            }
            return add("Utf8:" + value, entry);
        }

        private int addClass(String name) {
            return add("Class:" + name, u2Entry(7, addUtf8(name)));
        }

        private int addString(String value) {
            return add("String:" + value, u2Entry(8, addUtf8(value)));
        }

        private int addInteger(int value) {
            return add("Integer:" + value, u4Entry(3, value));
        }

        private int addFloat(float value) {
            return add("Float:" + Float.floatToIntBits(value), u4Entry(4, Float.floatToIntBits(value)));
        }

        private int addNameAndType(String name, String descriptor) {
            return add("NameAndType:" + name + descriptor,
                    u2u2Entry(12, addUtf8(name), addUtf8(descriptor)));
        }

        private int addFieldref(String owner, String name, String descriptor) {
            return add("Fieldref:" + owner + "." + name + descriptor,
                    u2u2Entry(9, addClass(owner), addNameAndType(name, descriptor)));
        }

        private int addMethodref(String owner, String name, String descriptor) {
            return add("Methodref:" + owner + "." + name + descriptor,
                    u2u2Entry(10, addClass(owner), addNameAndType(name, descriptor)));
        }

        private static byte[] u2Entry(int tag, int value) {
            return new byte[] {(byte) tag, (byte) (value >> 8), (byte) value};
        }

        private static byte[] u2u2Entry(int tag, int first, int second) {
            return new byte[] {
                (byte) tag, (byte) (first >> 8), (byte) first, (byte) (second >> 8), (byte) second
            };
        }

        private static byte[] u4Entry(int tag, int value) {
            return new byte[] {
                (byte) tag, (byte) (value >> 24), (byte) (value >> 16), (byte) (value >> 8), (byte) value
            };
        }

        private void write(DataOutputStream out) throws IOException {
            out.writeShort(entries.size() + 1);
            for (byte[] entry : entries) {
                out.write(entry);
            }
        }
    }
}
