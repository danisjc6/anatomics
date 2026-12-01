# Especificação léxica — Anatomics

## 1. Objetivo

O analisador léxico (`Lexer`) transforma o código-fonte em uma sequência de objetos `Token`, identificando o tipo, o lexema, a linha e a coluna de cada ocorrência. A entrada é lida em UTF-8 pela aplicação. A linguagem diferencia maiúsculas de minúsculas.

## 2. Palavras reservadas

| Lexema | Token | Significado |
|---|---|---|
| osso | OSSO | Tipo inteiro |
| nervo | NERVO | Tipo booleano |
| contrai | CONTRAI | Verdadeiro |
| relaxa | RELAXA | Falso |
| orgao | ORGAO | Função |
| musculo | MUSCULO | Procedimento |
| se | SE | Condicional |
| senao | SENAO | Alternativa |
| ciclo | CICLO | Repetição |
| retorna | RETORNA | Retorno |
| rompe | ROMPE | Interrupção |
| segue | SEGUE | Continuação |
| expressa | EXPRESSA | Impressão |

## 3. Identificadores e constantes

| Token | Expressão regular descritiva | Exemplo |
|---|---|---|
| ID | `[A-Za-z][A-Za-z0-9_]*` | `total_ossos` |
| NUM | `[0-9]+` | `206` |
| STRING | `"[^"\r\n]*"` | `"Contagem correta"` |

O reconhecimento de identificadores consome a sequência completa antes de consultar a tabela de palavras reservadas. Assim, `osso` é OSSO, mas `ossos` é ID. Identificadores não começam com sublinhado e não admitem letras acentuadas. Números negativos são reconhecidos como MINUS seguido de NUM; o sinal unário é tratado pelo Parser. Não há constantes decimais. Strings preservam as aspas no lexema, podem ser vazias e não admitem quebras de linha nem interpretação especial de sequências de escape. A conversão de valores e a verificação de tipos não pertencem ao escopo atual.

## 4. Operadores e delimitadores

| Lexema | Token | Categoria |
|---|---|---|
| `+` | PLUS | Aritmético |
| `-` | MINUS | Aritmético |
| `*` | MULTIPLY | Aritmético |
| `/` | DIVIDE | Aritmético |
| `==` | EQUAL | Relacional |
| `!=` | NOT_EQUAL | Relacional |
| `>` | GREATER | Relacional |
| `>=` | GREATER_EQUAL | Relacional |
| `<` | LESS | Relacional |
| `<=` | LESS_EQUAL | Relacional |
| `=` | ASSIGN | Atribuição |
| `(` | LPAREN | Delimitador |
| `)` | RPAREN | Delimitador |
| `{` | LBRACE | Delimitador |
| `}` | RBRACE | Delimitador |
| `,` | COMMA | Delimitador |
| `;` | SEMICOLON | Delimitador |

Operadores compostos têm prioridade sobre seus prefixos. O caractere `!` isolado é inválido. Operadores lógicos `&&`, `||` e `!` não são suportados.

## 5. Espaços e comentários

O método `skipIgnored()` ignora caracteres reconhecidos por `Character.isWhitespace`, comentários iniciados por `//` até LF, CR ou EOF, e comentários delimitados por `/*` e `*/`. Comentários de bloco não são aninhados. Um comentário de bloco sem fechamento gera erro léxico. A divisão `/` continua sendo reconhecida quando não inicia comentário.

## 6. Posição e fim da entrada

Linha e coluna começam em 1. O método `advance()` atualiza a posição; CRLF é tratado como uma única quebra de linha, assim como LF e CR isolados. A coluna representa unidades de caracteres Java consumidas, não a largura visual de tabulações. Ao fim da entrada é emitido EOF, com lexema vazio. EOF não corresponde a texto literal do programa.

O enum `TokenType` possui 34 categorias: 13 palavras reservadas, 3 categorias de identificadores e literais, 11 operadores, 6 delimitadores e EOF.

## 7. Exemplo de reconhecimento

Entrada:

```c
osso total;
total = 10 + 5;
```

| Tipo | Lexema | Linha | Coluna |
|---|---|---:|---:|
| OSSO | osso | 1 | 1 |
| ID | total | 1 | 6 |
| SEMICOLON | ; | 1 | 11 |
| ID | total | 2 | 1 |
| ASSIGN | = | 2 | 7 |
| NUM | 10 | 2 | 9 |
| PLUS | + | 2 | 12 |
| NUM | 5 | 2 | 14 |
| SEMICOLON | ; | 2 | 15 |

EOF é emitido após o último caractere, na posição correspondente ao fim da entrada.

## 8. Tratamento de erros

`LexicalException` informa mensagem, linha e coluna. São exemplos: caractere inválido, `!` sem `=`, string não finalizada e comentário de bloco não finalizado. A análise é interrompida no primeiro erro. O Lexer não verifica a estrutura gramatical: essa responsabilidade pertence ao Parser.
