
package anatomics.ast.statement;

import java.util.Objects;

import anatomics.ast.SourcePosition;
import anatomics.ast.expression.CallExpression;

/**
 * Representa uma chamada utilizada como comando.
 */
public record CallStatement(
    CallExpression call,
    SourcePosition position
) implements Statement {

    public CallStatement {

        Objects.requireNonNull(call, "Chamada obrigatoria");
        Objects.requireNonNull(position, "Posicao obrigatoria");
    }
}
