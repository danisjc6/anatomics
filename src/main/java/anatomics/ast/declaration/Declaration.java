
package anatomics.ast.declaration;

import java.util.List;

import anatomics.ast.AstNode;
import anatomics.ast.Parameter;
import anatomics.ast.statement.Block;

/**
 * Interface comum das declarações de funções
 * e procedimentos da linguagem Anatomics.
 */
public interface Declaration extends AstNode {

    String name();

    List<Parameter> parameters();

    Block body();
}
