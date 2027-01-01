
package anatomics.symbol;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class Scope {

    private final String name;
    private final Scope parent;

    private final Map<String, Symbol> symbols;
    private final List<Scope> children;

    public Scope(String name, Scope parent) {

        this.name = Objects.requireNonNull(name);
        this.parent = parent;

        this.symbols = new LinkedHashMap<>();
        this.children = new ArrayList<>();

        if (parent != null) {
            parent.children.add(this);
        }
    }

    public String getName() {
        return name;
    }

    public Scope getParent() {
        return parent;
    }

    public List<Scope> getChildren() {
        return List.copyOf(children);
    }

    public List<Symbol> getSymbols() {
        return List.copyOf(symbols.values());
    }

    public boolean isGlobal() {
        return parent == null;
    }

    // Registra um simbolo no escopo atual
    public boolean define(Symbol symbol) {

        Objects.requireNonNull(symbol);

        if (symbols.containsKey(symbol.getName())) {
            return false;
        }

        symbols.put(symbol.getName(), symbol);

        return true;
    }

    // Busca somente no escopo atual
    public Symbol resolveLocal(String name) {

        return symbols.get(name);
    }

    // Busca no escopo atual e nos escopos ancestrais
    public Symbol resolve(String name) {

        Symbol symbol = resolveLocal(name);

        if (symbol != null) {
            return symbol;
        }

        if (parent != null) {
            return parent.resolve(name);
        }

        return null;
    }

    // Retorna o caminho hierarquico do escopo
    public String getQualifiedName() {

        if (parent == null) {
            return name;
        }

        return parent.getQualifiedName() + "::" + name;
    }

    @Override
    public String toString() {

        return getQualifiedName();
    }
}
