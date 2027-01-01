
package anatomics.ast;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import anatomics.lexer.Token;
import anatomics.lexer.TokenType;

class SourcePositionTest {

    @Test
    void deveCriarPosicaoValida() {

        SourcePosition position =
            new SourcePosition(10, 5);

        assertEquals(10, position.line());
        assertEquals(5, position.column());
    }

    @Test
    void deveAceitarPosicaoInicial() {

        SourcePosition position =
            new SourcePosition(1, 1);

        assertEquals(1, position.line());
        assertEquals(1, position.column());
    }

    @Test
    void deveRejeitarLinhaInvalida() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SourcePosition(0, 1)
        );
    }

    @Test
    void deveRejeitarColunaInvalida() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SourcePosition(1, 0)
        );
    }

    @Test
    void deveCriarPosicaoAPartirDeToken() {

        Token token = new Token(
            TokenType.ID,
            "resultado",
            8,
            12
        );

        SourcePosition position =
            SourcePosition.from(token);

        assertEquals(8, position.line());
        assertEquals(12, position.column());
    }

    @Test
    void deveRejeitarTokenNulo() {

        assertThrows(
            NullPointerException.class,
            () -> SourcePosition.from(null)
        );
    }

    @Test
    void deveCompararPosicoesIguais() {

        SourcePosition first =
            new SourcePosition(5, 10);

        SourcePosition second =
            new SourcePosition(5, 10);

        assertEquals(first, second);

        assertEquals(
            first.hashCode(),
            second.hashCode()
        );
    }

    @Test
    void deveDiferenciarPosicoesDistintas() {

        SourcePosition first =
            new SourcePosition(5, 10);

        SourcePosition second =
            new SourcePosition(5, 11);

        assertNotEquals(first, second);
    }

    @Test
    void deveFormatarPosicao() {

        SourcePosition position =
            new SourcePosition(3, 7);

        assertEquals(
            "Linha: 3 | Coluna: 7",
            position.toString()
        );
    }
}
