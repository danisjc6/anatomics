
package anatomics.ast.expression;

import java.util.Objects;

import anatomics.ast.SourcePosition;

/**
 * Representa um literal textual utilizado na impressão.
 */
public record StringLiteral(
    String value,
    SourcePosition position
) implements Expression {

    public StringLiteral {
        Objects.requireNonNull(value, "Valor obrigatorio");
        Objects.requireNonNull(position, "Posicao obrigatoria");
    }
}
