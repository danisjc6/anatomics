
package anatomics.ast;

import java.util.Objects;

import anatomics.ast.declaration.Declaration;
import anatomics.ast.declaration.FunctionDeclaration;
import anatomics.ast.declaration.ProcedureDeclaration;
import anatomics.ast.expression.BinaryExpression;
import anatomics.ast.expression.BooleanLiteral;
import anatomics.ast.expression.CallExpression;
import anatomics.ast.expression.Expression;
import anatomics.ast.expression.IdentifierExpression;
import anatomics.ast.expression.IntegerLiteral;
import anatomics.ast.expression.StringLiteral;
import anatomics.ast.expression.UnaryExpression;
import anatomics.ast.statement.Assignment;
import anatomics.ast.statement.Block;
import anatomics.ast.statement.BreakStatement;
import anatomics.ast.statement.CallStatement;
import anatomics.ast.statement.ContinueStatement;
import anatomics.ast.statement.IfStatement;
import anatomics.ast.statement.PrintStatement;
import anatomics.ast.statement.ReturnStatement;
import anatomics.ast.statement.Statement;
import anatomics.ast.statement.VariableDeclaration;
import anatomics.ast.statement.WhileStatement;

public final class AstPrinter {

    private AstPrinter() {
    }

    // Exibe a AST no terminal
    public static void print(Program program) {
        System.out.print(format(program));
    }

    // Retorna a representacao textual da AST
    public static String format(Program program) {
        Objects.requireNonNull(program, "Programa obrigatorio");

        StringBuilder output = new StringBuilder();

        appendNode(output, program, 0);

        return output.toString();
    }

    // Percorre recursivamente os nos da AST
    private static void appendNode(
            StringBuilder output,
            AstNode node,
            int depth) {

        switch (node) {

            case Program program -> {
                appendLine(output, depth, "Program", program);

                for (Declaration declaration :
                        program.declarations()) {
                    appendNode(output, declaration, depth + 1);
                }
            }

            case FunctionDeclaration function -> {
                appendLine(
                    output,
                    depth,
                    "FunctionDeclaration: "
                        + function.name()
                        + " : "
                        + function.returnType().getName(),
                    function
                );

                appendLabel(output, depth + 1, "Parameters");

                for (Parameter parameter : function.parameters()) {
                    appendNode(output, parameter, depth + 2);
                }

                appendNode(output, function.body(), depth + 1);
            }

            case ProcedureDeclaration procedure -> {
                appendLine(
                    output,
                    depth,
                    "ProcedureDeclaration: " + procedure.name(),
                    procedure
                );

                appendLabel(output, depth + 1, "Parameters");

                for (Parameter parameter : procedure.parameters()) {
                    appendNode(output, parameter, depth + 2);
                }

                appendNode(output, procedure.body(), depth + 1);
            }

            case Parameter parameter -> {
                appendLine(
                    output,
                    depth,
                    "Parameter: "
                        + parameter.type().getName()
                        + " "
                        + parameter.name(),
                    parameter
                );
            }

            case Block block -> {
                appendLine(output, depth, "Block", block);

                for (Statement statement : block.statements()) {
                    appendNode(output, statement, depth + 1);
                }
            }

            case VariableDeclaration variable -> {
                appendLine(
                    output,
                    depth,
                    "VariableDeclaration: "
                        + variable.type().getName()
                        + " "
                        + variable.name(),
                    variable
                );
            }

            case Assignment assignment -> {
                appendLine(
                    output,
                    depth,
                    "Assignment",
                    assignment
                );

                appendLabel(output, depth + 1, "Target");
                appendNode(
                    output,
                    assignment.target(),
                    depth + 2
                );

                appendLabel(output, depth + 1, "Value");
                appendNode(
                    output,
                    assignment.value(),
                    depth + 2
                );
            }

            case CallStatement statement -> {
                appendLine(
                    output,
                    depth,
                    "CallStatement",
                    statement
                );

                appendNode(output, statement.call(), depth + 1);
            }

            case IfStatement statement -> {
                appendLine(
                    output,
                    depth,
                    "IfStatement",
                    statement
                );

                appendLabel(output, depth + 1, "Condition");

                appendNode(
                    output,
                    statement.condition(),
                    depth + 2
                );

                appendLabel(output, depth + 1, "Then");

                appendNode(
                    output,
                    statement.thenBlock(),
                    depth + 2
                );

                statement.elseBlock().ifPresent(block -> {
                    appendLabel(output, depth + 1, "Else");
                    appendNode(output, block, depth + 2);
                });
            }

            case WhileStatement statement -> {
                appendLine(
                    output,
                    depth,
                    "WhileStatement",
                    statement
                );

                appendLabel(output, depth + 1, "Condition");

                appendNode(
                    output,
                    statement.condition(),
                    depth + 2
                );

                appendLabel(output, depth + 1, "Body");

                appendNode(
                    output,
                    statement.body(),
                    depth + 2
                );
            }

            case ReturnStatement statement -> {
                appendLine(
                    output,
                    depth,
                    "ReturnStatement",
                    statement
                );

                statement.value().ifPresent(value ->
                    appendNode(output, value, depth + 1)
                );
            }

            case BreakStatement statement -> {
                appendLine(
                    output,
                    depth,
                    "BreakStatement",
                    statement
                );
            }

            case ContinueStatement statement -> {
                appendLine(
                    output,
                    depth,
                    "ContinueStatement",
                    statement
                );
            }

            case PrintStatement statement -> {
                appendLine(
                    output,
                    depth,
                    "PrintStatement",
                    statement
                );

                appendNode(output, statement.value(), depth + 1);
            }

            case IntegerLiteral literal -> {
                appendLine(
                    output,
                    depth,
                    "IntegerLiteral: " + literal.value(),
                    literal
                );
            }

            case BooleanLiteral literal -> {
                appendLine(
                    output,
                    depth,
                    "BooleanLiteral: "
                        + (literal.value() ? "contrai" : "relaxa"),
                    literal
                );
            }

            case StringLiteral literal -> {
                appendLine(
                    output,
                    depth,
                    "StringLiteral: \"" + literal.value() + "\"",
                    literal
                );
            }

            case IdentifierExpression identifier -> {
                appendLine(
                    output,
                    depth,
                    "IdentifierExpression: " + identifier.name(),
                    identifier
                );
            }

            case BinaryExpression expression -> {
                appendLine(
                    output,
                    depth,
                    "BinaryExpression: "
                        + operatorText(expression.operator()),
                    expression
                );

                appendNode(output, expression.left(), depth + 1);
                appendNode(output, expression.right(), depth + 1);
            }

            case UnaryExpression expression -> {
                appendLine(
                    output,
                    depth,
                    "UnaryExpression: "
                        + operatorText(expression.operator()),
                    expression
                );

                appendNode(
                    output,
                    expression.operand(),
                    depth + 1
                );
            }

            case CallExpression expression -> {
                appendLine(
                    output,
                    depth,
                    "CallExpression: " + expression.name(),
                    expression
                );

                appendLabel(output, depth + 1, "Arguments");

                for (Expression argument : expression.arguments()) {
                    appendNode(output, argument, depth + 2);
                }
            }

            default -> throw new IllegalArgumentException(
                "No AST nao suportado: "
                    + node.getClass().getSimpleName()
            );
        }
    }

    // Adiciona uma linha contendo um no e sua posicao
    private static void appendLine(
            StringBuilder output,
            int depth,
            String label,
            AstNode node) {

        output.append("  ".repeat(depth))
              .append(label)
              .append(" [")
              .append(node.position().line())
              .append(":")
              .append(node.position().column())
              .append("]")
              .append("\n");
    }

    // Adiciona um rotulo estrutural
    private static void appendLabel(
            StringBuilder output,
            int depth,
            String label) {

        output.append("  ".repeat(depth))
              .append(label)
              .append("\n");
    }

    // Converte os operadores em sua representacao original
    private static String operatorText(
            anatomics.lexer.TokenType operator) {

        return switch (operator) {
            case PLUS -> "+";
            case MINUS -> "-";
            case MULTIPLY -> "*";
            case DIVIDE -> "/";
            case EQUAL -> "==";
            case NOT_EQUAL -> "!=";
            case GREATER -> ">";
            case GREATER_EQUAL -> ">=";
            case LESS -> "<";
            case LESS_EQUAL -> "<=";

            default -> throw new IllegalArgumentException(
                "Operador nao suportado: " + operator
            );
        };
    }
}
