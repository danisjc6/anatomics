
package anatomics.lexer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class TokenTest {

    @Test
    void deveCriarTokenDePalavraReservada() {

        Token token = new Token(
            TokenType.OSSO, "osso", 1, 1
        );

        assertEquals(TokenType.OSSO, token.getType());
        assertEquals("osso", token.getLexeme());
        assertEquals(1, token.getLine());
        assertEquals(1, token.getColumn());
    }

    @Test
    void deveCriarTokenDeIdentificador() {

        Token token = new Token(
            TokenType.ID, "vertebras", 1, 6
        );

        assertEquals(TokenType.ID, token.getType());
        assertEquals("vertebras", token.getLexeme());
        assertEquals(6, token.getColumn());
    }

    @Test
    void deveCriarTokenBooleano() {

        Token token = new Token(
            TokenType.CONTRAI, "contrai", 2, 12
        );

        assertEquals(TokenType.CONTRAI, token.getType());
        assertEquals("contrai", token.getLexeme());
    }

    @Test
    void devePossuir34TiposDeTokens() {

        assertEquals(34, TokenType.values().length);
    }

    @Test
    void deveInformarPosicaoDoErroLexico() {

        LexicalException erro = new LexicalException(
            "Caractere invalido '@'", 2, 8
        );

        assertEquals(2, erro.getLine());
        assertEquals(8, erro.getColumn());

        assertEquals(
            "Erro lexico na linha 2, coluna 8: Caractere invalido '@'",
            erro.getMessage()
        );
    }
}
