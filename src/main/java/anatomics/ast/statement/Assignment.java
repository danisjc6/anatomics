
package anatomics.ast.statement;

import java.util.Objects;

import anatomics.ast.SourcePosition;
import anatomics.ast.expression.Expression;
import anatomics.ast.expression.IdentifierExpression;

/**
 * Representa a atribuição de uma expressão
 * a um identificador.
 */
public record Assignment(
    IdentifierExpression target,
    Expression value,
    SourcePosition position
) implements Statement {

    public Assignment {

        Objects.requireNonNull(target, "Destino obrigatorio");
        Objects.requireNonNull(value, "Valor obrigatorio");
        Objects.requireNonNull(position, "Posicao obrigatoria");
    }
}
