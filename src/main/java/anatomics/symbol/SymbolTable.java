
package anatomics.symbol;

import java.util.ArrayList;
import java.util.List;

public class SymbolTable {

    private final Scope globalScope;
    private Scope currentScope;

    private int blockCounter;

    public SymbolTable() {

        this.globalScope = new Scope("global", null);
        this.currentScope = globalScope;
        this.blockCounter = 0;
    }

    public Scope getGlobalScope() {
        return globalScope;
    }

    public Scope getCurrentScope() {
        return currentScope;
    }

    // Cria e entra em um novo escopo
    public Scope enterScope(String name) {

        currentScope = new Scope(name, currentScope);

        return currentScope;
    }

    // Cria um escopo para um bloco interno
    public Scope enterBlock() {

        blockCounter++;

        return enterScope("bloco_" + blockCounter);
    }

    // Retorna ao escopo pai
    public void exitScope() {

        if (currentScope.isGlobal()) {

            throw new IllegalStateException(
                "Nao e possivel sair do escopo global"
            );
        }

        currentScope = currentScope.getParent();
    }

    // Registra um simbolo no escopo atual
    public boolean define(Symbol symbol) {

        return currentScope.define(symbol);
    }

    // Registra um simbolo no escopo global
    public boolean defineGlobal(Symbol symbol) {

        return globalScope.define(symbol);
    }

    // Busca um simbolo considerando os ancestrais
    public Symbol resolve(String name) {

        return currentScope.resolve(name);
    }

    // Busca somente no escopo atual
    public Symbol resolveLocal(String name) {

        return currentScope.resolveLocal(name);
    }

    // Busca somente no escopo global
    public Symbol resolveGlobal(String name) {

        return globalScope.resolveLocal(name);
    }

    // Retorna todos os escopos da tabela
    public List<Scope> getAllScopes() {

        List<Scope> scopes = new ArrayList<>();

        collectScopes(globalScope, scopes);

        return List.copyOf(scopes);
    }

    // Percorre recursivamente a hierarquia de escopos
    private void collectScopes(
            Scope scope,
            List<Scope> scopes) {

        scopes.add(scope);

        for (Scope child : scope.getChildren()) {

            collectScopes(child, scopes);
        }
    }

    // Retorna todos os simbolos registrados
    public List<Symbol> getAllSymbols() {

        List<Symbol> symbols = new ArrayList<>();

        for (Scope scope : getAllScopes()) {

            symbols.addAll(scope.getSymbols());
        }

        return List.copyOf(symbols);
    }

    // Retorna a quantidade total de simbolos
    public int size() {

        return getAllSymbols().size();
    }
}
