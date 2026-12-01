
package anatomics.parser;

import anatomics.lexer.Token;

public class SyntaxException extends RuntimeException {

    private final Token token;

    public SyntaxException(String message, Token token) {

        super(String.format(
            "Erro sintatico na linha %d, coluna %d: %s",
            token.getLine(),
            token.getColumn(),
            message
        ));

        this.token = token;
    }

    public Token getToken() {
        return token;
    }

    public int getLine() {
        return token.getLine();
    }

    public int getColumn() {
        return token.getColumn();
    }
}
