
package anatomics.ast.statement;

import java.util.Objects;

import anatomics.ast.SourcePosition;
import anatomics.symbol.DataType;

/**
 * Representa a declaração de uma variável local.
 */
public record VariableDeclaration(
    DataType type,
    String name,
    SourcePosition position
) implements Statement {

    public VariableDeclaration {

        Objects.requireNonNull(type, "Tipo obrigatorio");
        Objects.requireNonNull(name, "Nome obrigatorio");
        Objects.requireNonNull(position, "Posicao obrigatoria");

        if (type == DataType.VOID) {
            throw new IllegalArgumentException(
                "Variavel nao pode possuir tipo VOID"
            );
        }

        if (name.isBlank()) {
            throw new IllegalArgumentException(
                "Nome da variavel vazio"
            );
        }
    }
}
