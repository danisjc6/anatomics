
package anatomics.ast.declaration;

import java.util.List;
import java.util.Objects;

import anatomics.ast.Parameter;
import anatomics.ast.SourcePosition;
import anatomics.ast.statement.Block;
import anatomics.symbol.DataType;

/**
 * Representa a declaração de uma função (orgao).
 */
public record FunctionDeclaration(
    DataType returnType,
    String name,
    List<Parameter> parameters,
    Block body,
    SourcePosition position
) implements Declaration {

    public FunctionDeclaration {

        Objects.requireNonNull(returnType, "Tipo de retorno obrigatorio");
        Objects.requireNonNull(name, "Nome obrigatorio");
        Objects.requireNonNull(parameters, "Parametros obrigatorios");
        Objects.requireNonNull(body, "Corpo obrigatorio");
        Objects.requireNonNull(position, "Posicao obrigatoria");

        if (returnType == DataType.VOID) {
            throw new IllegalArgumentException(
                "Funcao deve possuir tipo de retorno"
            );
        }

        if (name.isBlank()) {
            throw new IllegalArgumentException(
                "Nome da funcao vazio"
            );
        }

        parameters = List.copyOf(parameters);
    }
}