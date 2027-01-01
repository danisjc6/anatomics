
package anatomics.ast.statement;

import java.util.List;
import java.util.Objects;

import anatomics.ast.SourcePosition;

/**
 * Representa um bloco de comandos delimitado por chaves.
 */
public record Block(
    List<Statement> statements,
    SourcePosition position
) implements Statement {

    public Block {

        Objects.requireNonNull(statements, "Comandos obrigatorios");
        Objects.requireNonNull(position, "Posicao obrigatoria");

        statements = List.copyOf(statements);
    }
}
