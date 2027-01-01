package anatomics.parser;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import anatomics.ast.Parameter;
import anatomics.ast.Program;
import anatomics.ast.SourcePosition;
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
import anatomics.lexer.Token;
import anatomics.lexer.TokenType;
import anatomics.symbol.DataType;
import anatomics.symbol.Scope;
import anatomics.symbol.Symbol;
import anatomics.symbol.SymbolKind;
import anatomics.symbol.SymbolTable;
public class Parser {
    private final List<Token> tokens;
private int current = 0;
private final SymbolTable symbolTable;
private final Map<Block, Scope> blockScopes =
    new IdentityHashMap<>();
private final List<Symbol> duplicateDeclarations =
    new ArrayList<>();
public Parser(List<Token> tokens) {
    this.tokens = tokens;
    this.symbolTable = new SymbolTable();
}
public SymbolTable getSymbolTable() {
    return symbolTable;
}
public List<Symbol> getDuplicateDeclarations() {
    return List.copyOf(duplicateDeclarations);
}
public Map<Block, Scope> getBlockScopes() {
    return Collections.unmodifiableMap(blockScopes);
}
public Scope getScope(Block block) {
    return blockScopes.get(block);
}
    // Inicia a analise sintatica e retorna a AST
    public Program parse() {
        return programa();
    }
    // <Programa> ::= <ListaDecl> "EOF"
    private Program programa() {
        SourcePosition position = SourcePosition.from(peek());
        List<Declaration> declarations = listaDecl();
        consume(TokenType.EOF);
        return new Program(declarations, position);
    }
    // <ListaDecl> ::= <Decl> <ListaDecl> | epsilon
    private List<Declaration> listaDecl() {
        List<Declaration> declarations = new ArrayList<>();
        while (check(TokenType.ORGAO) ||
               check(TokenType.MUSCULO)) {
            declarations.add(decl());
        }
        return declarations;
    }
    // Declaracao de funcao ou procedimento
    private Declaration decl() {
        SymbolKind kind;
        DataType returnType;
        if (match(TokenType.ORGAO)) {
            kind = SymbolKind.FUNCTION;
            returnType = tipo();
        } else if (match(TokenType.MUSCULO)) {
            kind = SymbolKind.PROCEDURE;
            returnType = DataType.VOID;
        } else {
            throw error(
                "Esperada declaracao de orgao ou musculo"
            );
        }
        Token identifier = consume(TokenType.ID);
        SourcePosition position =
            SourcePosition.from(identifier);
        consume(TokenType.LPAREN);
        symbolTable.enterScope(identifier.getLexeme());
        try {
            List<Parameter> parameters = paramsOpt();
            consume(TokenType.RPAREN);
            List<DataType> parameterTypes = parameters
                .stream()
                .map(Parameter::type)
                .toList();
            Symbol routine = new Symbol(
                identifier.getLexeme(),
                kind,
                returnType,
                identifier.getLine(),
                identifier.getColumn(),
                parameterTypes
            );
            if (!symbolTable.defineGlobal(routine)) {
                duplicateDeclarations.add(routine);
            }
            Block body = blocoPrincipal();
            if (kind == SymbolKind.FUNCTION) {
                return new FunctionDeclaration(
                    returnType,
                    identifier.getLexeme(),
                    parameters,
                    body,
                    position
                );
            }
            return new ProcedureDeclaration(
                identifier.getLexeme(),
                parameters,
                body,
                position
            );
        } finally {
            symbolTable.exitScope();
        }
    }
    // <Tipo> ::= "osso" | "nervo"
    private DataType tipo() {
        if (match(TokenType.OSSO)) {
            return DataType.OSSO;
        }
        if (match(TokenType.NERVO)) {
            return DataType.NERVO;
        }
        throw error("Esperado tipo osso ou nervo");
    }
    // <ParamsOpt> ::= <Params> | epsilon
    private List<Parameter> paramsOpt() {
        List<Parameter> parameters = new ArrayList<>();
        if (check(TokenType.OSSO) ||
            check(TokenType.NERVO)) {
            params(parameters);
        }
        return parameters;
    }
    // <Params> ::= <Tipo> "ID" <ParamsResto>
    private void params(List<Parameter> parameters) {
        registrarParametro(parameters);
        paramsResto(parameters);
    }
    // <ParamsResto> ::= "," <Tipo> "ID"
    //                  <ParamsResto> | epsilon
    private void paramsResto(List<Parameter> parameters) {
        while (match(TokenType.COMMA)) {
            registrarParametro(parameters);
        }
    }
    // Registra um parametro na tabela de simbolos
    // e cria seu no correspondente na AST
    private void registrarParametro(List<Parameter> parameters) {
        DataType type = tipo();
        Token identifier = consume(TokenType.ID);
        Symbol parameter = new Symbol(
            identifier.getLexeme(),
            SymbolKind.PARAMETER,
            type,
            identifier.getLine(),
            identifier.getColumn()
        );
        if (!symbolTable.define(parameter)) {
            duplicateDeclarations.add(parameter);
        }
        parameters.add(
            new Parameter(
                type,
                identifier.getLexeme(),
                SourcePosition.from(identifier)
            )
        );
    }
    // Corpo principal de uma funcao ou procedimento
    private Block blocoPrincipal() {
        Token opening = consume(TokenType.LBRACE);
        Scope scope = symbolTable.getCurrentScope();
        List<Statement> statements = listaComandos();
        consume(TokenType.RBRACE);
        Block block = new Block(
            statements,
            SourcePosition.from(opening)
        );
        blockScopes.put(block, scope);
        return block;
    }
    // Bloco interno com escopo proprio
    private Block bloco() {
        Token opening = consume(TokenType.LBRACE);
        Scope scope = symbolTable.enterBlock();
        try {
            List<Statement> statements = listaComandos();
            consume(TokenType.RBRACE);
            Block block = new Block(
                statements,
                SourcePosition.from(opening)
            );
            blockScopes.put(block, scope);
            return block;
        } finally {
            symbolTable.exitScope();
        }
    }
    // <ListaComandos> ::= <Comando>
    //                    <ListaComandos> | epsilon
    private List<Statement> listaComandos() {
        List<Statement> statements = new ArrayList<>();
        while (!check(TokenType.RBRACE) &&
               !isAtEnd()) {
            statements.add(comando());
        }
        return statements;
    }
    // <Comando>
    private Statement comando() {
        return switch (peek().getType()) {
            case OSSO, NERVO ->
                declaracaoVariavel();
            case ID -> {
                Token identifier = consume(TokenType.ID);
                yield comandoID(identifier);
            }
            case SE ->
                comandoSe();
            case CICLO ->
                comandoCiclo();
            case RETORNA ->
                comandoRetorna();
            case ROMPE ->
                comandoRompe();
            case SEGUE ->
                comandoSegue();
            case EXPRESSA ->
                comandoExpressa();
            case LBRACE ->
                bloco();
            default ->
                throw error("Comando invalido");
        };
    }
    // <Comando> ::= <Tipo> "ID" ";"
    // <Comando> ::= <Tipo> "ID" ";"
    private VariableDeclaration declaracaoVariavel() {
        DataType type = tipo();
        Token identifier = consume(TokenType.ID);
        consume(TokenType.SEMICOLON);
        Symbol variable = new Symbol(
            identifier.getLexeme(),
            SymbolKind.VARIABLE,
            type,
            identifier.getLine(),
            identifier.getColumn()
        );
        if (!symbolTable.define(variable)) {
            duplicateDeclarations.add(variable);
        }
        return new VariableDeclaration(
            type,
            identifier.getLexeme(),
            SourcePosition.from(identifier)
        );
    }
    // <ComandoID> ::= "=" <Expr> ";"
    //              | "(" <ArgsOpt> ")" ";"
    private Statement comandoID(Token identifier) {
        SourcePosition position =
            SourcePosition.from(identifier);
        if (match(TokenType.ASSIGN)) {
            Expression value = expr();
            consume(TokenType.SEMICOLON);
            IdentifierExpression target =
                new IdentifierExpression(
                    identifier.getLexeme(),
                    position
                );
            return new Assignment(
                target,
                value,
                position
            );
        } else if (match(TokenType.LPAREN)) {
            List<Expression> arguments = argsOpt();
            consume(TokenType.RPAREN);
            consume(TokenType.SEMICOLON);
            CallExpression call = new CallExpression(
                identifier.getLexeme(),
                arguments,
                position
            );
            return new CallStatement(
                call,
                position
            );
        } else {
            throw error(
                "Esperado '=' ou '(' apos identificador"
            );
        }
    }
    // <Comando> ::= "se" "(" <Expr> ")"
    //               <Bloco> <SenaoOpt>
    private IfStatement comandoSe() {
        Token keyword = consume(TokenType.SE);
        consume(TokenType.LPAREN);
        Expression condition = expr();
        consume(TokenType.RPAREN);
        Block thenBlock = bloco();
        Optional<Block> elseBlock = senaoOpt();
        return new IfStatement(
            condition,
            thenBlock,
            elseBlock,
            SourcePosition.from(keyword)
        );
    }
    // <SenaoOpt> ::= "senao" <Bloco> | epsilon
    private Optional<Block> senaoOpt() {
        if (match(TokenType.SENAO)) {
            return Optional.of(bloco());
        }
        return Optional.empty();
    }
    // <Comando> ::= "ciclo" "(" <Expr> ")" <Bloco>
    private WhileStatement comandoCiclo() {
        Token keyword = consume(TokenType.CICLO);
        consume(TokenType.LPAREN);
        Expression condition = expr();
        consume(TokenType.RPAREN);
        Block body = bloco();
        return new WhileStatement(
            condition,
            body,
            SourcePosition.from(keyword)
        );
    }
    // <Comando> ::= "retorna" <RetornoOpt> ";"
    private ReturnStatement comandoRetorna() {
        Token keyword = consume(TokenType.RETORNA);
        Optional<Expression> value = retornoOpt();
        consume(TokenType.SEMICOLON);
        return new ReturnStatement(
            value,
            SourcePosition.from(keyword)
        );
    }
    // <RetornoOpt> ::= <Expr> | epsilon
    private Optional<Expression> retornoOpt() {
        if (inicioExpressao()) {
            return Optional.of(expr());
        }
        return Optional.empty();
    }
    // <Comando> ::= "rompe" ";"
    private BreakStatement comandoRompe() {
        Token keyword = consume(TokenType.ROMPE);
        consume(TokenType.SEMICOLON);
        return new BreakStatement(
            SourcePosition.from(keyword)
        );
    }
    // <Comando> ::= "segue" ";"
    private ContinueStatement comandoSegue() {
        Token keyword = consume(TokenType.SEGUE);
        consume(TokenType.SEMICOLON);
        return new ContinueStatement(
            SourcePosition.from(keyword)
        );
    }
    // <Comando> ::= "expressa" "(" <Imprimivel> ")" ";"
    private PrintStatement comandoExpressa() {
        Token keyword = consume(TokenType.EXPRESSA);
        consume(TokenType.LPAREN);
        Expression value = imprimivel();
        consume(TokenType.RPAREN);
        consume(TokenType.SEMICOLON);
        return new PrintStatement(
            value,
            SourcePosition.from(keyword)
        );
    }
    // <Imprimivel> ::= "STRING" | <Expr>
    private Expression imprimivel() {
        if (check(TokenType.STRING)) {
            Token token = advance();
            String lexeme = token.getLexeme();
            String value = lexeme.substring(
                1, lexeme.length() - 1
            );
            return new StringLiteral(
                value,
                SourcePosition.from(token)
            );
        }
        return expr();
    }
    // <ArgsOpt> ::= <Args> | epsilon
    private List<Expression> argsOpt() {
        if (inicioExpressao()) {
            return args();
        }
        return List.of();
    }
    // <Args> ::= <Expr> <ArgsResto>
    private List<Expression> args() {
        List<Expression> arguments = new ArrayList<>();
        arguments.add(expr());
        argsResto(arguments);
        return arguments;
    }
    // <ArgsResto> ::= "," <Expr> <ArgsResto> | epsilon
    private void argsResto(List<Expression> arguments) {
        while (match(TokenType.COMMA)) {
            arguments.add(expr());
        }
    }
    // FIRST(<Expr>)
    private boolean inicioExpressao() {
        return check(TokenType.NUM) ||
               check(TokenType.CONTRAI) ||
               check(TokenType.RELAXA) ||
               check(TokenType.ID) ||
               check(TokenType.LPAREN) ||
               check(TokenType.MINUS);
    }
    // <Expr> ::= <ExprArit> <ExprRelOpt>
    private Expression expr() {
        Expression left = exprArit();
        return exprRelOpt(left);
    }
    // <ExprRelOpt> ::= <OpRel> <ExprArit> | epsilon
    private Expression exprRelOpt(Expression left) {
        if (inicioOperadorRelacional()) {
            Token operator = opRel();
            Expression right = exprArit();
            return new BinaryExpression(
                left,
                operator.getType(),
                right,
                SourcePosition.from(operator)
            );
        }
        return left;
    }
    // <OpRel> ::= "==" | "!=" | ">"
    //           | ">=" | "<" | "<="
    private Token opRel() {
        if (inicioOperadorRelacional()) {
            return advance();
        }
        throw error("Esperado operador relacional");
    }
    // FIRST(<OpRel>)
    private boolean inicioOperadorRelacional() {
        return check(TokenType.EQUAL) ||
               check(TokenType.NOT_EQUAL) ||
               check(TokenType.GREATER) ||
               check(TokenType.GREATER_EQUAL) ||
               check(TokenType.LESS) ||
               check(TokenType.LESS_EQUAL);
    }
    // <ExprArit> ::= <Termo> <ExprAritResto>
    private Expression exprArit() {
        Expression left = termo();
        return exprAritResto(left);
    }
    // <ExprAritResto> ::= "+" <Termo> <ExprAritResto>
    //                  | "-" <Termo> <ExprAritResto>
    //                  | epsilon
    private Expression exprAritResto(Expression left) {
        while (check(TokenType.PLUS) ||
               check(TokenType.MINUS)) {
            Token operator = advance();
            Expression right = termo();
            left = new BinaryExpression(
                left,
                operator.getType(),
                right,
                SourcePosition.from(operator)
            );
        }
        return left;
    }
    // <Termo> ::= <Unario> <TermoResto>
    private Expression termo() {
        Expression left = unario();
        return termoResto(left);
    }
    // <TermoResto> ::= "*" <Unario> <TermoResto>
    //               | "/" <Unario> <TermoResto>
    //               | epsilon
    private Expression termoResto(Expression left) {
        while (check(TokenType.MULTIPLY) ||
               check(TokenType.DIVIDE)) {
            Token operator = advance();
            Expression right = unario();
            left = new BinaryExpression(
                left,
                operator.getType(),
                right,
                SourcePosition.from(operator)
            );
        }
        return left;
    }
    // <Unario> ::= "-" <Unario> | <Fator>
    private Expression unario() {
        if (check(TokenType.MINUS)) {
            Token operator = advance();
            Expression operand = unario();
            return new UnaryExpression(
                operator.getType(),
                operand,
                SourcePosition.from(operator)
            );
        }
        return fator();
    }
    // <Fator> ::= "NUM"
    //           | "contrai"
    //           | "relaxa"
    //           | "ID" <FatorID>
    //           | "(" <Expr> ")"
    private Expression fator() {
        Token token = peek();
        switch (token.getType()) {
            case NUM -> {
                advance();
                return new IntegerLiteral(
                    token.getLexeme(),
                    SourcePosition.from(token)
                );
            }
            case CONTRAI -> {
                advance();
                return new BooleanLiteral(
                    true,
                    SourcePosition.from(token)
                );
            }
            case RELAXA -> {
                advance();
                return new BooleanLiteral(
                    false,
                    SourcePosition.from(token)
                );
            }
            case ID -> {
                advance();
                return fatorID(token);
            }
            case LPAREN -> {
                advance();
                Expression expression = expr();
                consume(TokenType.RPAREN);
                return expression;
            }
            default -> {
                throw error("Esperada expressao");
            }
        }
    }
    // <FatorID> ::= "(" <ArgsOpt> ")" | epsilon
    private Expression fatorID(Token identifier) {
        SourcePosition position =
            SourcePosition.from(identifier);
        if (match(TokenType.LPAREN)) {
            List<Expression> arguments = argsOpt();
            consume(TokenType.RPAREN);
            return new CallExpression(
                identifier.getLexeme(),
                arguments,
                position
            );
        }
        return new IdentifierExpression(
            identifier.getLexeme(),
            position
        );
    }
    // ========================================
    // METODOS AUXILIARES
    // ========================================
    // Verifica o tipo do token atual
    private boolean check(TokenType type) {
        return peek().getType() == type;
    }
    // Verifica e consome um dos tipos informados
    private boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (check(type)) {
                advance();
                return true;
            }
        }
        return false;
    }
    // Consome obrigatoriamente o token esperado
    private Token consume(TokenType type) {
        if (check(type)) {
            return advance();
        }
        throw error(
            "Esperado " + type +
            ", encontrado " + peek().getType() +
            " ('" + peek().getLexeme() + "')"
        );
    }
    // Retorna o token atual
    private Token peek() {
        return tokens.get(current);
    }
    // Consome o token atual
    private Token advance() {
        Token token = peek();
        if (!isAtEnd()) {
            current++;
        }
        return token;
    }
    // Verifica o fim da entrada
    private boolean isAtEnd() {
        return peek().getType() == TokenType.EOF;
    }
    // Cria uma excecao sintatica
    private SyntaxException error(String message) {
        return new SyntaxException(
            message, peek()
        );
    }
}