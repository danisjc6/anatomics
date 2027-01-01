
package anatomics.ast.statement;

import java.util.Objects;

import anatomics.ast.SourcePosition;

/**
 * Representa o comando segue.
 */
public record ContinueStatement(
    SourcePosition position
) implements Statement {

    public ContinueStatement {

        Objects.requireNonNull(position, "Posicao obrigatoria");
    }
}
