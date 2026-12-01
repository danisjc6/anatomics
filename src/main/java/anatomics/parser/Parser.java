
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

    // Implementacao parcial de <Comando>
    private void comando() {

        if (check(TokenType.OSSO) ||
            check(TokenType.NERVO)) {

            declaracaoVariavel();

        } else {

            throw error(
                "Comando invalido ou ainda nao implementado"
            );
        }
    }

    // <Comando> ::= <Tipo> "ID" ";"
    private void declaracaoVariavel() {

        tipo();

        consume(TokenType.ID);

        consume(TokenType.SEMICOLON);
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
