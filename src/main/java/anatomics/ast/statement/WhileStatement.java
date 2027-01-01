
package anatomics.ast.statement;

import java.util.Objects;

import anatomics.ast.SourcePosition;
import anatomics.ast.expression.Expression;

/**
 * Representa uma estrutura de repetição ciclo.
 */
public record WhileStatement(
    Expression condition,
    Block body,
    SourcePosition position
) implements Statement {

    public WhileStatement {

        Objects.requireNonNull(condition, "Condicao obrigatoria");
        Objects.requireNonNull(body, "Corpo obrigatorio");
        Objects.requireNonNull(position, "Posicao obrigatoria");
    }
}
