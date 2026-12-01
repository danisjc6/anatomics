
package anatomics.parser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import anatomics.lexer.Lexer;
import anatomics.lexer.LexicalException;

class IntegracaoTest {

    // Analisa um codigo-fonte completo
    private void analisar(String source) {

        Lexer lexer = new Lexer(source);

        Parser parser = new Parser(
            lexer.tokenize()
        );

        parser.parse();
    }

    // Le um arquivo da pasta exemplos
    private String lerArquivo(String nome)
            throws IOException {

        return Files.readString(
            Path.of("exemplos", nome)
        );
    }

    // ========================================
    // TESTES COM ARQUIVOS
    // ========================================

    @Test
    void deveAceitarArquivoPrograma()
            throws IOException {

        String source = lerArquivo("programa.anat");

        assertDoesNotThrow(() -> analisar(source));
    }

    @Test
    void deveAceitarArquivoProgramaCompleto()
            throws IOException {

        String source =
            lerArquivo("programa_completo.anat");

        assertDoesNotThrow(() -> analisar(source));
    }

    @Test
    void deveRejeitarArquivoComErroLexico()
            throws IOException {

        String source =
            lerArquivo("erro_lexico.anat");

        assertThrows(
            LexicalException.class,
            () -> analisar(source)
        );
    }

    @Test
    void deveRejeitarArquivoComErroSintatico()
            throws IOException {

        String source =
            lerArquivo("erro_sintatico.anat");

        // O Lexer deve aceitar o arquivo
        assertDoesNotThrow(() ->
            new Lexer(source).tokenize()
        );

        // O Parser deve rejeitar o arquivo
        assertThrows(
            SyntaxException.class,
            () -> analisar(source)
        );
    }

    // ========================================
    // PROGRAMAS VALIDOS
    // ========================================

    @Test
    void deveAceitarProgramaMinimo() {

        assertDoesNotThrow(() -> analisar("""
            orgao osso main() {
                retorna 0;
            }
            """));
    }

    @Test
    void deveAceitarProgramaComFuncoes() {

        assertDoesNotThrow(() -> analisar("""
            orgao osso somar(osso a, osso b) {
                retorna a + b;
            }

            orgao osso main() {
                osso resultado;
                resultado = somar(10, 20);
                expressa(resultado);
                retorna 0;
            }
            """));
    }

    @Test
    void deveAceitarLacosAninhados() {

        assertDoesNotThrow(() -> analisar("""
            orgao osso main() {

                osso i;
                osso j;

                i = 10;

                ciclo (i > 0) {

                    j = 5;

                    ciclo (j > 0) {

                        j = j - 1;

                        se (j == 2) {
                            segue;
                        }

                        se (j == 1) {
                            rompe;
                        }

                        expressa(j);
                    }

                    i = i - 1;
                }

                retorna 0;
            }
            """));
    }

    @Test
    void deveAceitarFuncaoRecursiva() {

        assertDoesNotThrow(() -> analisar("""
            orgao osso fatorial(osso n) {

                se (n <= 1) {
                    retorna 1;
                } senao {
                    retorna n * fatorial(n - 1);
                }
            }

            orgao osso main() {
                expressa(fatorial(5));
                retorna 0;
            }
            """));
    }

    @Test
    void deveAceitarComentariosEntreTokens() {

        assertDoesNotThrow(() -> analisar("""
            orgao /* tipo */ osso main() {

                osso quantidade;

                quantidade = 10 /* soma */ + 5;

                // Impressao do resultado
                expressa(quantidade);

                retorna 0;
            }
            """));
    }

    @Test
    void deveAceitarCondicionaisELacosCombinados() {

        assertDoesNotThrow(() -> analisar("""
            orgao osso main() {

                osso x;
                x = 10;

                se (x > 0) {

                    ciclo (x > 0) {

                        x = x - 1;

                        se (x == 5) {
                            rompe;
                        }
                    }

                } senao {

                    expressa("Valor invalido");
                }

                retorna 0;
            }
            """));
    }

    // ========================================
    // PROGRAMAS INVALIDOS
    // ========================================

    @Test
    void deveRejeitarFuncaoDentroDeFuncao() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                orgao osso main() {

                    orgao osso calcular() {
                        retorna 10;
                    }

                    retorna 0;
                }
                """)
        );
    }

    @Test
    void deveRejeitarComandoForaDeBloco() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                expressa(10);

                orgao osso main() {
                    retorna 0;
                }
                """)
        );
    }

    @Test
    void deveRejeitarTokensAposPrograma() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                orgao osso main() {
                    retorna 0;
                }

                123
                """)
        );
    }

    @Test
    void deveRejeitarChaveExcedente() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                orgao osso main() {
                    retorna 0;
                }
                }
                """)
        );
    }

    @Test
    void deveRejeitarDeclaracaoIncompleta() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                orgao osso
                """)
        );
    }

    @Test
    void deveRejeitarSegundoSenao() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                orgao osso main() {

                    se (contrai) {
                        expressa(1);
                    } senao {
                        expressa(2);
                    } senao {
                        expressa(3);
                    }

                    retorna 0;
                }
                """)
        );
    }

    @Test
    void deveRejeitarExpressaoIncompletaEmLaco() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                orgao osso main() {

                    ciclo (10 >) {
                        rompe;
                    }

                    retorna 0;
                }
                """)
        );
    }

    @Test
    void deveRejeitarParametroComVirgulaFinal() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                orgao osso calcular(osso a,) {
                    retorna a;
                }
                """)
        );
    }

    @Test
    void deveRejeitarFimPrematuroDoPrograma() {

        assertThrows(
            SyntaxException.class,
            () -> analisar("""
                orgao osso main() {

                    se (contrai) {

                        expressa(10);
                """)
        );
    }

    @Test
    void deveRejeitarOperadorLogicoNaoSuportado() {

        assertThrows(
            LexicalException.class,
            () -> analisar("""
                orgao osso main() {

                    se (contrai && relaxa) {
                        expressa(10);
                    }

                    retorna 0;
                }
                """)
        );
    }
}
