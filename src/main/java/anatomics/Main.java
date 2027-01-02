package anatomics;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import anatomics.ast.AstPrinter;
import anatomics.ast.Program;
import anatomics.lexer.Lexer;
import anatomics.lexer.LexicalException;
import anatomics.lexer.Token;
import anatomics.lexer.TokenType;
import anatomics.parser.Parser;
import anatomics.parser.SyntaxException;
import anatomics.symbol.Symbol;
import anatomics.symbol.SymbolTablePrinter;

public class Main {

    public static void main(String[] args) {

        System.out.println("====================================");
        System.out.println("        COMPILADOR ANATOMICS");
        System.out.println("             Versao 1.2.0");
        System.out.println("====================================");

        if (args.length != 1) {

            System.out.println(
                "Uso: java -jar anatomics.jar arquivo.anat"
            );

            System.exit(1);
            return;
        }

        try {

            Path path = Path.of(args[0]);
            String source = Files.readString(path);

            System.out.println("\nArquivo: " + path);

            // ========================================
            // ANALISE LEXICA
            // ========================================

            System.out.println("\n[1] ANALISE LEXICA\n");

            Lexer lexer = new Lexer(source);

            List<Token> tokens = lexer.tokenize();

            for (Token token : tokens) {
                System.out.println(token);
            }

            long totalTokens = tokens.stream()
                .filter(t -> t.getType() != TokenType.EOF)
                .count();

            System.out.println(
                "\nTotal de tokens: " + totalTokens
            );

            System.out.println(
                "Analise lexica concluida com sucesso!"
            );

            // ========================================
            // ANALISE SINTATICA
            // ========================================

            System.out.println("\n[2] ANALISE SINTATICA\n");

            Parser parser = new Parser(tokens);

            Program program = parser.parse();

            System.out.println(
                "Analise sintatica concluida com sucesso!"
            );


            // ========================================
            // TABELA DE SIMBOLOS
            // ========================================

            System.out.println(
                "\n[3] CONSTRUCAO DA TABELA DE SIMBOLOS"
            );

            SymbolTablePrinter.print(
                parser.getSymbolTable()
            );

            if (!parser.getDuplicateDeclarations().isEmpty()) {

                System.out.println(
                    "\nDeclaracoes duplicadas detectadas:"
                );

                for (Symbol symbol :
                        parser.getDuplicateDeclarations()) {

                    System.out.printf(
                        "  '%s' - linha %d, coluna %d%n",
                        symbol.getName(),
                        symbol.getLine(),
                        symbol.getColumn()
                    );
                }

                System.out.println(
                    "Essas ocorrencias serao tratadas " +
                    "na analise semantica."
                );
            }

            System.out.println(
                "\nTabela de simbolos construida!"
            );

            System.out.println(
                "\n[4] ARVORE SINTATICA ABSTRATA (AST)\n"
            );

            AstPrinter.print(program);

            System.out.println(
                "\nArvore sintatica abstrata construida com sucesso!"
            );

            // ========================================
            // RESULTADO FINAL
            // ========================================

            System.out.println("\n====================================");
            System.out.println(
                "RESULTADO: PROGRAMA SINTATICAMENTE VALIDO"
            );
            System.out.println(
                "Nenhum erro lexico ou sintatico encontrado."
            );
            System.out.println(
                "Analise semantica ainda nao implementada."
            );
            System.out.println("====================================");

        } catch (LexicalException e) {

            System.err.println("\n" + e.getMessage());
            System.err.println("RESULTADO: PROGRAMA INVALIDO");

            System.exit(1);

        } catch (SyntaxException e) {

            System.err.println("\n" + e.getMessage());
            System.err.println("RESULTADO: PROGRAMA INVALIDO");

            System.exit(1);

        } catch (IOException e) {

            System.err.println(
                "Erro ao ler arquivo: " + e.getMessage()
            );

            System.exit(1);
        }
    }
}
