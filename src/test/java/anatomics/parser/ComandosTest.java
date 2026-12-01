
package anatomics.parser;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import anatomics.lexer.Lexer;

class ComandosTest {

    // Analisa um programa completo
    private void analisar(String source) {

        Parser parser = new Parser(
            new Lexer(source).tokenize()
        );

        parser.parse();
    }

    // Insere comandos dentro de um procedimento
    private void analisarComandos(String comandos) {

        analisar(
            "musculo executar() {\n" +
            comandos +
            "\n}"
        );
    }

    // ========================================
    // TESTES POSITIVOS
    // ========================================

    @Test
    void deveAceitarAtribuicaoInteira() {

        assertDoesNotThrow(() -> analisarComandos("""
            osso x;
            x = 20;
            """));
    }

    @Test
    void deveAceitarAtribuicaoBooleana() {

        assertDoesNotThrow(() -> analisarComandos("""
            nervo resposta;
            resposta = contrai;
            resposta = relaxa;
            """));
    }

    @Test
    void deveAceitarAtribuicaoDeVariavel() {

        assertDoesNotThrow(() -> analisarComandos("""
            osso x;
            osso y;
            x = y;
            """));
    }

    @Test
    void deveAceitarNumeroNegativo() {

        assertDoesNotThrow(() -> analisarComandos("""
            osso x;
            x = -10;
            """));
    }

    @Test
    void deveAceitarChamadaSemArgumentos() {

        assertDoesNotThrow(() ->
            analisarComandos("apresentar();")
        );
    }

    @Test
    void deveAceitarChamadaComArgumento() {

        assertDoesNotThrow(() ->
            analisarComandos("apresentar(20);")
        );
    }

    @Test
    void deveAceitarChamadaComVariosArgumentos() {

        assertDoesNotThrow(() ->
            analisarComandos(
                "apresentar(20, contrai, x);"
            )
        );
    }

    @Test
    void deveAceitarChamadaDeFuncaoSemArgumentos() {

        assertDoesNotThrow(() ->
            analisarComandos("x = calcular();")
        );
    }

    @Test
    void deveAceitarChamadaDeFuncaoComArgumentos() {

        assertDoesNotThrow(() ->
            analisarComandos("x = calcular(10, 20);")
        );
    }

    @Test
    void deveAceitarChamadasAninhadas() {

        assertDoesNotThrow(() ->
            analisarComandos(
                "x = calcular(obter(10), 20);"
            )
        );
    }

    @Test
    void deveAceitarSe() {

        assertDoesNotThrow(() -> analisarComandos("""
            se (contrai) {
                expressa(10);
            }
            """));
    }

    @Test
    void deveAceitarSeSenao() {

        assertDoesNotThrow(() -> analisarComandos("""
            se (contrai) {
                expressa(10);
            } senao {
                expressa(20);
            }
            """));
    }

    @Test
    void deveAceitarCondicionaisAninhados() {

        assertDoesNotThrow(() -> analisarComandos("""
            se (contrai) {
                se (relaxa) {
                    expressa(10);
                } senao {
                    expressa(20);
                }
            }
            """));
    }

    @Test
    void deveAceitarCiclo() {

        assertDoesNotThrow(() -> analisarComandos("""
            ciclo (contrai) {
                expressa(10);
            }
            """));
    }

    @Test
    void deveAceitarRompe() {

        assertDoesNotThrow(() -> analisarComandos("""
            ciclo (contrai) {
                rompe;
            }
            """));
    }

    @Test
    void deveAceitarSegue() {

        assertDoesNotThrow(() -> analisarComandos("""
            ciclo (contrai) {
                segue;
            }
            """));
    }

    @Test
    void deveAceitarRetornoComValor() {

        assertDoesNotThrow(() -> analisar("""
            orgao osso calcular() {
                retorna 20;
            }
            """));
    }

    @Test
    void deveAceitarRetornoBooleano() {

        assertDoesNotThrow(() -> analisar("""
            orgao nervo verificar() {
                retorna contrai;
            }
            """));
    }

    @Test
    void deveAceitarRetornoSemValor() {

        assertDoesNotThrow(() ->
            analisarComandos("retorna;")
        );
    }

    @Test
    void deveAceitarImpressaoDeNumero() {

        assertDoesNotThrow(() ->
            analisarComandos("expressa(206);")
        );
    }

    @Test
    void deveAceitarImpressaoDeVariavel() {

        assertDoesNotThrow(() ->
            analisarComandos("expressa(vertebras);")
        );
    }

    @Test
    void deveAceitarImpressaoDeBooleano() {

        assertDoesNotThrow(() ->
            analisarComandos("expressa(contrai);")
        );
    }

    @Test
    void deveAceitarImpressaoDeString() {

        assertDoesNotThrow(() ->
            analisarComandos(
                "expressa(\"Anatomics\");"
            )
        );
    }

    @Test
    void deveAceitarBlocoAninhado() {

        assertDoesNotThrow(() -> analisarComandos("""
            {
                osso vertebras;
                vertebras = 20;
            }
            """));
    }

    // ========================================
    // TESTES NEGATIVOS
    // ========================================

    @Test
    void deveRejeitarAtribuicaoSemValor() {

        assertThrows(
            SyntaxException.class,
            () -> analisarComandos("x = ;")
        );
    }

    @Test
    void deveRejeitarAtribuicaoSemPontoEVirgula() {

        assertThrows(
            SyntaxException.class,
            () -> analisarComandos("x = 10")
        );
    }

    @Test
    void deveRejeitarChamadaSemFecharParenteses() {

        assertThrows(
            SyntaxException.class,
            () -> analisarComandos("apresentar(10;")
        );
    }

    @Test
    void deveRejeitarArgumentosSemVirgula() {

        assertThrows(
            SyntaxException.class,
            () -> analisarComandos("apresentar(10 20);")
        );
    }

    @Test
    void deveRejeitarVirgulaSemArgumento() {

        assertThrows(
            SyntaxException.class,
            () -> analisarComandos("apresentar(10,);")
        );
    }

    @Test
    void deveRejeitarSeSemCondicao() {

        assertThrows(
            SyntaxException.class,
            () -> analisarComandos("se () {}")
        );
    }

    @Test
    void deveRejeitarSeSemChaves() {

        assertThrows(
            SyntaxException.class,
            () -> analisarComandos(
                "se (contrai) expressa(10);"
            )
        );
    }

    @Test
    void deveRejeitarSenaoIsolado() {

        assertThrows(
            SyntaxException.class,
            () -> analisarComandos("senao {}")
        );
    }

    @Test
    void deveRejeitarCicloSemCondicao() {

        assertThrows(
            SyntaxException.class,
            () -> analisarComandos("ciclo () {}")
        );
    }

    @Test
    void deveRejeitarRetornoSemPontoEVirgula() {

        assertThrows(
            SyntaxException.class,
            () -> analisarComandos("retorna 10")
        );
    }

    @Test
    void deveRejeitarRompeSemPontoEVirgula() {

        assertThrows(
            SyntaxException.class,
            () -> analisarComandos("rompe")
        );
    }

    @Test
    void deveRejeitarSegueSemPontoEVirgula() {

        assertThrows(
            SyntaxException.class,
            () -> analisarComandos("segue")
        );
    }

    @Test
    void deveRejeitarImpressaoVazia() {

        assertThrows(
            SyntaxException.class,
            () -> analisarComandos("expressa();")
        );
    }

    @Test
    void deveRejeitarImpressaoComDoisArgumentos() {

        assertThrows(
            SyntaxException.class,
            () -> analisarComandos("expressa(10, 20);")
        );
    }
}
