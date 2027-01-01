
package anatomics.ast.statement;

import java.util.Objects;
import java.util.Optional;

import anatomics.ast.SourcePosition;
import anatomics.ast.expression.Expression;

/**
 * Representa um comando de retorno,
 * com ou sem expressão.
 */
public record ReturnStatement(
    Optional<Expression> value,
    SourcePosition position
) implements Statement {

    public ReturnStatement {

        Objects.requireNonNull(value, "Optional obrigatorio");
        Objects.requireNonNull(position, "Posicao obrigatoria");
    }
}
