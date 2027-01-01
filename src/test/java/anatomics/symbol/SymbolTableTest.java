
package anatomics.symbol;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class SymbolTableTest {

    private SymbolTable table;

    @BeforeEach
    void setUp() {

        table = new SymbolTable();
    }

    private Symbol variable(String name, DataType type) {

        return new Symbol(
            name,
            SymbolKind.VARIABLE,
            type,
            1, 1
        );
    }

    @Test
    void deveInicializarTabelaVazia() {

        assertEquals(0, table.size());
        assertTrue(table.getCurrentScope().isGlobal());
        assertSame(
            table.getGlobalScope(),
            table.getCurrentScope()
        );
    }

    @Test
    void deveEntrarEmNovoEscopo() {

        Scope local = table.enterScope("main");

        assertEquals("main", local.getName());
        assertSame(local, table.getCurrentScope());
        assertSame(table.getGlobalScope(), local.getParent());
    }

    @Test
    void deveRetornarAoEscopoPai() {

        Scope local = table.enterScope("main");

        table.enterBlock();
        table.exitScope();

        assertSame(local, table.getCurrentScope());

        table.exitScope();

        assertSame(
            table.getGlobalScope(),
            table.getCurrentScope()
        );
    }

    @Test
    void naoDeveSairDoEscopoGlobal() {

        assertThrows(
            IllegalStateException.class,
            () -> table.exitScope()
        );
    }

    @Test
    void deveGerarNomesDistintosParaBlocos() {

        table.enterScope("main");

        Scope first = table.enterBlock();

        table.exitScope();

        Scope second = table.enterBlock();

        assertEquals("bloco_1", first.getName());
        assertEquals("bloco_2", second.getName());
        assertNotEquals(first.getName(), second.getName());
    }

    @Test
    void deveRegistrarSimboloLocal() {

        table.enterScope("main");

        Symbol symbol = variable("x", DataType.OSSO);

        assertTrue(table.define(symbol));
        assertSame(symbol, table.resolveLocal("x"));
        assertNull(table.resolveGlobal("x"));
    }

    @Test
    void deveRegistrarSimboloGlobal() {

        table.enterScope("main");

        Symbol function = new Symbol(
            "calcular",
            SymbolKind.FUNCTION,
            DataType.OSSO,
            1, 1
        );

        assertTrue(table.defineGlobal(function));
        assertSame(function, table.resolveGlobal("calcular"));
        assertSame(function, table.resolve("calcular"));
        assertNull(table.resolveLocal("calcular"));
    }

    @Test
    void deveRejeitarSimboloDuplicado() {

        table.enterScope("main");

        assertTrue(table.define(variable("x", DataType.OSSO)));

        assertFalse(
            table.define(variable("x", DataType.NERVO))
        );

        assertEquals(1, table.size());
    }

    @Test
    void devePreservarSimbolosAoSairDoEscopo() {

        table.enterScope("main");

        Symbol symbol = variable("x", DataType.OSSO);

        table.define(symbol);
        table.exitScope();

        assertNull(table.resolve("x"));
        assertEquals(1, table.size());
        assertTrue(table.getAllSymbols().contains(symbol));
    }

    @Test
    void deveResolverSimboloAncestral() {

        table.enterScope("main");

        Symbol symbol = variable("x", DataType.OSSO);

        table.define(symbol);

        table.enterBlock();

        assertSame(symbol, table.resolve("x"));
        assertNull(table.resolveLocal("x"));
    }

    @Test
    void deveRecuperarTodosOsEscopos() {

        table.enterScope("main");
        table.enterBlock();

        table.exitScope();
        table.exitScope();

        table.enterScope("calcular");

        assertEquals(4, table.getAllScopes().size());
    }

    @Test
    void deveContabilizarTodosOsSimbolos() {

        table.defineGlobal(new Symbol(
            "main",
            SymbolKind.FUNCTION,
            DataType.OSSO,
            1, 1
        ));

        table.enterScope("main");

        table.define(variable("x", DataType.OSSO));
        table.define(variable("y", DataType.NERVO));

        table.enterBlock();

        table.define(variable("z", DataType.OSSO));

        assertEquals(4, table.size());
        assertEquals(4, table.getAllSymbols().size());
    }
}
