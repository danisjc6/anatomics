
package anatomics.ast.statement;

import java.util.Objects;

import anatomics.ast.SourcePosition;

/**
 * Representa o comando rompe.
 */
public record BreakStatement(
    SourcePosition position
) implements Statement {

    public BreakStatement {

        Objects.requireNonNull(position, "Posicao obrigatoria");
    }
}
