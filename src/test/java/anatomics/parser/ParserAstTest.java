
package anatomics.parser;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import anatomics.ast.Parameter;
import anatomics.ast.Program;
import anatomics.ast.SourcePosition;
import anatomics.ast.declaration.Declaration;
import anatomics.ast.declaration.FunctionDeclaration;
import anatomics.ast.declaration.ProcedureDeclaration;
import anatomics.ast.expression.BinaryExpression;
import anatomics.ast.expression.BooleanLiteral;
import anatomics.ast.expression.CallExpression;
import anatomics.ast.expression.Expression;
import anatomics.ast.expression.IdentifierExpression;
import anatomics.ast.expression.IntegerLiteral;
import anatomics.ast.expression.StringLiteral;
import anatomics.ast.expression.UnaryExpression;
import anatomics.ast.statement.Assignment;
import anatomics.ast.statement.Block;
import anatomics.ast.statement.BreakStatement;
import anatomics.ast.statement.CallStatement;
import anatomics.ast.statement.ContinueStatement;
import anatomics.ast.statement.IfStatement;
import anatomics.ast.statement.PrintStatement;
import anatomics.ast.statement.ReturnStatement;
import anatomics.ast.statement.Statement;
import anatomics.ast.statement.VariableDeclaration;
import anatomics.ast.statement.WhileStatement;
import anatomics.lexer.Lexer;
import anatomics.lexer.TokenType;
import anatomics.symbol.DataType;
import anatomics.symbol.Scope;
import anatomics.symbol.Symbol;
import anatomics.symbol.SymbolKind;

class ParserAstTest {

    private Parser criarParser(String source) {
        return new Parser(new Lexer(source).tokenize());
    }

    private Program analisar(String source) {
        return criarParser(source).parse();
    }

    private FunctionDeclaration funcaoPrincipal(String source) {
        Program program = analisar(source);
        return assertInstanceOf(
            FunctionDeclaration.class,
            program.declarations().get(0)
        );
    }

    private Expression analisarExpressao(String expression) {
        FunctionDeclaration function = funcaoPrincipal(
            "orgao osso main() { retorna "
                + expression + "; }"
        );

        ReturnStatement statement = assertInstanceOf(
            ReturnStatement.class,
            function.body().statements().get(0)
        );

        return statement.value().orElseThrow();
    }

    private Statement analisarComando(String command) {
        FunctionDeclaration function = funcaoPrincipal(
            "orgao osso main() { " + command + " }"
        );

        return function.body().statements().get(0);
    }

    // ========================================
    // PROGRAMA E DECLARACOES
    // ========================================

    @Test
    void deveConstruirAstDeProgramaSimples() {
        Parser parser = criarParser("""
            orgao osso main() {
                retorna 0;
            }
            """);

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
        assertEquals(1, function.body().statements().size());

        ReturnStatement statement = assertInstanceOf(
            ReturnStatement.class,
            function.body().statements().get(0)
        );

        IntegerLiteral literal = assertInstanceOf(
            IntegerLiteral.class,
            statement.value().orElseThrow()
        );

        assertEquals("0", literal.value());

        assertNotNull(parser.getScope(function.body()));
        assertEquals(
            "global::main",
            parser.getScope(function.body()).getQualifiedName()
        );

        assertSame(
            parser.getSymbolTable().getGlobalScope(),
            parser.getSymbolTable().getCurrentScope()
        );
    }

    @Test
    void deveConstruirProgramaVazio() {
        Program program = analisar("");

        assertNotNull(program);
        assertTrue(program.declarations().isEmpty());
    }

    @Test
    void deveConstruirProcedimento() {
        Program program = analisar("""
            musculo apresentar() {
                expressa(10);
            }
            """);

        ProcedureDeclaration procedure = assertInstanceOf(
            ProcedureDeclaration.class,
            program.declarations().get(0)
        );

        assertEquals("apresentar", procedure.name());
        assertTrue(procedure.parameters().isEmpty());
        assertEquals(1, procedure.body().statements().size());
    }

    @Test
    void deveConstruirFuncaoBooleana() {
        FunctionDeclaration function = funcaoPrincipal("""
            orgao nervo verificar() {
                retorna contrai;
            }
            """);

        assertEquals("verificar", function.name());
        assertEquals(DataType.NERVO, function.returnType());
    }

    @Test
    void devePreservarParametrosEmOrdem() {
        FunctionDeclaration function = funcaoPrincipal("""
            orgao osso calcular(osso a, nervo b, osso c) {
                retorna a + c;
            }
            """);

        assertEquals(3, function.parameters().size());

        assertEquals("a", function.parameters().get(0).name());
        assertEquals(DataType.OSSO,
            function.parameters().get(0).type());

        assertEquals("b", function.parameters().get(1).name());
        assertEquals(DataType.NERVO,
            function.parameters().get(1).type());

        assertEquals("c", function.parameters().get(2).name());
        assertEquals(DataType.OSSO,
            function.parameters().get(2).type());
    }

    @Test
    void devePreservarOrdemDasDeclaracoes() {
        Program program = analisar("""
            musculo apresentar() {}
            orgao osso calcular() { retorna 10; }
            orgao osso main() { retorna 0; }
            """);

        assertEquals(3, program.declarations().size());

        assertEquals("apresentar",
            program.declarations().get(0).name());

        assertEquals("calcular",
            program.declarations().get(1).name());

        assertEquals("main",
            program.declarations().get(2).name());
    }


    // ========================================
    // EXPRESSOES E OPERADORES
    // ========================================

    @Test
    void deveConstruirLiteralInteiro() {
        IntegerLiteral literal = assertInstanceOf(
            IntegerLiteral.class,
            analisarExpressao("123")
        );

        assertEquals("123", literal.value());
    }

    @Test
    void deveConstruirLiteraisBooleanos() {
        BooleanLiteral verdadeiro = assertInstanceOf(
            BooleanLiteral.class,
            analisarExpressao("contrai")
        );

        BooleanLiteral falso = assertInstanceOf(
            BooleanLiteral.class,
            analisarExpressao("relaxa")
        );

        assertTrue(verdadeiro.value());
        assertFalse(falso.value());
    }

    @Test
    void deveConstruirIdentificador() {
        IdentifierExpression identifier = assertInstanceOf(
            IdentifierExpression.class,
            analisarExpressao("resultado")
        );

        assertEquals("resultado", identifier.name());
    }

    @Test
    void deveRespeitarPrecedenciaAritmetica() {
        BinaryExpression root = assertInstanceOf(
            BinaryExpression.class,
            analisarExpressao("10 + 5 * 2")
        );

        assertEquals(TokenType.PLUS, root.operator());

        BinaryExpression right = assertInstanceOf(
            BinaryExpression.class,
            root.right()
        );

        assertEquals(TokenType.MULTIPLY, right.operator());

        assertEquals("10",
            ((IntegerLiteral) root.left()).value());

        assertEquals("5",
            ((IntegerLiteral) right.left()).value());

        assertEquals("2",
            ((IntegerLiteral) right.right()).value());
    }

    @Test
    void deveRespeitarAssociatividadeDaSubtracao() {
        BinaryExpression root = assertInstanceOf(
            BinaryExpression.class,
            analisarExpressao("20 - 5 - 3")
        );

        assertEquals(TokenType.MINUS, root.operator());

        BinaryExpression left = assertInstanceOf(
            BinaryExpression.class,
            root.left()
        );

        assertEquals(TokenType.MINUS, left.operator());

        assertEquals("20",
            ((IntegerLiteral) left.left()).value());

        assertEquals("5",
            ((IntegerLiteral) left.right()).value());

        assertEquals("3",
            ((IntegerLiteral) root.right()).value());
    }

    @Test
    void deveRespeitarAssociatividadeDaDivisao() {
        BinaryExpression root = assertInstanceOf(
            BinaryExpression.class,
            analisarExpressao("20 / 5 / 2")
        );

        assertEquals(TokenType.DIVIDE, root.operator());

        BinaryExpression left = assertInstanceOf(
            BinaryExpression.class,
            root.left()
        );

        assertEquals(TokenType.DIVIDE, left.operator());

        assertEquals("20",
            ((IntegerLiteral) left.left()).value());

        assertEquals("5",
            ((IntegerLiteral) left.right()).value());

        assertEquals("2",
            ((IntegerLiteral) root.right()).value());
    }

    @Test
    void deveRespeitarParenteses() {
        BinaryExpression root = assertInstanceOf(
            BinaryExpression.class,
            analisarExpressao("(10 + 5) * 2")
        );

        assertEquals(TokenType.MULTIPLY, root.operator());

        BinaryExpression left = assertInstanceOf(
            BinaryExpression.class,
            root.left()
        );

        assertEquals(TokenType.PLUS, left.operator());
    }

    @Test
    void deveConstruirOperadoresUnariosAninhados() {
        UnaryExpression root = assertInstanceOf(
            UnaryExpression.class,
            analisarExpressao("-(-10)")
        );

        assertEquals(TokenType.MINUS, root.operator());

        UnaryExpression inner = assertInstanceOf(
            UnaryExpression.class,
            root.operand()
        );

        assertEquals(TokenType.MINUS, inner.operator());

        assertEquals("10",
            ((IntegerLiteral) inner.operand()).value());
    }

    @Test
    void deveConstruirTodosOsOperadoresRelacionais() {
        String[] operators = {
            "==", "!=", ">", ">=", "<", "<="
        };

        TokenType[] expected = {
            TokenType.EQUAL,
            TokenType.NOT_EQUAL,
            TokenType.GREATER,
            TokenType.GREATER_EQUAL,
            TokenType.LESS,
            TokenType.LESS_EQUAL
        };

        for (int i = 0; i < operators.length; i++) {
            BinaryExpression expression = assertInstanceOf(
                BinaryExpression.class,
                analisarExpressao("a " + operators[i] + " b")
            );

            assertEquals(expected[i], expression.operator());
        }

        BinaryExpression comparison = assertInstanceOf(
            BinaryExpression.class,
            analisarExpressao("a + 2 >= b * 3")
        );

        assertEquals(
            TokenType.GREATER_EQUAL,
            comparison.operator()
        );

        assertEquals(
            TokenType.PLUS,
            ((BinaryExpression) comparison.left()).operator()
        );

        assertEquals(
            TokenType.MULTIPLY,
            ((BinaryExpression) comparison.right()).operator()
        );
    }

    @Test
    void deveConstruirChamadasAninhadas() {
        CallExpression call = assertInstanceOf(
            CallExpression.class,
            analisarExpressao("calcular(obter(), 5)")
        );

        assertEquals("calcular", call.name());
        assertEquals(2, call.arguments().size());

        CallExpression inner = assertInstanceOf(
            CallExpression.class,
            call.arguments().get(0)
        );

        assertEquals("obter", inner.name());
        assertTrue(inner.arguments().isEmpty());

        assertEquals("5",
            ((IntegerLiteral) call.arguments().get(1)).value());
    }


    // ========================================
    // COMANDOS E ESTRUTURAS DE CONTROLE
    // ========================================

    @Test
    void deveConstruirDeclaracaoDeVariavel() {
        VariableDeclaration variable = assertInstanceOf(
            VariableDeclaration.class,
            analisarComando("osso resultado;")
        );

        assertEquals("resultado", variable.name());
        assertEquals(DataType.OSSO, variable.type());
    }

    @Test
    void deveConstruirAtribuicao() {
        Assignment assignment = assertInstanceOf(
            Assignment.class,
            analisarComando("resultado = 10 + 5;")
        );

        assertEquals("resultado", assignment.target().name());

        BinaryExpression value = assertInstanceOf(
            BinaryExpression.class,
            assignment.value()
        );

        assertEquals(TokenType.PLUS, value.operator());
    }

    @Test
    void deveConstruirChamadaComoComando() {
        CallStatement statement = assertInstanceOf(
            CallStatement.class,
            analisarComando("apresentar(10, contrai);")
        );

        assertEquals("apresentar", statement.call().name());
        assertEquals(2, statement.call().arguments().size());

        assertInstanceOf(
            IntegerLiteral.class,
            statement.call().arguments().get(0)
        );

        assertInstanceOf(
            BooleanLiteral.class,
            statement.call().arguments().get(1)
        );
    }

    @Test
    void deveConstruirCondicionalSimples() {
        IfStatement statement = assertInstanceOf(
            IfStatement.class,
            analisarComando("""
                se (contrai) {
                    expressa(10);
                }
                """)
        );

        assertInstanceOf(
            BooleanLiteral.class,
            statement.condition()
        );

        assertEquals(
            1,
            statement.thenBlock().statements().size()
        );

        assertTrue(statement.elseBlock().isEmpty());
    }

    @Test
    void deveConstruirCondicionalComposta() {
        IfStatement statement = assertInstanceOf(
            IfStatement.class,
            analisarComando("""
                se (contrai) {
                    expressa(1);
                } senao {
                    expressa(0);
                }
                """)
        );

        assertTrue(statement.elseBlock().isPresent());

        assertEquals(
            1,
            statement.thenBlock().statements().size()
        );

        assertEquals(
            1,
            statement.elseBlock()
                .orElseThrow()
                .statements().size()
        );
    }

    @Test
    void deveConstruirEstruturaDeRepeticao() {
        WhileStatement statement = assertInstanceOf(
            WhileStatement.class,
            analisarComando("""
                ciclo (quantidade > 0) {
                    quantidade = quantidade - 1;
                }
                """)
        );

        BinaryExpression condition = assertInstanceOf(
            BinaryExpression.class,
            statement.condition()
        );

        assertEquals(TokenType.GREATER, condition.operator());

        assertInstanceOf(
            Assignment.class,
            statement.body().statements().get(0)
        );
    }

    @Test
    void deveConstruirRetornoComESemValor() {
        ReturnStatement withValue = assertInstanceOf(
            ReturnStatement.class,
            analisarComando("retorna 10;")
        );

        ReturnStatement withoutValue = assertInstanceOf(
            ReturnStatement.class,
            analisarComando("retorna;")
        );

        assertTrue(withValue.value().isPresent());
        assertTrue(withoutValue.value().isEmpty());
    }

    @Test
    void deveConstruirComandosDeDesvio() {
        WhileStatement statement = assertInstanceOf(
            WhileStatement.class,
            analisarComando("""
                ciclo (contrai) {
                    segue;
                    rompe;
                }
                """)
        );

        assertEquals(2, statement.body().statements().size());

        assertInstanceOf(
            ContinueStatement.class,
            statement.body().statements().get(0)
        );

        assertInstanceOf(
            BreakStatement.class,
            statement.body().statements().get(1)
        );
    }

    @Test
    void deveConstruirImpressaoTextualEAritmetica() {
        PrintStatement text = assertInstanceOf(
            PrintStatement.class,
            analisarComando("expressa(\"Anatomia\");")
        );

        StringLiteral literal = assertInstanceOf(
            StringLiteral.class,
            text.value()
        );

        assertEquals("Anatomia", literal.value());

        PrintStatement arithmetic = assertInstanceOf(
            PrintStatement.class,
            analisarComando("expressa(10 + 5);")
        );

        assertInstanceOf(
            BinaryExpression.class,
            arithmetic.value()
        );
    }

    @Test
    void deveConstruirBlocosAninhados() {
        Block outer = assertInstanceOf(
            Block.class,
            analisarComando("""
                {
                    osso a;
                    {
                        osso b;
                    }
                }
                """)
        );

        assertEquals(2, outer.statements().size());

        assertInstanceOf(
            VariableDeclaration.class,
            outer.statements().get(0)
        );

        Block inner = assertInstanceOf(
            Block.class,
            outer.statements().get(1)
        );

        assertEquals(1, inner.statements().size());

        VariableDeclaration variable = assertInstanceOf(
            VariableDeclaration.class,
            inner.statements().get(0)
        );

        assertEquals("b", variable.name());
    }

    // ========================================
    // INTEGRACAO COM A TABELA DE SIMBOLOS
    // ========================================

    @Test
    void deveAssociarCorpoDaFuncaoAoEscopo() {
        Parser parser = criarParser("""
            orgao osso main(osso a) {
                osso resultado;
                retorna a;
            }
            """);

        Program program = parser.parse();

        Declaration function = program.declarations().get(0);

        Scope scope = parser.getScope(function.body());

        assertNotNull(scope);
        assertEquals("global::main", scope.getQualifiedName());

        assertEquals(
            SymbolKind.PARAMETER,
            scope.resolveLocal("a").getKind()
        );

        assertEquals(
            SymbolKind.VARIABLE,
            scope.resolveLocal("resultado").getKind()
        );
    }

    @Test
    void deveAssociarBlocosCondicionaisAEscoposDistintos() {
        Parser parser = criarParser("""
            orgao osso main() {
                se (contrai) {
                    osso a;
                } senao {
                    nervo b;
                }
                retorna 0;
            }
            """);

        Declaration function =
            parser.parse().declarations().get(0);

        IfStatement statement = assertInstanceOf(
            IfStatement.class,
            function.body().statements().get(0)
        );

        Scope routineScope = parser.getScope(function.body());

        Scope thenScope =
            parser.getScope(statement.thenBlock());

        Scope elseScope =
            parser.getScope(statement.elseBlock().orElseThrow());

        assertNotNull(thenScope);
        assertNotNull(elseScope);

        assertNotSame(thenScope, elseScope);

        assertSame(routineScope, thenScope.getParent());
        assertSame(routineScope, elseScope.getParent());

        assertNotNull(thenScope.resolveLocal("a"));
        assertNotNull(elseScope.resolveLocal("b"));

        assertNull(thenScope.resolve("b"));
        assertNull(elseScope.resolve("a"));
    }

    @Test
    void devePreservarHierarquiaDeEscoposAninhados() {
        Parser parser = criarParser("""
            orgao osso main() {
                osso a;
                {
                    osso b;
                    {
                        osso c;
                    }
                }
                retorna 0;
            }
            """);

        Declaration function =
            parser.parse().declarations().get(0);

        Block outer = assertInstanceOf(
            Block.class,
            function.body().statements().get(1)
        );

        Block inner = assertInstanceOf(
            Block.class,
            outer.statements().get(1)
        );

        Scope routineScope = parser.getScope(function.body());
        Scope outerScope = parser.getScope(outer);
        Scope innerScope = parser.getScope(inner);

        assertSame(routineScope, outerScope.getParent());
        assertSame(outerScope, innerScope.getParent());

        assertNotNull(innerScope.resolve("a"));
        assertNotNull(innerScope.resolve("b"));
        assertNotNull(innerScope.resolve("c"));

        assertNull(routineScope.resolve("c"));
    }

    @Test
    void devePreservarShadowingNaAst() {
        Parser parser = criarParser("""
            orgao osso main() {
                osso resultado;
                {
                    nervo resultado;
                }
                retorna 0;
            }
            """);

        Declaration function =
            parser.parse().declarations().get(0);

        Block inner = assertInstanceOf(
            Block.class,
            function.body().statements().get(1)
        );

        Scope outerScope = parser.getScope(function.body());
        Scope innerScope = parser.getScope(inner);

        Symbol outer = outerScope.resolve("resultado");
        Symbol local = innerScope.resolve("resultado");

        assertNotSame(outer, local);

        assertEquals(DataType.OSSO, outer.getType());
        assertEquals(DataType.NERVO, local.getType());

        assertTrue(parser.getDuplicateDeclarations().isEmpty());
    }

    @Test
    void devePreservarDeclaracoesDuplicadasNaAst() {
        Parser parser = criarParser("""
            orgao osso main() {
                osso resultado;
                nervo resultado;
                retorna 0;
            }
            """);

        Declaration function =
            parser.parse().declarations().get(0);

        assertEquals(3, function.body().statements().size());

        assertEquals(
            1,
            parser.getDuplicateDeclarations().size()
        );

        Scope scope = parser.getScope(function.body());

        assertEquals(
            DataType.OSSO,
            scope.resolveLocal("resultado").getType()
        );
    }

    @Test
    void devePreservarAssinaturaDaRotina() {
        Parser parser = criarParser("""
            orgao osso calcular(osso a, nervo b) {
                retorna a;
            }
            """);

        Declaration function =
            parser.parse().declarations().get(0);

        Symbol symbol = parser.getSymbolTable()
            .resolveGlobal("calcular");

        assertNotNull(symbol);

        assertEquals(
            function.parameters()
                .stream()
                .map(Parameter::type)
                .toList(),
            symbol.getParameterTypes()
        );

        assertEquals(SymbolKind.FUNCTION, symbol.getKind());
        assertEquals(DataType.OSSO, symbol.getType());

        assertSame(
            parser.getSymbolTable().getGlobalScope(),
            parser.getSymbolTable().getCurrentScope()
        );
    }

    // ========================================
    // ERROS SINTATICOS
    // ========================================

    @Test
    void deveRejeitarAtribuicaoSemExpressao() {
        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                orgao osso main() {
                    resultado = ;
                }
                """)
        );
    }

    @Test
    void deveRejeitarExpressaoIncompleta() {
        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                orgao osso main() {
                    retorna 10 + ;
                }
                """)
        );
    }

    @Test
    void deveRejeitarAusenciaDePontoEVirgula() {
        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                orgao osso main() {
                    retorna 0
                }
                """)
        );
    }

    @Test
    void deveRejeitarParentesesIncompletos() {
        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                orgao osso main() {
                    retorna (10 + 5;
                }
                """)
        );
    }

    @Test
    void deveRejeitarComparacoesEncadeadas() {
        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                orgao nervo verificar() {
                    retorna a < b < c;
                }
                """)
        );
    }

    @Test
    void deveRestaurarEscopoAposErroSintatico() {
        Parser parser = criarParser("""
            orgao osso main() {
                se (contrai) {
                    osso a
                }
            }
            """);

        assertThrows(
            SyntaxException.class,
            () -> parser.parse()
        );

        assertSame(
            parser.getSymbolTable().getGlobalScope(),
            parser.getSymbolTable().getCurrentScope()
        );
    }

    // ========================================
    // POSICOES NO CODIGO-FONTE
    // ========================================

    @Test
    void devePreservarPosicoesDasDeclaracoes() {
        Program program = analisar("""
            orgao osso main() {
                osso resultado;
                retorna 0;
            }
            """);

        FunctionDeclaration function = assertInstanceOf(
            FunctionDeclaration.class,
            program.declarations().get(0)
        );

        VariableDeclaration variable = assertInstanceOf(
            VariableDeclaration.class,
            function.body().statements().get(0)
        );

        assertEquals(
            new SourcePosition(1, 1),
            program.position()
        );

        assertEquals(
            new SourcePosition(1, 12),
            function.position()
        );

        assertEquals(
            new SourcePosition(1, 19),
            function.body().position()
        );

        assertEquals(
            new SourcePosition(2, 10),
            variable.position()
        );
    }

    @Test
    void devePreservarPosicoesDasExpressoes() {
        FunctionDeclaration function = funcaoPrincipal("""
            orgao osso main() {
                retorna 10 + 5;
            }
            """);

        ReturnStatement statement = assertInstanceOf(
            ReturnStatement.class,
            function.body().statements().get(0)
        );

        BinaryExpression expression = assertInstanceOf(
            BinaryExpression.class,
            statement.value().orElseThrow()
        );

        assertEquals(
            new SourcePosition(2, 5),
            statement.position()
        );

        assertEquals(
            new SourcePosition(2, 16),
            expression.position()
        );

        assertEquals(
            new SourcePosition(2, 13),
            expression.left().position()
        );

        assertEquals(
            new SourcePosition(2, 18),
            expression.right().position()
        );
    }
}
