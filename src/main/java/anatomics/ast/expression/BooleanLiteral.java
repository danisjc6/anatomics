
package anatomics.ast.expression;

import java.util.Objects;

import anatomics.ast.SourcePosition;

/**
 * Representa um literal booleano do tipo nervo.
 */
public record BooleanLiteral(
    boolean value,
    SourcePosition position
) implements Expression {

    public BooleanLiteral {
        Objects.requireNonNull(position, "Posicao obrigatoria");
    }
}