
package anatomics.symbol;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class ScopeTest {

    private Symbol variable(String name, DataType type) {

        return new Symbol(
            name,
            SymbolKind.VARIABLE,
            type,
            1, 1
        );
    }

    @Test
    void deveCriarEscopoGlobal() {

        Scope global = new Scope("global", null);

        assertTrue(global.isGlobal());
        assertNull(global.getParent());
        assertEquals("global", global.getName());
        assertTrue(global.getSymbols().isEmpty());
    }

    @Test
    void deveCriarEscopoFilho() {

        Scope global = new Scope("global", null);
        Scope local = new Scope("main", global);

        assertFalse(local.isGlobal());
        assertSame(global, local.getParent());
        assertTrue(global.getChildren().contains(local));
    }

    @Test
    void deveRegistrarSimbolo() {

        Scope scope = new Scope("main", null);

        Symbol symbol = variable("x", DataType.OSSO);

        assertTrue(scope.define(symbol));
        assertSame(symbol, scope.resolveLocal("x"));
    }

    @Test
    void deveRejeitarDeclaracaoDuplicada() {

        Scope scope = new Scope("main", null);

        Symbol original = variable("x", DataType.OSSO);

        assertTrue(scope.define(original));
        assertFalse(scope.define(variable("x", DataType.NERVO)));

        assertSame(original, scope.resolveLocal("x"));
        assertEquals(1, scope.getSymbols().size());
    }

    @Test
    void deveResolverSimboloDoEscopoPai() {

        Scope global = new Scope("global", null);
        Scope local = new Scope("main", global);
        Scope block = new Scope("bloco_1", local);

        Symbol symbol = variable("x", DataType.OSSO);

        local.define(symbol);

        assertSame(symbol, block.resolve("x"));
        assertNull(block.resolveLocal("x"));
    }

    @Test
    void devePermitirShadowing() {

        Scope global = new Scope("global", null);
        Scope local = new Scope("main", global);
        Scope block = new Scope("bloco_1", local);

        Symbol external = variable("x", DataType.OSSO);
        Symbol internal = variable("x", DataType.NERVO);

        local.define(external);
        block.define(internal);

        assertSame(internal, block.resolve("x"));
        assertSame(external, local.resolve("x"));
    }

    @Test
    void naoDeveResolverSimboloDeEscopoIrmao() {

        Scope global = new Scope("global", null);
        Scope first = new Scope("funcao1", global);
        Scope second = new Scope("funcao2", global);

        first.define(variable("x", DataType.OSSO));

        assertNull(second.resolve("x"));
        assertNull(global.resolve("x"));
    }

    @Test
    void deveGerarNomeQualificado() {

        Scope global = new Scope("global", null);
        Scope local = new Scope("main", global);
        Scope block = new Scope("bloco_1", local);

        assertEquals(
            "global::main::bloco_1",
            block.getQualifiedName()
        );
    }
}
