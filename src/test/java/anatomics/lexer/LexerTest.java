
package anatomics.lexer;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class LexerTest {

    // Metodo auxiliar para obter os tipos dos tokens
    private List<TokenType> tipos(String source) {

        return new Lexer(source)
            .tokenize()
            .stream()
            .map(Token::getType)
            .toList();
    }

    // 1. Palavras reservadas

    @Test
    void deveReconhecerTodasAsPalavrasReservadas() {

        String source = """
            osso nervo contrai relaxa
            orgao musculo se senao ciclo
            retorna rompe segue expressa
            """;

        assertEquals(
            List.of(
                TokenType.OSSO,
                TokenType.NERVO,
                TokenType.CONTRAI,
                TokenType.RELAXA,
                TokenType.ORGAO,
                TokenType.MUSCULO,
                TokenType.SE,
                TokenType.SENAO,
                TokenType.CICLO,
                TokenType.RETORNA,
                TokenType.ROMPE,
                TokenType.SEGUE,
                TokenType.EXPRESSA,
                TokenType.EOF
            ),
            tipos(source)
        );
    }

    // 2. Identificadores

    @Test
    void deveReconhecerIdentificadores() {

        assertEquals(
            List.of(
                TokenType.ID,
                TokenType.ID,
                TokenType.ID,
                TokenType.ID,
                TokenType.EOF
            ),
            tipos("vertebras musculoBiceps osso1 nervo_01")
        );
    }

    // 3. Diferenca entre palavras reservadas e IDs

    @Test
    void deveDiferenciarPalavrasReservadasDeIdentificadores() {

        assertEquals(
            List.of(
                TokenType.OSSO,
                TokenType.ID,
                TokenType.CONTRAI,
                TokenType.ID,
                TokenType.ID,
                TokenType.EOF
            ),
            tipos("osso ossos contrai contracao OSSO")
        );
    }

    // 4. Numeros inteiros

    @Test
    void deveReconhecerNumerosInteiros() {

        assertEquals(
            List.of(
                TokenType.NUM,
                TokenType.NUM,
                TokenType.NUM,
                TokenType.EOF
            ),
            tipos("0 13 2026")
        );
    }

    // 5. Numeros negativos

    @Test
    void deveReconhecerSinalNegativoSeparadamente() {

        assertEquals(
            List.of(
                TokenType.MINUS,
                TokenType.NUM,
                TokenType.EOF
            ),
            tipos("-10")
        );
    }

    // 6. Constantes booleanas

    @Test
    void deveReconhecerConstantesBooleanas() {

        assertEquals(
            List.of(
                TokenType.CONTRAI,
                TokenType.RELAXA,
                TokenType.EOF
            ),
            tipos("contrai relaxa")
        );
    }

    // 7. Strings

    @Test
    void deveReconhecerString() {

        List<Token> tokens =
            new Lexer("\"Anatomics\"").tokenize();

        assertEquals(
            TokenType.STRING,
            tokens.get(0).getType()
        );

        assertEquals(
            "\"Anatomics\"",
            tokens.get(0).getLexeme()
        );
    }

    // 8. String vazia

    @Test
    void deveReconhecerStringVazia() {

        assertEquals(
            List.of(
                TokenType.STRING,
                TokenType.EOF
            ),
            tipos("\"\"")
        );
    }

    // 9. Operadores aritmeticos

    @Test
    void deveReconhecerOperadoresAritmeticos() {

        assertEquals(
            List.of(
                TokenType.PLUS,
                TokenType.MINUS,
                TokenType.MULTIPLY,
                TokenType.DIVIDE,
                TokenType.EOF
            ),
            tipos("+ - * /")
        );
    }

    // 10. Operadores relacionais

    @Test
    void deveReconhecerOperadoresRelacionais() {

        assertEquals(
            List.of(
                TokenType.EQUAL,
                TokenType.NOT_EQUAL,
                TokenType.GREATER,
                TokenType.GREATER_EQUAL,
                TokenType.LESS,
                TokenType.LESS_EQUAL,
                TokenType.EOF
            ),
            tipos("== != > >= < <=")
        );
    }

    // 11. Atribuicao e igualdade

    @Test
    void deveDiferenciarAtribuicaoDeIgualdade() {

        assertEquals(
            List.of(
                TokenType.ASSIGN,
                TokenType.EQUAL,
                TokenType.EOF
            ),
            tipos("= ==")
        );
    }

    // 12. Delimitadores

    @Test
    void deveReconhecerDelimitadores() {

        assertEquals(
            List.of(
                TokenType.LPAREN,
                TokenType.RPAREN,
                TokenType.LBRACE,
                TokenType.RBRACE,
                TokenType.COMMA,
                TokenType.SEMICOLON,
                TokenType.EOF
            ),
            tipos("( ) { } , ;")
        );
    }

    // 13. Espacos em branco

    @Test
    void deveIgnorarEspacosETabulacoes() {

        assertEquals(
            List.of(
                TokenType.OSSO,
                TokenType.ID,
                TokenType.SEMICOLON,
                TokenType.EOF
            ),
            tipos("  osso \t vertebras ; \n")
        );
    }

    // 14. Comentarios de linha

    @Test
    void deveIgnorarComentarioDeLinha() {

        String source = """
            // Comentario
            osso vertebras;
            """;

        assertEquals(
            List.of(
                TokenType.OSSO,
                TokenType.ID,
                TokenType.SEMICOLON,
                TokenType.EOF
            ),
            tipos(source)
        );
    }

    // 15. Comentarios de bloco

    @Test
    void deveIgnorarComentarioDeBloco() {

        String source = """
            /*
                Comentario Anatomics
            */
            nervo resposta;
            """;

        assertEquals(
            List.of(
                TokenType.NERVO,
                TokenType.ID,
                TokenType.SEMICOLON,
                TokenType.EOF
            ),
            tipos(source)
        );
    }

    // 16. Posicao dos tokens

    @Test
    void deveRegistrarLinhaEColuna() {

        List<Token> tokens =
            new Lexer("osso x;\nnervo y;").tokenize();

        Token primeiro = tokens.get(0);
        Token segundo = tokens.get(1);
        Token quarto = tokens.get(3);

        assertEquals(1, primeiro.getLine());
        assertEquals(1, primeiro.getColumn());

        assertEquals(1, segundo.getLine());
        assertEquals(6, segundo.getColumn());

        assertEquals(2, quarto.getLine());
        assertEquals(1, quarto.getColumn());
    }

    // 17. Caractere invalido

    @Test
    void deveRejeitarCaractereInvalido() {

        LexicalException erro = assertThrows(
            LexicalException.class,
            () -> new Lexer("x = 10 @ 5;").tokenize()
        );

        assertEquals(1, erro.getLine());
        assertEquals(8, erro.getColumn());

        assertTrue(
            erro.getMessage().contains(
                "Caractere invalido '@'"
            )
        );
    }

    // 18. Operador invalido

    @Test
    void deveRejeitarExclamacaoIsolada() {

        assertThrows(
            LexicalException.class,
            () -> new Lexer("!").tokenize()
        );
    }

    // 19. String nao finalizada

    @Test
    void deveRejeitarStringNaoFinalizada() {

        assertThrows(
            LexicalException.class,
            () -> new Lexer("\"Anatomics").tokenize()
        );
    }

    // 20. Comentario nao finalizado

    @Test
    void deveRejeitarComentarioNaoFinalizado() {

        assertThrows(
            LexicalException.class,
            () -> new Lexer("/* comentario").tokenize()
        );
    }

    // 21. Entrada vazia

    @Test
    void deveReconhecerEntradaVazia() {

        assertEquals(
            List.of(TokenType.EOF),
            tipos("")
        );
    }

    // 22. Programa completo

    @Test
    void deveReconhecerProgramaCompleto() {

        String source = """
            orgao osso main() {
                osso vertebras;
                vertebras = 20;
                retorna vertebras;
            }
            """;

        assertEquals(
            List.of(
                TokenType.ORGAO,
                TokenType.OSSO,
                TokenType.ID,
                TokenType.LPAREN,
                TokenType.RPAREN,
                TokenType.LBRACE,

                TokenType.OSSO,
                TokenType.ID,
                TokenType.SEMICOLON,

                TokenType.ID,
                TokenType.ASSIGN,
                TokenType.NUM,
                TokenType.SEMICOLON,

                TokenType.RETORNA,
                TokenType.ID,
                TokenType.SEMICOLON,

                TokenType.RBRACE,
                TokenType.EOF
            ),
            tipos(source)
        );
    }

    @Test
    void deveIgnorarComentarioComQuebraDeLinhaWindows() {

        assertEquals(
            List.of(
                TokenType.OSSO,
                TokenType.ID,
                TokenType.SEMICOLON,
                TokenType.EOF
            ),
            tipos("// Comentario\r\nosso x;")
        );
    }
}
