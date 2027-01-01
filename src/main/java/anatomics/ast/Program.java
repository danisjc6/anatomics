
package anatomics.ast;

import java.util.List;
import java.util.Objects;

import anatomics.ast.declaration.Declaration;

/**
 * Representa o programa completo e constitui
 * o nó raiz da Árvore Sintática Abstrata.
 */
public record Program(
    List<Declaration> declarations,
    SourcePosition position
) implements AstNode {

    public Program {

        Objects.requireNonNull(
            declarations,
            "Declaracoes obrigatorias"
        );

        Objects.requireNonNull(
            position,
            "Posicao obrigatoria"
        );

        declarations = List.copyOf(declarations);
    }
}
