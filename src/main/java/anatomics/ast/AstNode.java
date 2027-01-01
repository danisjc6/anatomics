
package anatomics.ast;

/**
 * Interface fundamental dos nós da
 * Árvore Sintática Abstrata do Anatomics.
 */
public interface AstNode {

    /**
     * Retorna a posição de origem do nó
     * no código-fonte.
     */
    SourcePosition position();
}
