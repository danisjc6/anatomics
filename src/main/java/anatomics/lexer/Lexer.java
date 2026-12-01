package anatomics.lexer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Lexer {

    private final String source;

    private int position = 0;
    private int line = 1;
    private int column = 1;

    // Palavras reservadas da linguagem Anatomics
    private static final Map<String, TokenType> KEYWORDS =
        Map.ofEntries(
            Map.entry("osso", TokenType.OSSO),
            Map.entry("nervo", TokenType.NERVO),
            Map.entry("contrai", TokenType.CONTRAI),
            Map.entry("relaxa", TokenType.RELAXA),
            Map.entry("orgao", TokenType.ORGAO),
            Map.entry("musculo", TokenType.MUSCULO),
            Map.entry("se", TokenType.SE),
            Map.entry("senao", TokenType.SENAO),
            Map.entry("ciclo", TokenType.CICLO),
            Map.entry("retorna", TokenType.RETORNA),
            Map.entry("rompe", TokenType.ROMPE),
            Map.entry("segue", TokenType.SEGUE),
            Map.entry("expressa", TokenType.EXPRESSA)
        );

    public Lexer(String source) {
        this.source = source;
    }

    // Realiza a analise lexica completa
    public List<Token> tokenize() {

        List<Token> tokens = new ArrayList<>();

        Token token;

        do {
            token = nextToken();
            tokens.add(token);

        } while (token.getType() != TokenType.EOF);

        return tokens;
    }

    // Reconhece o proximo token
    public Token nextToken() {

        skipIgnored();

        if (isAtEnd()) {
            return new Token(
                TokenType.EOF, "", line, column
            );
        }

        int start = position;
        int startLine = line;
        int startColumn = column;

        char c = advance();

        // Identificadores e palavras reservadas
        if (isLetter(c)) {
            return identifier(start, startLine, startColumn);
        }

        // Constantes inteiras
        if (isDigit(c)) {
            return number(start, startLine, startColumn);
        }

        // Literais de texto
        if (c == '"') {
            return string(start, startLine, startColumn);
        }

        // Operadores e delimitadores
        TokenType type = switch (c) {

            case '+' -> TokenType.PLUS;
            case '-' -> TokenType.MINUS;
            case '*' -> TokenType.MULTIPLY;
            case '/' -> TokenType.DIVIDE;

            case '=' -> match('=')
                ? TokenType.EQUAL
                : TokenType.ASSIGN;

            case '>' -> match('=')
                ? TokenType.GREATER_EQUAL
                : TokenType.GREATER;

            case '<' -> match('=')
                ? TokenType.LESS_EQUAL
                : TokenType.LESS;

            case '!' -> {
                if (match('=')) {
                    yield TokenType.NOT_EQUAL;
                }

                throw new LexicalException(
                    "Esperado '=' apos '!'",
                    startLine, startColumn
                );
            }

            case '(' -> TokenType.LPAREN;
            case ')' -> TokenType.RPAREN;
            case '{' -> TokenType.LBRACE;
            case '}' -> TokenType.RBRACE;
            case ',' -> TokenType.COMMA;
            case ';' -> TokenType.SEMICOLON;

            default -> throw new LexicalException(
                "Caractere invalido '" + c + "'",
                startLine, startColumn
            );
        };

        return new Token(
            type,
            source.substring(start, position),
            startLine,
            startColumn
        );
    }

    // Reconhece identificadores e palavras reservadas
    private Token identifier(int start,
                             int startLine,
                             int startColumn) {

        while (!isAtEnd() &&
               (isLetter(peek()) ||
                isDigit(peek()) ||
                peek() == '_')) {

            advance();
        }

        String lexeme = source.substring(start, position);

        TokenType type = KEYWORDS.getOrDefault(
            lexeme, TokenType.ID
        );

        return new Token(
            type, lexeme, startLine, startColumn
        );
    }

    // Reconhece numeros inteiros
    private Token number(int start,
                         int startLine,
                         int startColumn) {

        while (!isAtEnd() && isDigit(peek())) {
            advance();
        }

        return new Token(
            TokenType.NUM,
            source.substring(start, position),
            startLine,
            startColumn
        );
    }

    // Reconhece literais delimitados por aspas
    private Token string(int start,
                         int startLine,
                         int startColumn) {

        while (!isAtEnd() && peek() != '"') {

            if (peek() == '\n' || peek() == '\r') {
                throw new LexicalException(
                    "String nao finalizada",
                    startLine, startColumn
                );
            }

            advance();
        }

        if (isAtEnd()) {
            throw new LexicalException(
                "String nao finalizada",
                startLine, startColumn
            );
        }

        // Consome as aspas finais
        advance();

        return new Token(
            TokenType.STRING,
            source.substring(start, position),
            startLine,
            startColumn
        );
    }

        
    // Ignora espacos e comentarios
    private void skipIgnored() {

        while (!isAtEnd()) {

            char c = peek();

            // Espacos em branco
            if (Character.isWhitespace(c)) {

                advance();

                continue;
            }

            // Comentario de uma linha
            if (c == '/' && peekNext() == '/') {

                while (!isAtEnd() &&
                       peek() != '\n' &&
                       peek() != '\r') {

                    advance();
                }

                continue;
            }

            // Comentario de bloco
            if (c == '/' && peekNext() == '*') {

                int startLine = line;
                int startColumn = column;

                advance();
                advance();

                while (!isAtEnd() &&
                       !(peek() == '*' &&
                         peekNext() == '/')) {

                    advance();
                }

                if (isAtEnd()) {
                    throw new LexicalException(
                        "Comentario nao finalizado",
                        startLine, startColumn
                    );
                }

                advance();
                advance();

                continue;
            }

            break;
        }
    }


    // Consome um caractere
    private char advance() {

        char c = source.charAt(position++);

        if (c == '\r') {

            if (!isAtEnd() && peek() == '\n') {
                position++;
            }

            line++;
            column = 1;

        } else if (c == '\n') {

            line++;
            column = 1;

        } else {

            column++;
        }

        return c;
    }

    // Consulta o caractere atual
    private char peek() {

        if (isAtEnd()) {
            return '\0';
        }

        return source.charAt(position);
    }

    // Consulta o caractere seguinte
    private char peekNext() {

        if (position + 1 >= source.length()) {
            return '\0';
        }

        return source.charAt(position + 1);
    }

    // Verifica e consome um caractere esperado
    private boolean match(char expected) {

        if (isAtEnd() || peek() != expected) {
            return false;
        }

        advance();

        return true;
    }

    private boolean isAtEnd() {
        return position >= source.length();
    }

    private boolean isLetter(char c) {
        return (c >= 'a' && c <= 'z') ||
               (c >= 'A' && c <= 'Z');
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }
}
