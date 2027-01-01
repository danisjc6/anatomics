
package anatomics.symbol;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SymbolTest {

    @Test
    void deveCriarVariavel() {

        Symbol symbol = new Symbol(
            "quantidade",
            SymbolKind.VARIABLE,
            DataType.OSSO,
            2, 10
        );

        assertEquals("quantidade", symbol.getName());
        assertEquals(SymbolKind.VARIABLE, symbol.getKind());
        assertEquals(DataType.OSSO, symbol.getType());
        assertEquals(2, symbol.getLine());
        assertEquals(10, symbol.getColumn());
        assertTrue(symbol.getParameterTypes().isEmpty());
        assertFalse(symbol.isCallable());
    }

    @Test
    void deveCriarParametro() {

        Symbol symbol = new Symbol(
            "resposta",
            SymbolKind.PARAMETER,
            DataType.NERVO,
            1, 20
        );

        assertEquals(SymbolKind.PARAMETER, symbol.getKind());
        assertEquals(DataType.NERVO, symbol.getType());
        assertFalse(symbol.isCallable());
    }

    @Test
    void deveCriarFuncaoComParametros() {

        Symbol symbol = new Symbol(
            "calcular",
            SymbolKind.FUNCTION,
            DataType.OSSO,
            1, 12,
            List.of(DataType.OSSO, DataType.NERVO)
        );

        assertTrue(symbol.isCallable());

        assertEquals(
            List.of(DataType.OSSO, DataType.NERVO),
            symbol.getParameterTypes()
        );
    }

    @Test
    void deveCriarProcedimento() {

        Symbol symbol = new Symbol(
            "apresentar",
            SymbolKind.PROCEDURE,
            DataType.VOID,
            1, 9
        );

        assertTrue(symbol.isCallable());
        assertEquals(DataType.VOID, symbol.getType());
    }

    @Test
    void deveProtegerListaDeParametros() {

        List<DataType> parameters = new ArrayList<>();

        parameters.add(DataType.OSSO);

        Symbol symbol = new Symbol(
            "calcular",
            SymbolKind.FUNCTION,
            DataType.OSSO,
            1, 12,
            parameters
        );

        parameters.add(DataType.NERVO);

        assertEquals(
            List.of(DataType.OSSO),
            symbol.getParameterTypes()
        );

        assertThrows(
            UnsupportedOperationException.class,
            () -> symbol.getParameterTypes()
                        .add(DataType.NERVO)
        );
    }

    @Test
    void deveRejeitarNomeNulo() {

        assertThrows(
            NullPointerException.class,
            () -> new Symbol(
                null,
                SymbolKind.VARIABLE,
                DataType.OSSO,
                1, 1
            )
        );
    }
}
