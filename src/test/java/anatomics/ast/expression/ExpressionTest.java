
package anatomics.ast.expression;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import anatomics.ast.SourcePosition;
import anatomics.lexer.TokenType;

class ExpressionTest {

    private final SourcePosition position =
        new SourcePosition(1, 1);

    @Test
    void deveCriarLiteralInteiro() {
        IntegerLiteral literal =
            new IntegerLiteral("150", position);

        assertEquals("150", literal.value());
        assertEquals(position, literal.position());
    }

    @Test
    void devePreservarInteiroGrande() {
        String value = "999999999999999999999999";

        IntegerLiteral literal =
            new IntegerLiteral(value, position);

        assertEquals(value, literal.value());
    }

    @Test
    void deveRejeitarLiteralInteiroInvalido() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new IntegerLiteral("abc", position)
        );
    }

    @Test
    void deveRejeitarLiteralInteiroNegativo() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new IntegerLiteral("-20", position)
        );
    }

    @Test
    void deveCriarLiteralBooleanoVerdadeiro() {
        BooleanLiteral literal =
            new BooleanLiteral(true, position);

        assertTrue(literal.value());
    }

    @Test
    void deveCriarLiteralBooleanoFalso() {
        BooleanLiteral literal =
            new BooleanLiteral(false, position);

        assertFalse(literal.value());
    }

    @Test
    void deveCriarLiteralTextual() {
        StringLiteral literal =
            new StringLiteral("Anatomia Animal", position);

        assertEquals("Anatomia Animal", literal.value());
    }

    @Test
    void deveAceitarTextoVazio() {
        StringLiteral literal =
            new StringLiteral("", position);

        assertEquals("", literal.value());
    }

    @Test
    void deveCriarIdentificador() {
        IdentifierExpression identifier =
            new IdentifierExpression("vertebras", position);

        assertEquals("vertebras", identifier.name());
        assertEquals(position, identifier.position());
    }

    @Test
    void deveRejeitarIdentificadorVazio() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new IdentifierExpression("", position)
        );
    }

    @Test
    void deveCriarExpressaoBinaria() {
        Expression left = new IntegerLiteral("10", position);
        Expression right = new IntegerLiteral("20", position);

        BinaryExpression expression =
            new BinaryExpression(
                left, TokenType.PLUS, right, position
            );

        assertEquals(left, expression.left());
        assertEquals(right, expression.right());
        assertEquals(TokenType.PLUS, expression.operator());
    }

    @Test
    void deveAceitarTodosOsOperadoresBinarios() {
        Expression operand =
            new IntegerLiteral("10", position);

        List<TokenType> operators = List.of(
            TokenType.PLUS,
            TokenType.MINUS,
            TokenType.MULTIPLY,
            TokenType.DIVIDE,
            TokenType.EQUAL,
            TokenType.NOT_EQUAL,
            TokenType.GREATER,
            TokenType.GREATER_EQUAL,
            TokenType.LESS,
            TokenType.LESS_EQUAL
        );

        for (TokenType operator : operators) {
            assertDoesNotThrow(
                () -> new BinaryExpression(
                    operand, operator, operand, position
                )
            );
        }
    }

    @Test
    void deveRejeitarOperadorBinarioInvalido() {
        Expression operand =
            new IntegerLiteral("10", position);

        assertThrows(
            IllegalArgumentException.class,
            () -> new BinaryExpression(
                operand,
                TokenType.ASSIGN,
                operand,
                position
            )
        );
    }

    @Test
    void deveRepresentarExpressoesAninhadas() {
        Expression a =
            new IdentifierExpression("a", position);

        Expression b =
            new IdentifierExpression("b", position);

        Expression two =
            new IntegerLiteral("2", position);

        BinaryExpression multiplication =
            new BinaryExpression(
                b, TokenType.MULTIPLY, two, position
            );

        BinaryExpression addition =
            new BinaryExpression(
                a, TokenType.PLUS, multiplication, position
            );

        assertEquals(TokenType.PLUS, addition.operator());

        BinaryExpression nested = assertInstanceOf(
            BinaryExpression.class,
            addition.right()
        );

        assertEquals(TokenType.MULTIPLY, nested.operator());
        assertEquals(b, nested.left());
        assertEquals(two, nested.right());
    }

    @Test
    void deveCriarExpressaoUnaria() {
        Expression operand =
            new IntegerLiteral("20", position);

        UnaryExpression expression =
            new UnaryExpression(
                TokenType.MINUS, operand, position
            );

        assertEquals(TokenType.MINUS, expression.operator());
        assertEquals(operand, expression.operand());
    }

    @Test
    void deveRejeitarOperadorUnarioInvalido() {
        Expression operand =
            new IntegerLiteral("20", position);

        assertThrows(
            IllegalArgumentException.class,
            () -> new UnaryExpression(
                TokenType.PLUS, operand, position
            )
        );
    }

    @Test
    void deveCriarChamadaSemArgumentos() {
        CallExpression call =
            new CallExpression(
                "obterQuantidade", List.of(), position
            );

        assertEquals("obterQuantidade", call.name());
        assertTrue(call.arguments().isEmpty());
    }

    @Test
    void deveCriarChamadaComArgumentos() {
        Expression first =
            new IntegerLiteral("10", position);

        Expression second =
            new IntegerLiteral("20", position);

        CallExpression call =
            new CallExpression(
                "somar", List.of(first, second), position
            );

        assertEquals("somar", call.name());
        assertEquals(List.of(first, second), call.arguments());
    }

    @Test
    void deveProtegerListaDeArgumentos() {
        List<Expression> arguments = new ArrayList<>();

        arguments.add(new IntegerLiteral("10", position));

        CallExpression call =
            new CallExpression("somar", arguments, position);

        arguments.clear();

        assertEquals(1, call.arguments().size());

        assertThrows(
            UnsupportedOperationException.class,
            () -> call.arguments().clear()
        );
    }

    @Test
    void deveRejeitarNomeDeChamadaVazio() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new CallExpression(
                "", List.of(), position
            )
        );
    }
}
