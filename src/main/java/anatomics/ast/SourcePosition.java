
package anatomics.ast;

import java.util.Objects;

import anatomics.lexer.Token;

/**
 * Representa uma posição no código-fonte.
 * As linhas e colunas começam em 1.
 */
public record SourcePosition(int line, int column) {

    public SourcePosition {

        if (line < 1) {
            throw new IllegalArgumentException(
                "A linha deve ser maior ou igual a 1."
            );
        }

        if (column < 1) {
            throw new IllegalArgumentException(
                "A coluna deve ser maior ou igual a 1."
            );
        }
    }

    /**
     * Cria uma posição a partir de um token.
     */
    public static SourcePosition from(Token token) {

        Objects.requireNonNull(token, "Token obrigatorio");

        return new SourcePosition(
            token.getLine(),
            token.getColumn()
        );
    }

    @Override
    public String toString() {

        return "Linha: " + line +
               " | Coluna: " + column;
    }
}