package anatomics.symbol;

public enum DataType {

    OSSO("osso"),
    NERVO("nervo"),
    VOID("sem retorno");

    private final String name;

    DataType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
