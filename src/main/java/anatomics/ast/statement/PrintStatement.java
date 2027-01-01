
package anatomics.ast.statement;

import java.util.Objects;

import anatomics.ast.SourcePosition;
import anatomics.ast.expression.Expression;

/**
 * Representa o comando expressa.
 */
public record PrintStatement(
    Expression value,
    SourcePosition position
) implements Statement {

    public PrintStatement {

        Objects.requireNonNull(value, "Valor obrigatorio");
        Objects.requireNonNull(position, "Posicao obrigatoria");
    }
}
