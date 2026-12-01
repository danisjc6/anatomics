# Arquitetura do sistema — Anatomics

## 1. Visão geral

O Anatomics é um projeto acadêmico individual desenvolvido em Java 21, com Maven e JUnit 5. Implementa o front-end léxico e sintático de uma linguagem de programação inspirada na anatomia. A interface é executada por linha de comando.

```mermaid
flowchart TD
    A[Arquivo .anat] --> B[Main: leitura do arquivo]
    B --> C[Lexer: reconhecimento de tokens]
    C --> D[Lista de tokens com EOF]
    D --> E[Parser: descida recursiva LL1]
    E --> F[Resultado da análise]
    B --> G[IOException]
    C --> H[LexicalException]
    E --> I[SyntaxException]
```

## 2. Organização dos pacotes

```text
src/main/java/anatomics/
├── Main.java
├── lexer/
│   ├── Lexer.java
│   ├── Token.java
│   ├── TokenType.java
│   └── LexicalException.java
└── parser/
    ├── Parser.java
    └── SyntaxException.java
```

| Classe | Responsabilidade |
|---|---|
| Main | Leitura do arquivo, coordenação das análises, apresentação de resultados e tratamento de falhas |
| Lexer | Reconhecimento manual de tokens, comentários e posições |
| Token | Armazenamento imutável do tipo, lexema, linha e coluna |
| TokenType | Enumeração das 34 categorias léxicas |
| LexicalException | Representação de falhas léxicas |
| Parser | Reconhecimento da estrutura sintática por descida recursiva |
| SyntaxException | Representação de falhas sintáticas associadas ao token encontrado |

## 3. Relações entre componentes

```mermaid
classDiagram
    Main ..> Lexer : cria
    Main ..> Parser : cria
    Main ..> LexicalException : trata
    Main ..> SyntaxException : trata
    Lexer ..> Token : produz
    Lexer ..> TokenType : utiliza
    Lexer ..> LexicalException : lança
    Token --> TokenType : tipo
    Parser --> Token : consulta lista
    Parser ..> TokenType : compara
    Parser ..> SyntaxException : lança
    SyntaxException --> Token : token encontrado
    class Lexer {
        +tokenize() List~Token~
        +nextToken() Token
    }
    class Parser {
        +parse() void
    }
    class Main {
        +main(String[] args) void
    }
```

O Lexer não depende do Parser. O Parser recebe uma lista de tokens e depende das categorias léxicas, não do texto original nem da implementação do Lexer. Main coordena os dois componentes.

## 4. Estratégia léxica

O Lexer percorre a entrada com um índice de posição e contadores de linha e coluna. Identificadores são comparados a um mapa de palavras reservadas; operadores compostos são reconhecidos com antecipação de caractere. Espaços e comentários são descartados antes do reconhecimento do próximo token. O processamento produz uma lista terminada em EOF.

## 5. Estratégia sintática

O Parser utiliza descida recursiva preditiva. Cada um dos 27 não terminais da BNF possui um método correspondente. Repetições de listas e de operadores são implementadas com laços quando conveniente, evitando recursão desnecessária. A escolha de alternativas consulta um token de antecipação.

| Método auxiliar | Função |
|---|---|
| `peek()` | Consultar o token atual |
| `check()` | Verificar seu tipo sem consumir |
| `match()` | Consumir se corresponder a um dos tipos indicados |
| `consume()` | Exigir um tipo ou lançar erro sintático |
| `advance()` | Avançar na sequência, preservando EOF |
| `isAtEnd()` | Identificar o fim da entrada |

A hierarquia de métodos `expr`, `exprArit`, `termo`, `unario` e `fator` representa a precedência sintática de operadores relacionais, aditivos, multiplicativos e unários, além dos parênteses. Não há avaliação de expressões nem construção de AST.

A propriedade LL(1) é analisada formalmente nos documentos de gramática, FIRST/FOLLOW e tabela preditiva; a implementação não consulta uma tabela preditiva em tempo de execução.

## 6. Fluxo de execução e erros

Main recebe um caminho de arquivo, lê seu conteúdo, executa o Lexer e exibe os tokens. Somente após sucesso léxico instancia o Parser. A análise termina no primeiro erro, sem recuperação sintática. Erros tratados são apresentados em stderr; sucesso retorna código 0 e falhas tratadas retornam 1. O EOF é exibido na listagem, mas excluído da contagem de tokens do código-fonte.

## 7. Decisões e limitações

- Implementação manual, sem geradores de analisadores.
- Separação de responsabilidades entre análise léxica, sintática e interface.
- Lista de tokens em memória, adequada ao escopo acadêmico.
- Gramática com blocos delimitados por chaves e declarações de variáveis locais.
- Sem análise semântica, tabela de símbolos, AST, geração de código ou execução das instruções.
- A existência de `main`, compatibilidade de tipos, validade de retornos e uso de `rompe` e `segue` dentro de laços não são verificados semanticamente.

## 8. Construção

O Maven configura Java Release 21 e gera `target/anatomics-1.0-SNAPSHOT.jar`, cujo manifesto aponta para `anatomics.Main`. O comando `mvn clean package` compila, testa e empacota a aplicação.
