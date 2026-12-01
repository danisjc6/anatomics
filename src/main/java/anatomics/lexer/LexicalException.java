
package anatomics.lexer;

public class LexicalException extends RuntimeException {

    private final int line;
    private final int column;

    public LexicalException(String message,
                            int line, int column) {

        super(String.format(
            "Erro lexico na linha %d, coluna %d: %s",
            line, column, message
        ));

        this.line = line;
        this.column = column;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }
}
