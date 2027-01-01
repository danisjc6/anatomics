
package anatomics.ast.statement;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import anatomics.ast.SourcePosition;
import anatomics.ast.expression.BooleanLiteral;
import anatomics.ast.expression.CallExpression;
import anatomics.ast.expression.Expression;
import anatomics.ast.expression.IdentifierExpression;
import anatomics.ast.expression.IntegerLiteral;
import anatomics.ast.expression.StringLiteral;
import anatomics.symbol.DataType;

class StatementTest {

    private final SourcePosition position =
        new SourcePosition(1, 1);

    @Test
    void deveCriarBlocoVazio() {
        Block block = new Block(List.of(), position);

        assertTrue(block.statements().isEmpty());
    }

    @Test
    void deveCriarBlocoComComandos() {
        Statement first = new VariableDeclaration(
            DataType.OSSO, "vertebras", position
        );

        Statement second = new PrintStatement(
            new IntegerLiteral("20", position),
            position
        );

        Block block = new Block(
            List.of(first, second), position
        );

        assertEquals(2, block.statements().size());
        assertEquals(first, block.statements().get(0));
        assertEquals(second, block.statements().get(1));
    }

    @Test
    void deveProtegerListaDeComandos() {
        List<Statement> statements = new ArrayList<>();

        statements.add(new BreakStatement(position));

        Block block = new Block(statements, position);

        statements.clear();

        assertEquals(1, block.statements().size());

        assertThrows(
            UnsupportedOperationException.class,
            () -> block.statements().clear()
        );
    }

    @Test
    void deveCriarDeclaracaoDeVariavel() {
        VariableDeclaration declaration =
            new VariableDeclaration(
                DataType.OSSO, "vertebras", position
            );

        assertEquals(DataType.OSSO, declaration.type());
        assertEquals("vertebras", declaration.name());
    }

    @Test
    void deveRejeitarVariavelVoid() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new VariableDeclaration(
                DataType.VOID, "x", position
            )
        );
    }

    @Test
    void deveRejeitarNomeDeVariavelVazio() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new VariableDeclaration(
                DataType.OSSO, "", position
            )
        );
    }

    @Test
    void deveCriarAtribuicao() {
        IdentifierExpression target =
            new IdentifierExpression("vertebras", position);

        Expression value =
            new IntegerLiteral("20", position);

        Assignment assignment =
            new Assignment(target, value, position);

        assertEquals(target, assignment.target());
        assertEquals(value, assignment.value());
    }

    @Test
    void deveCriarComandoDeChamada() {
        CallExpression call = new CallExpression(
            "apresentar", List.of(), position
        );

        CallStatement statement =
            new CallStatement(call, position);

        assertEquals(call, statement.call());
    }

    @Test
    void deveCriarCondicionalSemSenao() {
        Expression condition =
            new BooleanLiteral(true, position);

        Block thenBlock =
            new Block(List.of(), position);

        IfStatement statement = new IfStatement(
            condition,
            thenBlock,
            Optional.empty(),
            position
        );

        assertEquals(condition, statement.condition());
        assertEquals(thenBlock, statement.thenBlock());
        assertTrue(statement.elseBlock().isEmpty());
    }

    @Test
    void deveCriarCondicionalComSenao() {
        Expression condition =
            new BooleanLiteral(true, position);

        Block thenBlock =
            new Block(List.of(), position);

        Block elseBlock = new Block(
            List.of(new PrintStatement(
                new StringLiteral("Invalido", position),
                position
            )),
            position
        );

        IfStatement statement = new IfStatement(
            condition,
            thenBlock,
            Optional.of(elseBlock),
            position
        );

        assertTrue(statement.elseBlock().isPresent());

        assertEquals(
            elseBlock,
            statement.elseBlock().orElseThrow()
        );
    }

    @Test
    void deveCriarEstruturaDeRepeticao() {
        Expression condition =
            new BooleanLiteral(true, position);

        Block body = new Block(
            List.of(new BreakStatement(position)),
            position
        );

        WhileStatement statement =
            new WhileStatement(condition, body, position);

        assertEquals(condition, statement.condition());
        assertEquals(body, statement.body());
    }

    @Test
    void deveCriarRetornoComValor() {
        Expression value =
            new IntegerLiteral("10", position);

        ReturnStatement statement =
            new ReturnStatement(Optional.of(value), position);

        assertEquals(
            value,
            statement.value().orElseThrow()
        );
    }

    @Test
    void deveCriarRetornoSemValor() {
        ReturnStatement statement =
            new ReturnStatement(Optional.empty(), position);

        assertTrue(statement.value().isEmpty());
    }

    @Test
    void deveCriarComandoRompe() {
        BreakStatement statement =
            new BreakStatement(position);

        assertEquals(position, statement.position());
    }

    @Test
    void deveCriarComandoSegue() {
        ContinueStatement statement =
            new ContinueStatement(position);

        assertEquals(position, statement.position());
    }

    @Test
    void deveCriarImpressaoDeTexto() {
        StringLiteral value =
            new StringLiteral("Anatomia", position);

        PrintStatement statement =
            new PrintStatement(value, position);

        assertEquals(value, statement.value());
    }

    @Test
    void deveCriarImpressaoDeExpressao() {
        Expression value =
            new IntegerLiteral("20", position);

        PrintStatement statement =
            new PrintStatement(value, position);

        assertEquals(value, statement.value());
    }

    @Test
    void deveRepresentarBlocosAninhados() {
        Block inner = new Block(
            List.of(new BreakStatement(position)),
            position
        );

        Block outer =
            new Block(List.of(inner), position);

        assertInstanceOf(
            Block.class,
            outer.statements().get(0)
        );

        assertEquals(inner, outer.statements().get(0));
    }
}
