
package anatomics.parser;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import anatomics.lexer.Lexer;
import anatomics.symbol.DataType;
import anatomics.symbol.Scope;
import anatomics.symbol.Symbol;
import anatomics.symbol.SymbolKind;
import anatomics.symbol.SymbolTable;

class ParserSymbolTableTest {

    private Parser analisar(String source) {

        Lexer lexer = new Lexer(source);

        Parser parser = new Parser(lexer.tokenize());

        parser.parse();

        return parser;
    }

    private Scope localizarEscopo(
            SymbolTable table, String name) {

        return table.getAllScopes()
            .stream()
            .filter(s -> s.getQualifiedName().equals(name))
            .findFirst()
            .orElseThrow();
    }

    @Test
    void deveRegistrarFuncao() {

        Parser parser = analisar("""
            orgao osso main() {
                retorna 0;
            }
            """);

        Symbol symbol = parser.getSymbolTable()
            .resolveGlobal("main");

        assertNotNull(symbol);
        assertEquals(SymbolKind.FUNCTION, symbol.getKind());
        assertEquals(DataType.OSSO, symbol.getType());
        assertTrue(symbol.getParameterTypes().isEmpty());
    }

    @Test
    void deveRegistrarProcedimento() {

        Parser parser = analisar("""
            musculo apresentar() {
                expressa("Ola");
            }
            """);

        Symbol symbol = parser.getSymbolTable()
            .resolveGlobal("apresentar");

        assertNotNull(symbol);
        assertEquals(SymbolKind.PROCEDURE, symbol.getKind());
        assertEquals(DataType.VOID, symbol.getType());
    }

    @Test
    void deveRegistrarAssinaturaDaFuncao() {

        Parser parser = analisar("""
            orgao nervo verificar(osso a, nervo b) {
                retorna b;
            }
            """);

        Symbol symbol = parser.getSymbolTable()
            .resolveGlobal("verificar");

        assertEquals(DataType.NERVO, symbol.getType());

        assertEquals(
            List.of(DataType.OSSO, DataType.NERVO),
            symbol.getParameterTypes()
        );
    }

    @Test
    void deveRegistrarParametros() {

        Parser parser = analisar("""
            orgao osso calcular(osso a, osso b) {
                retorna a + b;
            }
            """);

        Scope scope = localizarEscopo(
            parser.getSymbolTable(),
            "global::calcular"
        );

        assertEquals(2, scope.getSymbols().size());

        assertEquals(
            SymbolKind.PARAMETER,
            scope.resolveLocal("a").getKind()
        );

        assertEquals(
            DataType.OSSO,
            scope.resolveLocal("b").getType()
        );
    }

    @Test
    void deveRegistrarVariaveisLocais() {

        Parser parser = analisar("""
            orgao osso main() {
                osso quantidade;
                nervo resposta;
                retorna 0;
            }
            """);

        Scope scope = localizarEscopo(
            parser.getSymbolTable(),
            "global::main"
        );

        assertEquals(
            DataType.OSSO,
            scope.resolveLocal("quantidade").getType()
        );

        assertEquals(
            DataType.NERVO,
            scope.resolveLocal("resposta").getType()
        );

        assertEquals(
            SymbolKind.VARIABLE,
            scope.resolveLocal("quantidade").getKind()
        );
    }

    @Test
    void deveCriarEscoposParaSeESenao() {

        Parser parser = analisar("""
            orgao osso main() {
                se (contrai) {
                    osso x;
                } senao {
                    nervo y;
                }
                retorna 0;
            }
            """);

        SymbolTable table = parser.getSymbolTable();

        Scope first = localizarEscopo(
            table, "global::main::bloco_1"
        );

        Scope second = localizarEscopo(
            table, "global::main::bloco_2"
        );

        assertNotNull(first.resolveLocal("x"));
        assertNotNull(second.resolveLocal("y"));

        assertNull(first.resolve("y"));
        assertNull(second.resolve("x"));
    }

    @Test
    void deveCriarEscopoParaCiclo() {

        Parser parser = analisar("""
            orgao osso main() {
                ciclo (contrai) {
                    osso contador;
                    rompe;
                }
                retorna 0;
            }
            """);

        Scope scope = localizarEscopo(
            parser.getSymbolTable(),
            "global::main::bloco_1"
        );

        assertNotNull(scope.resolveLocal("contador"));

        assertNull(
            scope.getParent().resolve("contador")
        );
    }

    @Test
    void deveCriarEscoposAninhados() {

        Parser parser = analisar("""
            orgao osso main() {
                osso x;

                se (contrai) {
                    osso y;

                    ciclo (contrai) {
                        osso z;
                        rompe;
                    }
                }

                retorna 0;
            }
            """);

        Scope scope = localizarEscopo(
            parser.getSymbolTable(),
            "global::main::bloco_1::bloco_2"
        );

        assertNotNull(scope.resolve("x"));
        assertNotNull(scope.resolve("y"));
        assertNotNull(scope.resolveLocal("z"));

        assertEquals(
            4,
            parser.getSymbolTable().getAllScopes().size()
        );
    }

    @Test
    void devePermitirShadowing() {

        Parser parser = analisar("""
            orgao osso main() {
                osso x;

                se (contrai) {
                    nervo x;
                }

                retorna 0;
            }
            """);

        SymbolTable table = parser.getSymbolTable();

        Scope local = localizarEscopo(
            table, "global::main"
        );

        Scope block = localizarEscopo(
            table, "global::main::bloco_1"
        );

        assertEquals(
            DataType.OSSO,
            local.resolve("x").getType()
        );

        assertEquals(
            DataType.NERVO,
            block.resolve("x").getType()
        );

        assertTrue(
            parser.getDuplicateDeclarations().isEmpty()
        );
    }

    @Test
    void deveIdentificarVariavelDuplicada() {

        Parser parser = analisar("""
            orgao osso main() {
                osso x;
                nervo x;
                retorna 0;
            }
            """);

        assertEquals(
            1,
            parser.getDuplicateDeclarations().size()
        );

        assertEquals(
            "x",
            parser.getDuplicateDeclarations().get(0).getName()
        );

        Scope scope = localizarEscopo(
            parser.getSymbolTable(),
            "global::main"
        );

        assertEquals(
            DataType.OSSO,
            scope.resolveLocal("x").getType()
        );
    }

    @Test
    void deveIdentificarParametroDuplicado() {

        Parser parser = analisar("""
            orgao osso calcular(osso a, nervo a) {
                retorna 0;
            }
            """);

        assertEquals(
            1,
            parser.getDuplicateDeclarations().size()
        );

        assertEquals(
            SymbolKind.PARAMETER,
            parser.getDuplicateDeclarations().get(0).getKind()
        );
    }

    @Test
    void deveIdentificarConflitoEntreParametroEVariavel() {

        Parser parser = analisar("""
            orgao osso calcular(osso a) {
                nervo a;
                retorna 0;
            }
            """);

        assertEquals(
            1,
            parser.getDuplicateDeclarations().size()
        );

        assertEquals(
            SymbolKind.VARIABLE,
            parser.getDuplicateDeclarations().get(0).getKind()
        );
    }

    @Test
    void deveIdentificarRotinaDuplicada() {

        Parser parser = analisar("""
            musculo apresentar() {
            }

            orgao osso apresentar() {
                retorna 0;
            }
            """);

        assertEquals(
            1,
            parser.getDuplicateDeclarations().size()
        );

        assertEquals(
            SymbolKind.PROCEDURE,
            parser.getSymbolTable()
                .resolveGlobal("apresentar").getKind()
        );
    }

    @Test
    void deveRegistrarLinhaEColuna() {

        Parser parser = analisar("""
            orgao osso main() {
                osso quantidade;
                retorna 0;
            }
            """);

        Scope scope = localizarEscopo(
            parser.getSymbolTable(),
            "global::main"
        );

        Symbol symbol = scope.resolveLocal("quantidade");

        assertEquals(2, symbol.getLine());
        assertEquals(10, symbol.getColumn());
    }

    @Test
    void deveRetornarAoEscopoGlobal() {

        Parser parser = analisar("""
            orgao osso main() {
                se (contrai) {
                    osso x;
                }
                retorna 0;
            }
            """);

        SymbolTable table = parser.getSymbolTable();

        assertSame(
            table.getGlobalScope(),
            table.getCurrentScope()
        );
    }

    @Test
    void deveRestaurarEscopoAposErroSintatico() {

        Lexer lexer = new Lexer("""
            orgao osso main() {
                se (contrai) {
                    osso x
                }
                retorna 0;
            }
            """);

        Parser parser = new Parser(lexer.tokenize());

        assertThrows(
            SyntaxException.class,
            parser::parse
        );

        assertTrue(
            parser.getSymbolTable()
                .getCurrentScope().isGlobal()
        );
    }
}
