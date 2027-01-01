
package anatomics.ast.expression;

import java.util.Objects;

import anatomics.ast.SourcePosition;
import anatomics.lexer.TokenType;

/**
 * Representa uma operação com um único operando.
 */
public record UnaryExpression(
    TokenType operator,
    Expression operand,
    SourcePosition position
) implements Expression {

    public UnaryExpression {

        Objects.requireNonNull(operator, "Operador obrigatorio");
        Objects.requireNonNull(operand, "Operando obrigatorio");
        Objects.requireNonNull(position, "Posicao obrigatoria");

        if (operator != TokenType.MINUS) {
            throw new IllegalArgumentException(
                "Operador unario invalido: " + operator
            );
        }
    }
}
