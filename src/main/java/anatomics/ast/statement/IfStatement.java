
package anatomics.ast.statement;

import java.util.Objects;
import java.util.Optional;

import anatomics.ast.SourcePosition;
import anatomics.ast.expression.Expression;

/**
 * Representa uma estrutura condicional se/senao.
 */
public record IfStatement(
    Expression condition,
    Block thenBlock,
    Optional<Block> elseBlock,
    SourcePosition position
) implements Statement {

    public IfStatement {

        Objects.requireNonNull(condition, "Condicao obrigatoria");
        Objects.requireNonNull(thenBlock, "Bloco se obrigatorio");
        Objects.requireNonNull(elseBlock, "Optional obrigatorio");
        Objects.requireNonNull(position, "Posicao obrigatoria");
    }
}
