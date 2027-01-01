package anatomics.parser;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import anatomics.ast.Program;
import anatomics.ast.declaration.FunctionDeclaration;
import anatomics.ast.expression.IntegerLiteral;
import anatomics.ast.statement.ReturnStatement;
import anatomics.lexer.Lexer;
import anatomics.symbol.DataType;
class ParserAstTest {
    @Test
    void deveConstruirAstDeProgramaSimples() {
        String source = """
            orgao osso main() {
                retorna 0;
            }
            """;
        Lexer lexer = new Lexer(source);
        Parser parser = new Parser(lexer.tokenize());
        Program program = parser.parse();
        assertNotNull(program);
        assertEquals(1, program.declarations().size());
        FunctionDeclaration function = assertInstanceOf(
            FunctionDeclaration.class,
            program.declarations().get(0)
        );
        assertEquals("main", function.name());
        assertEquals(DataType.OSSO, function.returnType());
        assertTrue(function.parameters().isEmpty());
        assertEquals(
            1,
            function.body().statements().size()
        );
        ReturnStatement statement = assertInstanceOf(
            ReturnStatement.class,
            function.body().statements().get(0)
        );
        assertTrue(statement.value().isPresent());
        IntegerLiteral literal = assertInstanceOf(
            IntegerLiteral.class,
            statement.value().orElseThrow()
        );
        assertEquals("0", literal.value());
        assertNotNull(parser.getScope(function.body()));
        assertEquals(
            "global::main",
            parser.getScope(function.body())
                .getQualifiedName()
        );
        assertSame(
            parser.getSymbolTable().getGlobalScope(),
            parser.getSymbolTable().getCurrentScope()
        );
    }
}
