# Arquitetura do sistema — Anatomics

## 1. Visão geral

O Anatomics é um projeto acadêmico individual desenvolvido em Java 21, com Maven e JUnit 5. Implementa o front-end léxico e sintático com tabela de símbolos de uma linguagem de programação inspirada na anatomia. A interface é executada por linha de comando.

```mermaid
flowchart TD
    A[Arquivo .anat] --> B[Main: leitura do arquivo]
    B --> C[Lexer: reconhecimento de tokens]
    C --> D[Lista de tokens com EOF]
    D --> E[Parser: descida recursiva LL1]
    E --> J[Tabela de símbolos]
    J --> K[SymbolTablePrinter]
    K --> F[Resultado da análise]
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
├── parser/
│   ├── Parser.java
│   └── SyntaxException.java
└── symbol/
    ├── DataType.java
    ├── SymbolKind.java
    ├── Symbol.java
    ├── Scope.java
    ├── SymbolTable.java
    └── SymbolTablePrinter.java
```

| Classe | Responsabilidade |
|---|---|
| Main | Leitura do arquivo, coordenação das análises, apresentação de resultados e tratamento de falhas |
| Lexer | Reconhecimento manual de tokens, comentários e posições |
| Token | Armazenamento imutável do tipo, lexema, linha e coluna |
| TokenType | Enumeração das 34 categorias léxicas |
| LexicalException | Representação de falhas léxicas |
| Parser | Reconhecimento sintático e construção da tabela de símbolos |
| SyntaxException | Representação de falhas sintáticas associadas ao token encontrado |

| DataType | Tipos internos OSSO, NERVO e VOID |
| SymbolKind | Categorias dos identificadores |
| Symbol | Dados imutáveis das declarações |
| Scope | Símbolos locais e relações hierárquicas |
| SymbolTable | Gerenciamento dos escopos e resolução de nomes |
| SymbolTablePrinter | Exibição da tabela |

## 3. Relações entre componentes

```mermaid
classDiagram
    Main ..> Lexer : cria
    Main ..> Parser : cria
    Main ..> SymbolTablePrinter : utiliza
    Parser *-- SymbolTable
    SymbolTable *-- Scope : global
    SymbolTable --> Scope : atual
    Scope *-- Scope : filhos
    Scope *-- Symbol
    Symbol --> DataType
    Symbol --> SymbolKind
    SymbolTablePrinter ..> SymbolTable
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
        +getSymbolTable() SymbolTable
        +getDuplicateDeclarations() List~Symbol~
    }
    class Main {
        +main(String[] args) void
    }
```

O Lexer não depende do Parser. O Parser recebe uma lista de tokens e depende das categorias léxicas, não do texto original nem da implementação do Lexer. Main coordena os dois componentes.

## 4. Estratégia léxica

O Lexer percorre a entrada com um índice de posição e contadores de linha e coluna. Identificadores são comparados a um mapa de palavras reservadas; operadores compostos são reconhecidos com antecipação de caractere. Espaços e comentários são descartados antes do reconhecimento do próximo token. O processamento produz uma lista terminada em EOF.

## 5. Estratégia sintática

O Parser utiliza descida recursiva preditiva. Os métodos de reconhecimento correspondem às produções da BNF, com métodos auxiliares para a construção da tabela de símbolos. Repetições de listas e de operadores são implementadas com laços quando conveniente, evitando recursão desnecessária. A escolha de alternativas consulta um token de antecipação.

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

## 6. Construção da tabela de símbolos

O Parser registra rotinas no escopo global, parâmetros e variáveis locais no escopo da rotina e declarações internas em escopos próprios. Os tipos dos parâmetros são armazenados em ordem. Cada escopo usa LinkedHashMap e mantém vínculos com seus ancestrais e filhos. A resolução consulta o escopo local e seus ancestrais; shadowing é permitido. Declarações duplicadas são armazenadas separadamente, preservando a primeira declaração. A saída dos escopos é protegida por try/finally.

A tabela é exibida após sucesso sintático. A resolução disponível na estrutura ainda não é aplicada a todas as utilizações de identificadores no programa. Escopos de rotinas duplicadas podem ter nomes qualificados iguais; o diagnóstico de duplicidade será tratado na análise semântica.

Veja [Tabela de símbolos](tabela-simbolos.md).


## Arquitetura com Árvore Sintática Abstrata

A arquitetura do Anatomics foi ampliada para incorporar
a construção da Árvore Sintática Abstrata durante
a análise sintática.

```mermaid
flowchart TD
    A["Código-fonte .anat"] --> B["Lexer"]
    B --> C["Lista de tokens"]
    C --> D["Parser LL(1)"]

    D --> E["Árvore Sintática Abstrata"]
    D --> F["Tabela de símbolos"]

    E --> G["AstPrinter"]
    F --> H["SymbolTablePrinter"]

    E -.-> I["Analisador semântico"]
    F -.-> I

    I -.-> J["Representação intermediária"]
    J -.-> K["Otimização"]
    K -.-> L["Geração de código"]

    classDef implemented fill:#dcebdd,stroke:#507b58,color:#233d29
    classDef planned fill:#eeeeee,stroke:#999999,color:#555555,stroke-dasharray:5 5

    class A,B,C,D,E,F,G,H implemented
    class I,J,K,L planned
```

Os componentes representados por linhas tracejadas
correspondem às etapas futuras do compilador.

### Responsabilidades dos componentes

| Componente | Responsabilidade |
|---|---|
| Lexer | Reconhecer os tokens |
| Parser | Reconhecer a gramática e construir a AST |
| SymbolTable | Gerenciar símbolos e escopos |
| Program | Representar a raiz da AST |
| AstPrinter | Visualizar a estrutura sintática |
| SymbolTablePrinter | Visualizar símbolos e escopos |
| Analisador semântico | Componente futuro |
| Representação intermediária | Componente futuro |
| Otimizador | Componente futuro, conforme necessidade |
| Gerador de código | Componente futuro |

A construção da AST e da tabela de símbolos ocorre
simultaneamente durante a análise sintática.

A documentação detalhada está disponível em
[Árvore Sintática Abstrata](ast.md).


## 7. Fluxo de execução e erros

Main recebe um caminho de arquivo, lê seu conteúdo, executa o Lexer e exibe os tokens. Somente após sucesso léxico instancia o Parser. A análise termina no primeiro erro, sem recuperação sintática. Erros tratados são apresentados em stderr; sucesso retorna código 0 e falhas tratadas retornam 1. O EOF é exibido na listagem, mas excluído da contagem de tokens do código-fonte.

## 8. Decisões e limitações

- Implementação manual, sem geradores de analisadores.
- Separação de responsabilidades entre análise léxica, sintática e interface.
- Lista de tokens em memória, adequada ao escopo acadêmico.
- Gramática com blocos delimitados por chaves e declarações de variáveis locais.
- Sem análise semântica completa, AST, geração de código ou execução das instruções.
- A existência de `main`, compatibilidade de tipos, validade de retornos e uso de `rompe` e `segue` dentro de laços não são verificados semanticamente.

## 9. Construção

O Maven configura Java Release 21 e gera `target/anatomics-1.2.0.jar`, cujo manifesto aponta para `anatomics.Main`. O comando `mvn clean package` compila, testa e empacota a aplicação.
