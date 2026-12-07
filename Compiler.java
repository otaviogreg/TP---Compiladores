import java.io.FileNotFoundException;
import java.io.IOException;

/**
 * Ponto de entrada e coordenador do processo de compilacao.
 *
 * Recebe o arquivo-fonte, instancia os analisadores e encaminha o lexer ao
 * analisador sintatico. A arvore sintatica produzida pelo parser e verificada
 * pelo analisador semantico e, em seguida, traduzida pelo gerador de codigo
 * para uma classe da JVM.
 */
public class Compiler {
    private String sourceFile;
    private LexicalAnalyzer lexicalAnalyzer;
    private SyntacticAnalyzer syntacticAnalyzer;
    private SemanticAnalyzer semanticAnalyzer;
    private CodeGenerator codeGenerator;
    private String generatedClass;

    /**
     * Cria os analisadores e o gerador de codigo usados para compilar o arquivo informado.
     *
     * @param sourceFile caminho do programa-fonte
     * @throws FileNotFoundException se o arquivo nao puder ser encontrado
     */
    public Compiler(String sourceFile) throws FileNotFoundException {
        this.sourceFile = sourceFile;
        lexicalAnalyzer = new LexicalAnalyzer(sourceFile);
        syntacticAnalyzer = new SyntacticAnalyzer();
        semanticAnalyzer = new SemanticAnalyzer();
        codeGenerator = new CodeGenerator();
    }

    /**
     * Executa a analise sintatica; o parser solicita tokens ao lexer sob demanda.
     * O arquivo-fonte e fechado ao final, inclusive quando ocorre um erro.
     * Depois, executa a analise semantica sobre a arvore sintatica e gera o
     * codigo objeto.
     *
     * @throws IOException se ocorrer um erro de leitura, ao fechar o arquivo ou
     *                     ao gravar o codigo objeto
     * @throws LexicalException se o lexer encontrar um erro
     * @throws SyntacticException se o parser encontrar um erro
     * @throws SemanticException se o analisador semantico encontrar um erro
     */
    public void compile() throws IOException, LexicalException, SyntacticException, SemanticException {
        try (LexicalAnalyzer lexer = lexicalAnalyzer) {
            syntacticAnalyzer.runSyntacticAnalysis(lexer);
        }

        TreeNode syntaxTree = syntacticAnalyzer.getSyntaxTree();
        semanticAnalyzer.runSemanticAnalysis(syntaxTree);
        generatedClass = codeGenerator.generateCode(syntaxTree, sourceFile);
    }

    /**
     * Valida os argumentos, executa a compilacao e apresenta o primeiro erro
     * encontrado ou uma mensagem de sucesso com os arquivos gerados.
     *
     * @param args deve conter o caminho de um arquivo-fonte
     */
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Uso: java Compiler <arquivo-fonte>");
            System.exit(1);
        }

        try {
            Compiler compiler = new Compiler(args[0]);
            compiler.compile();
            System.out.println("Compilacao concluida com sucesso.");
            System.out.println("Codigo objeto gerado: " + compiler.generatedClass + ".class (listagem em "
                    + compiler.generatedClass + ".j)");
        } catch (FileNotFoundException e) {
            System.err.println("Arquivo nao encontrado. Erro: " + e.getMessage());
            System.exit(1);
        } catch (LexicalException e) {
            System.err.println("Erro lexico na linha " + e.getLine() + ": " + e.getMessage());
            System.exit(1);
        } catch (SyntacticException e) {
            System.err.println("Erro sintatico na linha " + e.getLine() + ": " + e.getMessage());
            System.exit(1);
        } catch (SemanticException e) {
            System.err.println("Erro semantico na linha " + e.getLine() + ": " + e.getMessage());
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Erro de leitura ou escrita de arquivo. Erro: " + e.getMessage());
            System.exit(1);
        }
    }
}
