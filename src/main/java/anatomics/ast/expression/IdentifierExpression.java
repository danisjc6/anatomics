
package anatomics.ast.expression;

import java.util.Objects;

import anatomics.ast.SourcePosition;

/**
 * Representa a utilização de um identificador
 * em uma expressão.
 */
public record IdentifierExpression(
    String name,
    SourcePosition position
) implements Expression {

    public IdentifierExpression {
        Objects.requireNonNull(name, "Nome obrigatorio");
        Objects.requireNonNull(position, "Posicao obrigatoria");

        if (name.isBlank()) {
            throw new IllegalArgumentException(
                "Identificador vazio"
            );
        }
    }
}
