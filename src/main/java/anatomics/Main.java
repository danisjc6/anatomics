package anatomics;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import anatomics.lexer.Lexer;
import anatomics.lexer.LexicalException;
import anatomics.lexer.Token;
import anatomics.lexer.TokenType;
import anatomics.parser.Parser;
import anatomics.parser.SyntaxException;

public class Main {

    public static void main(String[] args) {

        System.out.println("====================================");
        System.out.println("        COMPILADOR ANATOMICS");
        System.out.println("             Versao 1.0");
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

            parser.parse();

            System.out.println(
                "Analise sintatica concluida com sucesso!"
            );

            // ========================================
            // RESULTADO FINAL
            // ========================================

            System.out.println("\n====================================");
            System.out.println("RESULTADO: PROGRAMA VALIDO");
            System.out.println(
                "Nenhum erro lexico ou sintatico encontrado."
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
