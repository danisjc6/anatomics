
package anatomics;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import anatomics.lexer.Lexer;
import anatomics.lexer.LexicalException;
import anatomics.lexer.Token;

public class Main {

    public static void main(String[] args) {

        System.out.println("====================================");
        System.out.println("        COMPILADOR ANATOMICS");
        System.out.println("====================================");

        if (args.length != 1) {

            System.out.println(
                "Uso: java -jar anatomics.jar arquivo.anat"
            );

            return;
        }

        try {

            Path path = Path.of(args[0]);

            String source = Files.readString(path);

            System.out.println("\nArquivo: " + path);
            System.out.println("\n[1] ANALISE LEXICA\n");

            Lexer lexer = new Lexer(source);

            List<Token> tokens = lexer.tokenize();

            for (Token token : tokens) {
                System.out.println(token);
            }

            System.out.println("\nTotal de tokens: " +
                tokens.size());

            System.out.println(
                "Analise lexica concluida com sucesso!"
            );

        } catch (LexicalException e) {

            System.err.println(e.getMessage());
            System.exit(1);

        } catch (IOException e) {

            System.err.println(
                "Erro ao ler arquivo: " + e.getMessage()
            );

            System.exit(1);
        }
    }
}
