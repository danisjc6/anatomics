
package anatomics.symbol;

public enum SymbolKind {

    VARIABLE("Variavel"),
    PARAMETER("Parametro"),
    FUNCTION("Funcao"),
    PROCEDURE("Procedimento");

    private final String description;

    SymbolKind(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public String toString() {
        return description;
    }
}
