
package anatomics.parser;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import anatomics.lexer.Lexer;
import anatomics.lexer.Token;

class ParserTest {

    // Metodo auxiliar para executar os dois analisadores
    private void analisar(String source) {

        Lexer lexer = new Lexer(source);

        List<Token> tokens = lexer.tokenize();

        Parser parser = new Parser(tokens);

        parser.parse();
    }

    // 1. Procedimento sem parametros

    @Test
    void deveAceitarProcedimentoSemParametros() {

        assertDoesNotThrow(() -> analisar("""
            musculo executar() {
            }
            """));
    }

    // 2. Procedimento com um parametro

    @Test
    void deveAceitarProcedimentoComParametro() {

        assertDoesNotThrow(() -> analisar("""
            musculo executar(osso quantidade) {
            }
            """));
    }

    // 3. Procedimento com varios parametros

    @Test
    void deveAceitarProcedimentoComVariosParametros() {

        assertDoesNotThrow(() -> analisar("""
            musculo executar(osso x, nervo y, osso z) {
            }
            """));
    }

    // 4. Funcao sem parametros

    @Test
    void deveAceitarFuncaoSemParametros() {

        assertDoesNotThrow(() -> analisar("""
            orgao osso calcular() {
            }
            """));
    }

    // 5. Funcao com parametros

    @Test
    void deveAceitarFuncaoComParametros() {

        assertDoesNotThrow(() -> analisar("""
            orgao osso calcular(osso a, osso b) {
            }
            """));
    }

    // 6. Funcao de retorno booleano

    @Test
    void deveAceitarFuncaoBooleana() {

        assertDoesNotThrow(() -> analisar("""
            orgao nervo verificar() {
            }
            """));
    }

    // 7. Declaracao de variavel inteira

    @Test
    void deveAceitarVariavelInteira() {

        assertDoesNotThrow(() -> analisar("""
            musculo executar() {
                osso vertebras;
            }
            """));
    }

    // 8. Declaracao de variavel booleana

    @Test
    void deveAceitarVariavelBooleana() {

        assertDoesNotThrow(() -> analisar("""
            musculo executar() {
                nervo resposta;
            }
            """));
    }

    // 9. Declaracoes de varias variaveis

    @Test
    void deveAceitarVariasVariaveis() {

        assertDoesNotThrow(() -> analisar("""
            musculo executar() {
                osso vertebras;
                osso costelas;
                nervo resposta;
            }
            """));
    }

    // 10. Varias funcoes e procedimentos

    @Test
    void deveAceitarVariasDeclaracoes() {

        assertDoesNotThrow(() -> analisar("""
            musculo executar() {
                osso x;
            }

            orgao osso calcular(osso a, osso b) {
                osso resultado;
            }

            orgao nervo verificar() {
                nervo resposta;
            }
            """));
    }

    // 11. Programa vazio

    @Test
    void deveAceitarProgramaVazio() {

        assertDoesNotThrow(() -> analisar(""));
    }

    // 12. Variavel sem ponto e virgula

    @Test
    void deveRejeitarVariavelSemPontoEVirgula() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                musculo executar() {
                    osso vertebras
                }
                """)
        );
    }

    // 13. Variavel sem identificador

    @Test
    void deveRejeitarVariavelSemIdentificador() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                musculo executar() {
                    osso;
                }
                """)
        );
    }

    // 14. Funcao sem tipo de retorno

    @Test
    void deveRejeitarFuncaoSemTipo() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                orgao calcular() {
                }
                """)
        );
    }

    // 15. Parametro sem tipo

    @Test
    void deveRejeitarParametroSemTipo() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                musculo executar(quantidade) {
                }
                """)
        );
    }

    // 16. Parametros sem virgula

    @Test
    void deveRejeitarParametrosSemVirgula() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                musculo executar(osso a osso b) {
                }
                """)
        );
    }

    // 17. Parametro sem identificador

    @Test
    void deveRejeitarParametroSemIdentificador() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                musculo executar(osso) {
                }
                """)
        );
    }

    // 18. Bloco sem fechamento

    @Test
    void deveRejeitarBlocoSemFechamento() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                musculo executar() {
                    osso x;
                """)
        );
    }

    // 19. Variavel global

    @Test
    void deveRejeitarVariavelGlobal() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("osso vertebras;")
        );
    }

    // 20. Inicializacao na declaracao

    @Test
    void deveRejeitarInicializacaoNaDeclaracao() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                musculo executar() {
                    osso vertebras = 20;
                }
                """)
        );
    }

    // 21. Posicao do erro sintatico

    @Test
    void deveInformarPosicaoDoErroSintatico() {

        SyntaxException erro = assertThrows(
            SyntaxException.class,
            () -> analisar(
                "musculo executar() {\n    osso ;\n}"
            )
        );

        assertEquals(2, erro.getLine());
        assertEquals(10, erro.getColumn());

        assertTrue(
            erro.getMessage().contains("Esperado ID")
        );
    }
}
