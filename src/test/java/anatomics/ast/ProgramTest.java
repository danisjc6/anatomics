
package anatomics.ast;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import anatomics.ast.declaration.Declaration;
import anatomics.ast.declaration.FunctionDeclaration;
import anatomics.ast.declaration.ProcedureDeclaration;
import anatomics.ast.expression.BinaryExpression;
import anatomics.ast.expression.IdentifierExpression;
import anatomics.ast.expression.IntegerLiteral;
import anatomics.ast.statement.Assignment;
import anatomics.ast.statement.Block;
import anatomics.ast.statement.PrintStatement;
import anatomics.ast.statement.ReturnStatement;
import anatomics.ast.statement.VariableDeclaration;
import anatomics.lexer.TokenType;
import anatomics.symbol.DataType;

class ProgramTest {

    private final SourcePosition position =
        new SourcePosition(1, 1);

    private final Block emptyBody =
        new Block(List.of(), position);

    @Test
    void deveCriarProgramaVazio() {
        Program program =
            new Program(List.of(), position);

        assertTrue(program.declarations().isEmpty());
        assertEquals(position, program.position());
    }

    @Test
    void deveCriarProgramaComFuncao() {
        Declaration function =
            new FunctionDeclaration(
                DataType.OSSO,
                "main",
                List.of(),
                emptyBody,
                position
            );

        Program program =
            new Program(List.of(function), position);

        assertEquals(1, program.declarations().size());

        assertEquals(
            function,
            program.declarations().get(0)
        );
    }

    @Test
    void devePreservarOrdemDasDeclaracoes() {
        Declaration procedure =
            new ProcedureDeclaration(
                "apresentar",
                List.of(),
                emptyBody,
                position
            );

        Declaration function =
            new FunctionDeclaration(
                DataType.OSSO,
                "main",
                List.of(),
                emptyBody,
                position
            );

        Program program = new Program(
            List.of(procedure, function),
            position
        );

        assertEquals(
            List.of(procedure, function),
            program.declarations()
        );
    }

    @Test
    void deveProtegerListaDeDeclaracoes() {
        List<Declaration> declarations = new ArrayList<>();

        declarations.add(
            new ProcedureDeclaration(
                "apresentar",
                List.of(),
                emptyBody,
                position
            )
        );

        Program program =
            new Program(declarations, position);

        declarations.clear();

        assertEquals(1, program.declarations().size());

        assertThrows(
            UnsupportedOperationException.class,
            () -> program.declarations().clear()
        );
    }

    @Test
    void deveRejeitarListaNula() {
        assertThrows(
            NullPointerException.class,
            () -> new Program(null, position)
        );
    }

    @Test
    void deveRejeitarPosicaoNula() {
        assertThrows(
            NullPointerException.class,
            () -> new Program(List.of(), null)
        );
    }

    @Test
    void deveRepresentarProgramaCompleto() {

        VariableDeclaration variable =
            new VariableDeclaration(
                DataType.OSSO, "resultado", position
            );

        BinaryExpression addition =
            new BinaryExpression(
                new IntegerLiteral("10", position),
                TokenType.PLUS,
                new IntegerLiteral("20", position),
                position
            );

        Assignment assignment = new Assignment(
            new IdentifierExpression("resultado", position),
            addition,
            position
        );

        PrintStatement print = new PrintStatement(
            new IdentifierExpression("resultado", position),
            position
        );

        ReturnStatement returnStatement =
            new ReturnStatement(
                Optional.of(new IntegerLiteral("0", position)),
                position
            );

        Block body = new Block(
            List.of(
                variable,
                assignment,
                print,
                returnStatement
            ),
            position
        );

        FunctionDeclaration main =
            new FunctionDeclaration(
                DataType.OSSO,
                "main",
                List.of(),
                body,
                position
            );

        Program program =
            new Program(List.of(main), position);

        assertEquals(1, program.declarations().size());

        FunctionDeclaration function = assertInstanceOf(
            FunctionDeclaration.class,
            program.declarations().get(0)
        );

        assertEquals("main", function.name());
        assertEquals(4, function.body().statements().size());

        Assignment storedAssignment = assertInstanceOf(
            Assignment.class,
            function.body().statements().get(1)
        );

        BinaryExpression expression = assertInstanceOf(
            BinaryExpression.class,
            storedAssignment.value()
        );

        assertEquals(TokenType.PLUS, expression.operator());
        assertEquals("resultado", storedAssignment.target().name());
    }
}
