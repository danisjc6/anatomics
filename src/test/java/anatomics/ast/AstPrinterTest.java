
package anatomics.ast;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import anatomics.lexer.Lexer;
import anatomics.parser.Parser;

class AstPrinterTest {

    private String formatar(String source) {
        Lexer lexer = new Lexer(source);
        Parser parser = new Parser(lexer.tokenize());

        Program program = parser.parse();

        return AstPrinter.format(program);
    }

    @Test
    void deveFormatarProgramaVazio() {
        Program program = new Program(
            List.of(),
            new SourcePosition(1, 1)
        );

        assertEquals(
            "Program [1:1]\n",
            AstPrinter.format(program)
        );
    }

    @Test
    void deveRejeitarProgramaNulo() {
        assertThrows(
            NullPointerException.class,
            () -> AstPrinter.format(null)
        );
    }

    @Test
    void deveFormatarFuncao() {
        String output = formatar("""
            orgao osso main() {
                retorna 0;
            }
            """);

        assertTrue(output.contains("Program"));
        assertTrue(output.contains(
            "FunctionDeclaration: main : osso"
        ));
        assertTrue(output.contains("Block"));
        assertTrue(output.contains("ReturnStatement"));
        assertTrue(output.contains("IntegerLiteral: 0"));
    }

    @Test
    void deveFormatarProcedimentoEParametro() {
        String output = formatar("""
            musculo apresentar(osso quantidade) {
                expressa(quantidade);
            }
            """);

        assertTrue(output.contains(
            "ProcedureDeclaration: apresentar"
        ));
        assertTrue(output.contains(
            "Parameter: osso quantidade"
        ));
        assertTrue(output.contains("PrintStatement"));
        assertTrue(output.contains(
            "IdentifierExpression: quantidade"
        ));
    }

    @Test
    void deveFormatarAtribuicao() {
        String output = formatar("""
            orgao osso main() {
                osso resultado;
                resultado = 10;
                retorna resultado;
            }
            """);

        assertTrue(output.contains(
            "VariableDeclaration: osso resultado"
        ));
        assertTrue(output.contains("Assignment"));
        assertTrue(output.contains("Target"));
        assertTrue(output.contains("Value"));
        assertTrue(output.contains("IntegerLiteral: 10"));
    }

    @Test
    void deveFormatarPrecedenciaAritmetica() {
        String output = formatar("""
            orgao osso main() {
                retorna 10 + 5 * 2;
            }
            """);

        String expected = """
                    BinaryExpression: + [2:16]
                      IntegerLiteral: 10 [2:13]
                      BinaryExpression: * [2:20]
                        IntegerLiteral: 5 [2:18]
                        IntegerLiteral: 2 [2:22]
            """;

        // Verifica a hierarquia independentemente
        // da indentacao externa da expressao.
        assertTrue(output.contains(expected.stripTrailing()));
    }

    @Test
    void deveFormatarExpressaoUnaria() {
        String output = formatar("""
            orgao osso main() {
                retorna -10;
            }
            """);

        assertTrue(output.contains("UnaryExpression: -"));
        assertTrue(output.contains("IntegerLiteral: 10"));
    }

    @Test
    void deveFormatarLiteraisBooleanosETextuais() {
        String output = formatar("""
            musculo apresentar() {
                expressa(contrai);
                expressa(relaxa);
                expressa("Anatomia");
            }
            """);

        assertTrue(output.contains("BooleanLiteral: contrai"));
        assertTrue(output.contains("BooleanLiteral: relaxa"));
        assertTrue(output.contains(
            "StringLiteral: \"Anatomia\""
        ));
    }

    @Test
    void deveFormatarCondicionalComSenao() {
        String output = formatar("""
            musculo apresentar() {
                se (contrai) {
                    expressa(1);
                } senao {
                    expressa(0);
                }
            }
            """);

        assertTrue(output.contains("IfStatement"));
        assertTrue(output.contains("Condition"));
        assertTrue(output.contains("Then"));
        assertTrue(output.contains("Else"));
    }

    @Test
    void deveFormatarRepeticaoEDesvios() {
        String output = formatar("""
            musculo executar() {
                ciclo (contrai) {
                    segue;
                    rompe;
                }
            }
            """);

        assertTrue(output.contains("WhileStatement"));
        assertTrue(output.contains("ContinueStatement"));
        assertTrue(output.contains("BreakStatement"));
    }

    @Test
    void deveFormatarChamadasDeRotinas() {
        String output = formatar("""
            musculo apresentar(osso valor) {
                expressa(valor);
            }

            orgao osso calcular() {
                retorna 10;
            }

            orgao osso main() {
                apresentar(calcular());
                retorna 0;
            }
            """);

        assertTrue(output.contains("CallStatement"));
        assertTrue(output.contains(
            "CallExpression: apresentar"
        ));
        assertTrue(output.contains(
            "CallExpression: calcular"
        ));
        assertTrue(output.contains("Arguments"));
    }

    @Test
    void deveExibirPosicaoDosNos() {
        String output = formatar("""
            orgao osso main() {
                retorna 0;
            }
            """);

        assertTrue(output.contains("Program [1:1]"));

        assertTrue(output.contains(
            "FunctionDeclaration: main : osso [1:12]"
        ));

        assertTrue(output.contains(
            "ReturnStatement [2:5]"
        ));

        assertTrue(output.contains(
            "IntegerLiteral: 0 [2:13]"
        ));
    }
}
