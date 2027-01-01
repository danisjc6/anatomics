
package anatomics.ast.declaration;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

import anatomics.ast.Parameter;
import anatomics.ast.SourcePosition;
import anatomics.ast.statement.Block;
import anatomics.symbol.DataType;

class DeclarationTest {

    private final SourcePosition position =
        new SourcePosition(1, 1);

    private final Block body =
        new Block(List.of(), position);

    @Test
    void deveCriarParametro() {
        Parameter parameter =
            new Parameter(DataType.OSSO, "a", position);

        assertEquals(DataType.OSSO, parameter.type());
        assertEquals("a", parameter.name());
        assertEquals(position, parameter.position());
    }

    @Test
    void deveRejeitarParametroVoid() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Parameter(
                DataType.VOID, "a", position
            )
        );
    }

    @Test
    void deveRejeitarNomeDeParametroVazio() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new Parameter(
                DataType.OSSO, "", position
            )
        );
    }

    @Test
    void deveCriarFuncaoSemParametros() {
        FunctionDeclaration function =
            new FunctionDeclaration(
                DataType.OSSO,
                "main",
                List.of(),
                body,
                position
            );

        assertEquals("main", function.name());
        assertEquals(DataType.OSSO, function.returnType());
        assertTrue(function.parameters().isEmpty());
        assertEquals(body, function.body());
    }

    @Test
    void deveCriarFuncaoComParametros() {
        Parameter first =
            new Parameter(DataType.OSSO, "a", position);

        Parameter second =
            new Parameter(DataType.OSSO, "b", position);

        FunctionDeclaration function =
            new FunctionDeclaration(
                DataType.OSSO,
                "somar",
                List.of(first, second),
                body,
                position
            );

        assertEquals("somar", function.name());
        assertEquals(
            List.of(first, second),
            function.parameters()
        );
    }

    @Test
    void deveCriarFuncaoComRetornoBooleano() {
        FunctionDeclaration function =
            new FunctionDeclaration(
                DataType.NERVO,
                "verificar",
                List.of(),
                body,
                position
            );

        assertEquals(DataType.NERVO, function.returnType());
    }

    @Test
    void deveRejeitarFuncaoVoid() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new FunctionDeclaration(
                DataType.VOID,
                "calcular",
                List.of(),
                body,
                position
            )
        );
    }

    @Test
    void deveRejeitarNomeDeFuncaoVazio() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new FunctionDeclaration(
                DataType.OSSO,
                "",
                List.of(),
                body,
                position
            )
        );
    }

    @Test
    void deveCriarProcedimentoSemParametros() {
        ProcedureDeclaration procedure =
            new ProcedureDeclaration(
                "apresentar",
                List.of(),
                body,
                position
            );

        assertEquals("apresentar", procedure.name());
        assertTrue(procedure.parameters().isEmpty());
        assertEquals(body, procedure.body());
    }

    @Test
    void deveCriarProcedimentoComParametros() {
        Parameter parameter = new Parameter(
            DataType.OSSO, "quantidade", position
        );

        ProcedureDeclaration procedure =
            new ProcedureDeclaration(
                "apresentar",
                List.of(parameter),
                body,
                position
            );

        assertEquals(
            List.of(parameter),
            procedure.parameters()
        );
    }

    @Test
    void deveRejeitarNomeDeProcedimentoVazio() {
        assertThrows(
            IllegalArgumentException.class,
            () -> new ProcedureDeclaration(
                "", List.of(), body, position
            )
        );
    }

    @Test
    void deveProtegerParametrosDaFuncao() {
        List<Parameter> parameters = new ArrayList<>();

        parameters.add(
            new Parameter(DataType.OSSO, "a", position)
        );

        FunctionDeclaration function =
            new FunctionDeclaration(
                DataType.OSSO,
                "somar",
                parameters,
                body,
                position
            );

        parameters.clear();

        assertEquals(1, function.parameters().size());

        assertThrows(
            UnsupportedOperationException.class,
            () -> function.parameters().clear()
        );
    }

    @Test
    void deveProtegerParametrosDoProcedimento() {
        List<Parameter> parameters = new ArrayList<>();

        parameters.add(
            new Parameter(DataType.OSSO, "a", position)
        );

        ProcedureDeclaration procedure =
            new ProcedureDeclaration(
                "apresentar",
                parameters,
                body,
                position
            );

        parameters.clear();

        assertEquals(1, procedure.parameters().size());

        assertThrows(
            UnsupportedOperationException.class,
            () -> procedure.parameters().clear()
        );
    }

    @Test
    void deveTratarDeclaracoesPolimorficamente() {
        Declaration function =
            new FunctionDeclaration(
                DataType.OSSO,
                "main",
                List.of(),
                body,
                position
            );

        Declaration procedure =
            new ProcedureDeclaration(
                "apresentar",
                List.of(),
                body,
                position
            );

        assertEquals("main", function.name());
        assertEquals("apresentar", procedure.name());

        assertEquals(body, function.body());
        assertEquals(body, procedure.body());
    }
}
