
package anatomics.ast.declaration;

import java.util.List;
import java.util.Objects;

import anatomics.ast.Parameter;
import anatomics.ast.SourcePosition;
import anatomics.ast.statement.Block;

/**
 * Representa a declaração de um procedimento (musculo).
 */
public record ProcedureDeclaration(
    String name,
    List<Parameter> parameters,
    Block body,
    SourcePosition position
) implements Declaration {

    public ProcedureDeclaration {

        Objects.requireNonNull(name, "Nome obrigatorio");
        Objects.requireNonNull(parameters, "Parametros obrigatorios");
        Objects.requireNonNull(body, "Corpo obrigatorio");
        Objects.requireNonNull(position, "Posicao obrigatoria");

        if (name.isBlank()) {
            throw new IllegalArgumentException(
                "Nome do procedimento vazio"
            );
        }

        parameters = List.copyOf(parameters);
    }
}
