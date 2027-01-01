
package anatomics.ast.expression;

import java.util.List;
import java.util.Objects;

import anatomics.ast.SourcePosition;

/**
 * Representa uma chamada utilizada em uma expressão.
 */
public record CallExpression(
    String name,
    List<Expression> arguments,
    SourcePosition position
) implements Expression {

    public CallExpression {

        Objects.requireNonNull(name, "Nome obrigatorio");
        Objects.requireNonNull(arguments, "Argumentos obrigatorios");
        Objects.requireNonNull(position, "Posicao obrigatoria");

        if (name.isBlank()) {
            throw new IllegalArgumentException(
                "Nome da rotina vazio"
            );
        }

        arguments = List.copyOf(arguments);
    }
}
