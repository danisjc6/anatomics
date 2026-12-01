
package anatomics.lexer;

public enum TokenType {

    // Tipos de dados
    OSSO,
    NERVO,

    // Constantes booleanas
    CONTRAI,
    RELAXA,

    // Declaracoes de funcoes e procedimentos
    ORGAO,
    MUSCULO,

    // Estruturas de controle
    SE,
    SENAO,
    CICLO,

    // Comandos de desvio e retorno
    RETORNA,
    ROMPE,
    SEGUE,

    // Comando de impressao
    EXPRESSA,

    // Identificadores e literais
    ID,
    NUM,
    STRING,

    // Operadores aritmeticos
    PLUS,
    MINUS,
    MULTIPLY,
    DIVIDE,

    // Operadores relacionais
    EQUAL,
    NOT_EQUAL,
    GREATER,
    GREATER_EQUAL,
    LESS,
    LESS_EQUAL,

    // Operador de atribuicao
    ASSIGN,

    // Delimitadores
    LPAREN,
    RPAREN,
    LBRACE,
    RBRACE,
    COMMA,
    SEMICOLON,

    // Fim da entrada
    EOF
}
