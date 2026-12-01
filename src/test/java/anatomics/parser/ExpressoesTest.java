
package anatomics.parser;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import anatomics.lexer.Lexer;

class ExpressoesTest {

    // Analisa um programa completo
    private void analisar(String source) {

        Parser parser = new Parser(
            new Lexer(source).tokenize()
        );

        parser.parse();
    }

    // Insere uma expressao em um comando de atribuicao
    private void analisarExpressao(String expressao) {

        analisar(
            "musculo executar() {\n" +
            "    osso x;\n" +
            "    x = " + expressao + ";\n" +
            "}"
        );
    }

    // ========================================
    // EXPRESSOES ARITMETICAS
    // ========================================

    @Test
    void deveAceitarAdicao() {

        assertDoesNotThrow(() ->
            analisarExpressao("10 + 5")
        );
    }

    @Test
    void deveAceitarSubtracao() {

        assertDoesNotThrow(() ->
            analisarExpressao("20 - 5")
        );
    }

    @Test
    void deveAceitarMultiplicacao() {

        assertDoesNotThrow(() ->
            analisarExpressao("10 * 5")
        );
    }

    @Test
    void deveAceitarDivisao() {

        assertDoesNotThrow(() ->
            analisarExpressao("20 / 5")
        );
    }

    @Test
    void deveAceitarOperadoresCombinados() {

        assertDoesNotThrow(() ->
            analisarExpressao("10 + 5 * 2 - 8 / 4")
        );
    }

    @Test
    void deveAceitarParenteses() {

        assertDoesNotThrow(() ->
            analisarExpressao("(10 + 5) * 2")
        );
    }

    @Test
    void deveAceitarParentesesAninhados() {

        assertDoesNotThrow(() ->
            analisarExpressao("((10 + 5) * 2) / 3")
        );
    }

    @Test
    void deveAceitarVariaveisEmExpressao() {

        assertDoesNotThrow(() ->
            analisarExpressao("a + b * c - d")
        );
    }

    @Test
    void deveAceitarMenosUnario() {

        assertDoesNotThrow(() ->
            analisarExpressao("-10 + 5")
        );
    }

    @Test
    void deveAceitarMenosUnarioComParenteses() {

        assertDoesNotThrow(() ->
            analisarExpressao("-(10 + 5)")
        );
    }

    @Test
    void deveAceitarMenosUnarioRepetido() {

        assertDoesNotThrow(() ->
            analisarExpressao("--10")
        );
    }

    @Test
    void deveAceitarMultiplicacaoPorNegativo() {

        assertDoesNotThrow(() ->
            analisarExpressao("10 * -5")
        );
    }

    // ========================================
    // EXPRESSOES RELACIONAIS
    // ========================================

    @Test
    void deveAceitarIgualdade() {

        assertDoesNotThrow(() ->
            analisarExpressao("10 == 10")
        );
    }

    @Test
    void deveAceitarDiferenca() {

        assertDoesNotThrow(() ->
            analisarExpressao("10 != 5")
        );
    }

    @Test
    void deveAceitarMaiorQue() {

        assertDoesNotThrow(() ->
            analisarExpressao("10 > 5")
        );
    }

    @Test
    void deveAceitarMaiorOuIgual() {

        assertDoesNotThrow(() ->
            analisarExpressao("10 >= 5")
        );
    }

    @Test
    void deveAceitarMenorQue() {

        assertDoesNotThrow(() ->
            analisarExpressao("5 < 10")
        );
    }

    @Test
    void deveAceitarMenorOuIgual() {

        assertDoesNotThrow(() ->
            analisarExpressao("5 <= 10")
        );
    }

    @Test
    void deveAceitarComparacaoBooleana() {

        assertDoesNotThrow(() ->
            analisarExpressao("contrai == relaxa")
        );
    }

    @Test
    void deveAceitarComparacaoDeExpressoesAritmeticas() {

        assertDoesNotThrow(() ->
            analisarExpressao("10 + 5 > 2 * 3")
        );
    }

    // ========================================
    // CHAMADAS DE FUNCOES EM EXPRESSOES
    // ========================================

    @Test
    void deveAceitarFuncaoEmExpressaoAritmetica() {

        assertDoesNotThrow(() ->
            analisarExpressao("calcular(10) + 5")
        );
    }

    @Test
    void deveAceitarExpressoesComoArgumentos() {

        assertDoesNotThrow(() ->
            analisarExpressao(
                "calcular(10 + 5, 20 * 2)"
            )
        );
    }

    @Test
    void deveAceitarFuncoesEmComparacao() {

        assertDoesNotThrow(() ->
            analisarExpressao(
                "calcular(10) >= obter(5)"
            )
        );
    }

    // ========================================
    // EXPRESSOES EM COMANDOS
    // ========================================

    @Test
    void deveAceitarExpressaoEmCondicional() {

        assertDoesNotThrow(() -> analisar("""
            musculo executar() {
                se (10 + 5 > 3 * 2) {
                    expressa(10);
                } senao {
                    expressa(20);
                }
            }
            """));
    }

    @Test
    void deveAceitarExpressaoEmLaco() {

        assertDoesNotThrow(() -> analisar("""
            musculo executar() {
                osso x;
                x = 10;

                ciclo (x > 0) {
                    x = x - 1;
                }
            }
            """));
    }

    @Test
    void deveAceitarExpressaoEmRetorno() {

        assertDoesNotThrow(() -> analisar("""
            orgao osso calcular(osso a, osso b) {
                retorna (a + b) * 2;
            }
            """));
    }

    @Test
    void deveAceitarExpressaoEmImpressao() {

        assertDoesNotThrow(() -> analisar("""
            musculo executar() {
                expressa(10 + 5 * 2);
            }
            """));
    }

    @Test
    void deveAceitarAtribuicaoRelacionalBooleana() {

        assertDoesNotThrow(() -> analisar("""
            musculo executar() {
                nervo resposta;
                resposta = 10 >= 5;
            }
            """));
    }

    // ========================================
    // TESTES NEGATIVOS
    // ========================================

    @Test
    void deveRejeitarExpressaoVazia() {

        assertThrows(
            SyntaxException.class,
            () -> analisarExpressao("")
        );
    }

    @Test
    void deveRejeitarAdicaoSemOperando() {

        assertThrows(
            SyntaxException.class,
            () -> analisarExpressao("10 +")
        );
    }

    @Test
    void deveRejeitarMultiplicacaoSemOperando() {

        assertThrows(
            SyntaxException.class,
            () -> analisarExpressao("10 *")
        );
    }

    @Test
    void deveRejeitarDivisaoSemOperando() {

        assertThrows(
            SyntaxException.class,
            () -> analisarExpressao("10 /")
        );
    }

    @Test
    void deveRejeitarOperadoresInvalidosEmSequencia() {

        assertThrows(
            SyntaxException.class,
            () -> analisarExpressao("10 + * 5")
        );
    }

    @Test
    void deveRejeitarParentesesSemFechamento() {

        assertThrows(
            SyntaxException.class,
            () -> analisarExpressao("(10 + 5")
        );
    }

    @Test
    void deveRejeitarParentesesVazios() {

        assertThrows(
            SyntaxException.class,
            () -> analisarExpressao("()")
        );
    }

    @Test
    void deveRejeitarComparacaoSemOperando() {

        assertThrows(
            SyntaxException.class,
            () -> analisarExpressao("10 >")
        );
    }

    @Test
    void deveRejeitarComparacaoEncadeada() {

        assertThrows(
            SyntaxException.class,
            () -> analisarExpressao("10 < 20 < 30")
        );
    }

    @Test
    void deveRejeitarNumerosSemOperador() {

        assertThrows(
            SyntaxException.class,
            () -> analisarExpressao("10 20")
        );
    }

    @Test
    void deveRejeitarAtribuicaoDentroDeExpressao() {

        assertThrows(
            SyntaxException.class,
            () -> analisarExpressao("10 = 20")
        );
    }

    @Test
    void deveRejeitarStringEmExpressaoAritmetica() {

        assertThrows(
            SyntaxException.class,
            () -> analisarExpressao("\"texto\" + 10")
        );
    }
}
