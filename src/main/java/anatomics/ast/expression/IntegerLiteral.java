
package anatomics.ast.expression;

import java.util.Objects;

import anatomics.ast.SourcePosition;

/**
 * Representa um literal inteiro do tipo osso.
 */
public record IntegerLiteral(
    String value,
    SourcePosition position
) implements Expression {

    public IntegerLiteral {
        Objects.requireNonNull(value, "Valor obrigatorio");
        Objects.requireNonNull(position, "Posicao obrigatoria");

        if (!value.matches("[0-9]+")) {
            throw new IllegalArgumentException(
                "Literal inteiro invalido: " + value
            );
        }
    }
}
