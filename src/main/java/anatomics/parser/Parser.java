
package anatomics.parser;

import java.util.List;

import anatomics.lexer.Token;
import anatomics.lexer.TokenType;

public class Parser {

    private final List<Token> tokens;
    private int current = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    // Inicia a analise sintatica
    public void parse() {
        programa();
    }

    // <Programa> ::= <ListaDecl> "EOF"
    private void programa() {

        listaDecl();

        consume(TokenType.EOF);
    }

    // <ListaDecl> ::= <Decl> <ListaDecl> | epsilon
    private void listaDecl() {

        while (check(TokenType.ORGAO) ||
               check(TokenType.MUSCULO)) {

            decl();
        }
    }

    // Declaracao de funcao ou procedimento
    private void decl() {

        if (match(TokenType.ORGAO)) {

            // Declaracao de funcao
            tipo();

            consume(TokenType.ID);
            consume(TokenType.LPAREN);

            paramsOpt();

            consume(TokenType.RPAREN);

            bloco();

        } else if (match(TokenType.MUSCULO)) {

            // Declaracao de procedimento
            consume(TokenType.ID);
            consume(TokenType.LPAREN);

            paramsOpt();

            consume(TokenType.RPAREN);

            bloco();

        } else {

            throw error(
                "Esperada declaracao de orgao ou musculo"
            );
        }
    }

    // <Tipo> ::= "osso" | "nervo"
    private void tipo() {

        if (match(TokenType.OSSO, TokenType.NERVO)) {
            return;
        }

        throw error("Esperado tipo osso ou nervo");
    }

    // <ParamsOpt> ::= <Params> | epsilon
    private void paramsOpt() {

        if (check(TokenType.OSSO) ||
            check(TokenType.NERVO)) {

            params();
        }
    }

    // <Params> ::= <Tipo> "ID" <ParamsResto>
    private void params() {

        tipo();

        consume(TokenType.ID);

        paramsResto();
    }

    // <ParamsResto> ::= "," <Tipo> "ID"
    //                  <ParamsResto> | epsilon
    private void paramsResto() {

        while (match(TokenType.COMMA)) {

            tipo();

            consume(TokenType.ID);
        }
    }

    // <Bloco> ::= "{" <ListaComandos> "}"
    private void bloco() {

        consume(TokenType.LBRACE);

        listaComandos();

        consume(TokenType.RBRACE);
    }

    // <ListaComandos> ::= <Comando>
    //                    <ListaComandos> | epsilon
    private void listaComandos() {

        while (!check(TokenType.RBRACE) &&
               !isAtEnd()) {

            comando();
        }
    }

   
    // <Comando>
    private void comando() {

        switch (peek().getType()) {

            case OSSO, NERVO ->
                declaracaoVariavel();

            case ID -> {
                consume(TokenType.ID);
                comandoID();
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
        }
    }

    // <Comando> ::= <Tipo> "ID" ";"
    private void declaracaoVariavel() {

        tipo();

        consume(TokenType.ID);

        consume(TokenType.SEMICOLON);
        
    }


    // <ComandoID> ::= "=" <Expr> ";"
    //              | "(" <ArgsOpt> ")" ";"
    private void comandoID() {

        if (match(TokenType.ASSIGN)) {

            expr();

            consume(TokenType.SEMICOLON);

        } else if (match(TokenType.LPAREN)) {

            argsOpt();

            consume(TokenType.RPAREN);
            consume(TokenType.SEMICOLON);

        } else {

            throw error(
                "Esperado '=' ou '(' apos identificador"
            );
        }
    }


    // <Comando> ::= "se" "(" <Expr> ")"
    //               <Bloco> <SenaoOpt>
    private void comandoSe() {

        consume(TokenType.SE);
        consume(TokenType.LPAREN);

        expr();

        consume(TokenType.RPAREN);

        bloco();

        senaoOpt();
    }

    // <SenaoOpt> ::= "senao" <Bloco> | epsilon
    private void senaoOpt() {

        if (match(TokenType.SENAO)) {

            bloco();
        }
    }


    // <Comando> ::= "ciclo" "(" <Expr> ")" <Bloco>
    private void comandoCiclo() {

        consume(TokenType.CICLO);
        consume(TokenType.LPAREN);

        expr();

        consume(TokenType.RPAREN);

        bloco();
    }


    // <Comando> ::= "retorna" <RetornoOpt> ";"
    private void comandoRetorna() {

        consume(TokenType.RETORNA);

        retornoOpt();

        consume(TokenType.SEMICOLON);
    }

    // <RetornoOpt> ::= <Expr> | epsilon
    private void retornoOpt() {

        if (inicioExpressao()) {

            expr();
        }
    }


    // <Comando> ::= "rompe" ";"
    private void comandoRompe() {

        consume(TokenType.ROMPE);
        consume(TokenType.SEMICOLON);
    }

    // <Comando> ::= "segue" ";"
    private void comandoSegue() {

        consume(TokenType.SEGUE);
        consume(TokenType.SEMICOLON);
    }


    // <Comando> ::= "expressa" "(" <Imprimivel> ")" ";"
    private void comandoExpressa() {

        consume(TokenType.EXPRESSA);
        consume(TokenType.LPAREN);

        imprimivel();

        consume(TokenType.RPAREN);
        consume(TokenType.SEMICOLON);
    }

    // <Imprimivel> ::= "STRING" | <Expr>
    private void imprimivel() {

        if (match(TokenType.STRING)) {

            return;
        }

        expr();
    }


    // <ArgsOpt> ::= <Args> | epsilon
    private void argsOpt() {

        if (inicioExpressao()) {

            args();
        }
    }

    // <Args> ::= <Expr> <ArgsResto>
    private void args() {

        expr();

        argsResto();
    }

    // <ArgsResto> ::= "," <Expr> <ArgsResto> | epsilon
    private void argsResto() {

        while (match(TokenType.COMMA)) {

            expr();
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
    private void expr() {

        exprArit();

        exprRelOpt();
    }


    // <ExprRelOpt> ::= <OpRel> <ExprArit> | epsilon
    private void exprRelOpt() {

        if (inicioOperadorRelacional()) {

            opRel();

            exprArit();
        }
    }

    // <OpRel> ::= "==" | "!=" | ">"
    //           | ">=" | "<" | "<="
    private void opRel() {

        if (match(
                TokenType.EQUAL,
                TokenType.NOT_EQUAL,
                TokenType.GREATER,
                TokenType.GREATER_EQUAL,
                TokenType.LESS,
                TokenType.LESS_EQUAL)) {

            return;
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
    private void exprArit() {

        termo();

        exprAritResto();
    }

    // <ExprAritResto> ::= "+" <Termo> <ExprAritResto>
    //                  | "-" <Termo> <ExprAritResto>
    //                  | epsilon
    private void exprAritResto() {

        while (match(
                TokenType.PLUS,
                TokenType.MINUS)) {

            termo();
        }
    }


    // <Termo> ::= <Unario> <TermoResto>
    private void termo() {

        unario();

        termoResto();
    }

    // <TermoResto> ::= "*" <Unario> <TermoResto>
    //               | "/" <Unario> <TermoResto>
    //               | epsilon
    private void termoResto() {

        while (match(
                TokenType.MULTIPLY,
                TokenType.DIVIDE)) {

            unario();
        }
    }


    // <Unario> ::= "-" <Unario> | <Fator>
    private void unario() {

        if (match(TokenType.MINUS)) {

            unario();

        } else {

            fator();
        }
    }

    // <Fator> ::= "NUM"
    //           | "contrai"
    //           | "relaxa"
    //           | "ID" <FatorID>
    //           | "(" <Expr> ")"
    private void fator() {

        if (match(
                TokenType.NUM,
                TokenType.CONTRAI,
                TokenType.RELAXA)) {

            return;
        }

        if (match(TokenType.ID)) {

            fatorID();

            return;
        }

        if (match(TokenType.LPAREN)) {

            expr();

            consume(TokenType.RPAREN);

            return;
        }

        throw error("Esperada expressao");
    }

    // <FatorID> ::= "(" <ArgsOpt> ")" | epsilon
    private void fatorID() {

        if (match(TokenType.LPAREN)) {

            argsOpt();

            consume(TokenType.RPAREN);
        }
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
