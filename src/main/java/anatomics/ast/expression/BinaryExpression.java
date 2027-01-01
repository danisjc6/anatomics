
package anatomics.ast.expression;

import java.util.Objects;

import anatomics.ast.SourcePosition;
import anatomics.lexer.TokenType;

/**
 * Representa uma operação binária aritmética
 * ou relacional.
 */
public record BinaryExpression(
    Expression left,
    TokenType operator,
    Expression right,
    SourcePosition position
) implements Expression {

    public BinaryExpression {

        Objects.requireNonNull(left, "Operando esquerdo obrigatorio");
        Objects.requireNonNull(operator, "Operador obrigatorio");
        Objects.requireNonNull(right, "Operando direito obrigatorio");
        Objects.requireNonNull(position, "Posicao obrigatoria");

        switch (operator) {

            case PLUS, MINUS, MULTIPLY, DIVIDE,
                 EQUAL, NOT_EQUAL,
                 GREATER, GREATER_EQUAL,
                 LESS, LESS_EQUAL -> {
            }

            default -> throw new IllegalArgumentException(
                "Operador binario invalido: " + operator
            );
        }
    }
}
