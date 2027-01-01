
package anatomics.symbol;

import java.util.stream.Collectors;

public final class SymbolTablePrinter {

    private SymbolTablePrinter() {
    }

    public static void print(SymbolTable table) {

        System.out.println(
            "\n========================================"
        );

        System.out.println("          TABELA DE SIMBOLOS");

        System.out.println(
            "========================================"
        );

        for (Scope scope : table.getAllScopes()) {

            printScope(scope);
        }

        System.out.println(
            "\nTotal de escopos: " +
            table.getAllScopes().size()
        );

        System.out.println(
            "Total de simbolos: " + table.size()
        );
    }

    private static void printScope(Scope scope) {

        System.out.println(
            "\nEscopo: " + scope.getQualifiedName()
        );

        if (scope.getSymbols().isEmpty()) {

            System.out.println(
                "  Nenhum simbolo declarado."
            );

            return;
        }

        String format =
            "%-20s %-15s %-15s %-8s %-8s %s%n";

        System.out.printf(
            format,
            "Identificador",
            "Categoria",
            "Tipo",
            "Linha",
            "Coluna",
            "Parametros"
        );

        System.out.println("-".repeat(95));

        for (Symbol symbol : scope.getSymbols()) {

            System.out.printf(
                format,
                symbol.getName(),
                symbol.getKind(),
                symbol.getType(),
                symbol.getLine(),
                symbol.getColumn(),
                formatParameters(symbol)
            );
        }
    }

    private static String formatParameters(
            Symbol symbol) {

        if (!symbol.isCallable()) {

            return "-";
        }

        return symbol.getParameterTypes()
            .stream()
            .map(DataType::getName)
            .collect(
                Collectors.joining(", ", "(", ")")
            );
    }
}
