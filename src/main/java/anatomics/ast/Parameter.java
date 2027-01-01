
package anatomics.ast;

import java.util.Objects;

import anatomics.symbol.DataType;

/**
 * Representa um parâmetro formal de uma
 * função ou procedimento.
 */
public record Parameter(
    DataType type,
    String name,
    SourcePosition position
) implements AstNode {

    public Parameter {

        Objects.requireNonNull(type, "Tipo obrigatorio");
        Objects.requireNonNull(name, "Nome obrigatorio");
        Objects.requireNonNull(position, "Posicao obrigatoria");

        if (type == DataType.VOID) {
            throw new IllegalArgumentException(
                "Parametro nao pode possuir tipo VOID"
            );
        }

        if (name.isBlank()) {
            throw new IllegalArgumentException(
                "Nome do parametro vazio"
            );
        }
    }
}
