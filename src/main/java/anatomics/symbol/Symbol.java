
package anatomics.symbol;

import java.util.List;
import java.util.Objects;

public class Symbol {

    private final String name;
    private final SymbolKind kind;
    private final DataType type;
    private final int line;
    private final int column;
    private final List<DataType> parameterTypes;

    // Construtor para variaveis e parametros
    public Symbol(
            String name,
            SymbolKind kind,
            DataType type,
            int line,
            int column) {

        this(name, kind, type, line, column, List.of());
    }

    // Construtor completo
    public Symbol(
            String name,
            SymbolKind kind,
            DataType type,
            int line,
            int column,
            List<DataType> parameterTypes) {

        this.name = Objects.requireNonNull(name);
        this.kind = Objects.requireNonNull(kind);
        this.type = Objects.requireNonNull(type);
        this.line = line;
        this.column = column;
        this.parameterTypes = List.copyOf(parameterTypes);
    }

    public String getName() {
        return name;
    }

    public SymbolKind getKind() {
        return kind;
    }

    public DataType getType() {
        return type;
    }

    public int getLine() {
        return line;
    }

    public int getColumn() {
        return column;
    }

    public List<DataType> getParameterTypes() {
        return parameterTypes;
    }

    public boolean isCallable() {

        return kind == SymbolKind.FUNCTION ||
               kind == SymbolKind.PROCEDURE;
    }

    @Override
    public String toString() {

        return "Symbol{" +
                "name='" + name + '\'' +
                ", kind=" + kind +
                ", type=" + type +
                ", line=" + line +
                ", column=" + column +
                ", parameterTypes=" + parameterTypes +
                '}';
    }
}
