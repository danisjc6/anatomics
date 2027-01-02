# Árvore Sintática Abstrata — Anatomics

## 1. Introdução

A Árvore Sintática Abstrata (Abstract Syntax Tree — AST)
é uma representação hierárquica das estruturas sintáticas
de um programa.

No compilador Anatomics, a AST é construída durante a
análise sintática descendente recursiva LL(1), a partir
dos tokens produzidos pelo analisador léxico.

Diferentemente de uma árvore de derivação, a AST elimina
elementos sintáticos que não precisam ser representados
explicitamente, como delimitadores, pontos e vírgulas
e produções intermediárias da gramática.

Sua finalidade é fornecer uma representação estruturada
do programa para as etapas posteriores do compilador,
especialmente a análise semântica e a geração de código.

## 2. Objetivos

- Representar hierarquicamente as estruturas da linguagem.
- Preservar a precedência e a associatividade dos operadores.
- Representar funções, procedimentos e parâmetros.
- Representar expressões e comandos.
- Preservar as posições dos elementos no código-fonte.
- Associar os blocos aos respectivos escopos.
- Fornecer uma estrutura para a futura análise semântica.
- Permitir a visualização textual da árvore.

## 3. Organização dos pacotes

    anatomics.ast/
    ├── AstNode.java
    ├── AstPrinter.java
    ├── SourcePosition.java
    ├── Parameter.java
    ├── Program.java
    ├── declaration/
    │   ├── Declaration.java
    │   ├── FunctionDeclaration.java
    │   └── ProcedureDeclaration.java
    ├── expression/
    │   ├── Expression.java
    │   ├── IntegerLiteral.java
    │   ├── BooleanLiteral.java
    │   ├── StringLiteral.java
    │   ├── IdentifierExpression.java
    │   ├── BinaryExpression.java
    │   ├── UnaryExpression.java
    │   └── CallExpression.java
    └── statement/
        ├── Statement.java
        ├── Block.java
        ├── VariableDeclaration.java
        ├── Assignment.java
        ├── CallStatement.java
        ├── IfStatement.java
        ├── WhileStatement.java
        ├── ReturnStatement.java
        ├── BreakStatement.java
        ├── ContinueStatement.java
        └── PrintStatement.java

O pacote contém 27 arquivos Java, incluindo:

- 4 interfaces;
- 22 records;
- 1 classe utilitária.

Dos 22 records, 21 representam nós da AST e um
representa a posição no código-fonte (SourcePosition).

## 4. Decisões arquiteturais

### 4.1. Interfaces

A interface AstNode define o contrato comum dos nós.

As interfaces Declaration, Expression e Statement
organizam os nós de acordo com suas responsabilidades.

### 4.2. Records

Os nós concretos são implementados utilizando records
do Java, favorecendo a imutabilidade e reduzindo a
necessidade de código repetitivo.

As coleções internas são protegidas por List.copyOf(),
impedindo alterações estruturais posteriores.

### 4.3. Posição no código-fonte

Cada nó possui uma SourcePosition contendo linha e coluna.

As posições são obtidas a partir dos tokens produzidos
pelo Lexer.

Convenções adotadas:

| Estrutura | Token de referência |
|---|---|
| Program | Primeiro token ou EOF |
| Função | Identificador da função |
| Procedimento | Identificador do procedimento |
| Parâmetro | Identificador do parâmetro |
| Variável | Identificador da variável |
| Bloco | Chave de abertura |
| Atribuição | Identificador de destino |
| Chamada | Identificador da rotina |
| Operação binária | Operador |
| Operação unária | Operador |
| Literal | Token do literal |
| Comando de controle | Palavra reservada |

### 4.4. Elementos opcionais

A classe Optional representa estruturas opcionais,
como o bloco senao e o valor de retorno.

### 4.5. Literais inteiros

Os literais inteiros preservam sua representação textual
original, utilizando String.

A interpretação numérica e a validação de limites
serão tratadas em etapas posteriores do compilador.

### 4.6. Literais booleanos

Os valores booleanos são representados internamente
pelo tipo boolean do Java.

- contrai: true
- relaxa: false

### 4.7. Literais textuais

Os literais textuais armazenam o conteúdo da string
sem as aspas delimitadoras.

Na gramática atual, são permitidos no comando expressa.

## 5. Estrutura geral da AST

```mermaid
classDiagram
    class AstNode {
        <<interface>>
        +position() SourcePosition
    }

    class SourcePosition {
        <<record>>
        +int line
        +int column
        +from(Token) SourcePosition
    }

    class Program {
        <<record>>
        +List~Declaration~ declarations
        +SourcePosition position
    }

    class Parameter {
        <<record>>
        +DataType type
        +String name
        +SourcePosition position
    }

    class Declaration {
        <<interface>>
        +name() String
        +parameters() List~Parameter~
        +body() Block
    }

    class Expression {
        <<interface>>
    }

    class Statement {
        <<interface>>
    }

    AstNode <|-- Declaration
    AstNode <|-- Expression
    AstNode <|-- Statement
    AstNode <|.. Program
    AstNode <|.. Parameter

    AstNode --> SourcePosition
    Program "1" *-- "0..*" Declaration
    Declaration --> Parameter
```

## 6. Nós de declarações

As declarações representam funções e procedimentos.

```mermaid
classDiagram
    class Declaration {
        <<interface>>
        +name() String
        +parameters() List~Parameter~
        +body() Block
    }

    class FunctionDeclaration {
        <<record>>
        +DataType returnType
        +String name
        +List~Parameter~ parameters
        +Block body
        +SourcePosition position
    }

    class ProcedureDeclaration {
        <<record>>
        +String name
        +List~Parameter~ parameters
        +Block body
        +SourcePosition position
    }

    class Parameter {
        <<record>>
        +DataType type
        +String name
        +SourcePosition position
    }

    class Block {
        <<record>>
    }

    Declaration <|.. FunctionDeclaration
    Declaration <|.. ProcedureDeclaration

    FunctionDeclaration "1" *-- "0..*" Parameter
    ProcedureDeclaration "1" *-- "0..*" Parameter

    FunctionDeclaration "1" *-- "1" Block
    ProcedureDeclaration "1" *-- "1" Block
```

As funções possuem tipo de retorno OSSO ou NERVO.

Os procedimentos não possuem atributo de tipo de
retorno na AST. Na tabela de símbolos, são registrados
com o tipo interno VOID.

## 7. Nós de expressões

```mermaid
classDiagram
    class Expression {
        <<interface>>
    }

    class IntegerLiteral {
        <<record>>
        +String value
    }

    class BooleanLiteral {
        <<record>>
        +boolean value
    }

    class StringLiteral {
        <<record>>
        +String value
    }

    class IdentifierExpression {
        <<record>>
        +String name
    }

    class BinaryExpression {
        <<record>>
        +Expression left
        +TokenType operator
        +Expression right
    }

    class UnaryExpression {
        <<record>>
        +TokenType operator
        +Expression operand
    }

    class CallExpression {
        <<record>>
        +String name
        +List~Expression~ arguments
    }

    Expression <|.. IntegerLiteral
    Expression <|.. BooleanLiteral
    Expression <|.. StringLiteral
    Expression <|.. IdentifierExpression
    Expression <|.. BinaryExpression
    Expression <|.. UnaryExpression
    Expression <|.. CallExpression

    BinaryExpression "1" *-- "2" Expression
    UnaryExpression "1" *-- "1" Expression
    CallExpression "1" *-- "0..*" Expression
```

Todos os nós possuem também o atributo position,
omitido neste diagrama para facilitar a leitura.

## 8. Nós de comandos

```mermaid
classDiagram
    class Statement {
        <<interface>>
    }

    class Block {
        <<record>>
        +List~Statement~ statements
    }

    class VariableDeclaration {
        <<record>>
        +DataType type
        +String name
    }

    class Assignment {
        <<record>>
        +IdentifierExpression target
        +Expression value
    }

    class CallStatement {
        <<record>>
        +CallExpression call
    }

    class IfStatement {
        <<record>>
        +Expression condition
        +Block thenBlock
        +Optional~Block~ elseBlock
    }

    class WhileStatement {
        <<record>>
        +Expression condition
        +Block body
    }

    class ReturnStatement {
        <<record>>
        +Optional~Expression~ value
    }

    class BreakStatement {
        <<record>>
    }

    class ContinueStatement {
        <<record>>
    }

    class PrintStatement {
        <<record>>
        +Expression value
    }

    Statement <|.. Block
    Statement <|.. VariableDeclaration
    Statement <|.. Assignment
    Statement <|.. CallStatement
    Statement <|.. IfStatement
    Statement <|.. WhileStatement
    Statement <|.. ReturnStatement
    Statement <|.. BreakStatement
    Statement <|.. ContinueStatement
    Statement <|.. PrintStatement

    Block "1" *-- "0..*" Statement
    IfStatement --> Block
    WhileStatement --> Block
```

Todos os nós possuem também o atributo position.

## 9. Precedência e associatividade

A AST preserva a precedência dos operadores definida
pela gramática da linguagem.

Exemplo:

    10 + 5 * 2

```mermaid
flowchart TD
    A["BinaryExpression: +"] --> B["IntegerLiteral: 10"]
    A --> C["BinaryExpression: *"]
    C --> D["IntegerLiteral: 5"]
    C --> E["IntegerLiteral: 2"]
```

A multiplicação está subordinada à adição.

A associatividade à esquerda é preservada durante
a construção das expressões aritméticas.

Exemplo:

    20 - 5 - 3

```mermaid
flowchart TD
    A["BinaryExpression: -"] --> B["BinaryExpression: -"]
    A --> C["IntegerLiteral: 3"]
    B --> D["IntegerLiteral: 20"]
    B --> E["IntegerLiteral: 5"]
```

A estrutura corresponde a:

    (20 - 5) - 3

Os parênteses modificam o agrupamento da expressão,
mas não necessitam de um nó próprio na AST.

## 10. Integração com o Parser

O Parser utiliza análise descendente recursiva LL(1).

Os métodos responsáveis pelo reconhecimento das
produções gramaticais retornam os nós correspondentes.

| Método | Tipo de retorno |
|---|---|
| parse() | Program |
| programa() | Program |
| listaDecl() | List de Declaration |
| decl() | Declaration |
| paramsOpt() | List de Parameter |
| blocoPrincipal() | Block |
| bloco() | Block |
| listaComandos() | List de Statement |
| comando() | Statement |
| declaracaoVariavel() | VariableDeclaration |
| comandoID() | Statement |
| comandoSe() | IfStatement |
| senaoOpt() | Optional de Block |
| comandoCiclo() | WhileStatement |
| comandoRetorna() | ReturnStatement |
| retornoOpt() | Optional de Expression |
| comandoRompe() | BreakStatement |
| comandoSegue() | ContinueStatement |
| comandoExpressa() | PrintStatement |
| imprimivel() | Expression |
| argsOpt() | List de Expression |
| args() | List de Expression |
| expr() | Expression |
| exprRelOpt() | Expression |
| exprArit() | Expression |
| exprAritResto() | Expression |
| termo() | Expression |
| termoResto() | Expression |
| unario() | Expression |
| fator() | Expression |
| fatorID() | Expression |

A construção da AST ocorre simultaneamente ao
reconhecimento sintático.

O Parser somente retorna o nó Program após reconhecer
a estrutura completa e consumir o token EOF.

## 11. Integração com a tabela de símbolos

A AST e a tabela de símbolos são estruturas
complementares.

A AST representa a organização sintática do programa,
enquanto a tabela de símbolos registra identificadores,
tipos, categorias, assinaturas e escopos.

O Parser mantém uma associação entre os objetos Block
e seus respectivos objetos Scope.

Essa associação utiliza IdentityHashMap, permitindo
distinguir blocos pela identidade dos objetos, mesmo
quando possuem conteúdo estruturalmente equivalente.

```mermaid
classDiagram
    class Parser {
        -SymbolTable symbolTable
        -Map blockScopes
        +parse() Program
        +getSymbolTable() SymbolTable
        +getBlockScopes() Map
        +getScope(Block) Scope
    }

    class Program
    class Block

    class SymbolTable {
        -Scope globalScope
        -Scope currentScope
        +getGlobalScope() Scope
        +getCurrentScope() Scope
        +enterScope(String) Scope
        +enterBlock() Scope
        +exitScope()
    }

    class Scope {
        -String name
        -Scope parent
        +resolve(String) Symbol
        +resolveLocal(String) Symbol
        +getQualifiedName() String
    }

    class Symbol

    Parser ..> Program : constrói
    Parser --> SymbolTable
    Parser --> Block : referencia
    Parser --> Scope : associa
    SymbolTable --> Scope
    Scope --> Scope : escopo pai
    Scope --> Symbol : registra
```

### 11.1. Escopo das rotinas

Os parâmetros e as variáveis declaradas no corpo
principal de uma rotina pertencem ao mesmo escopo.

### 11.2. Escopos internos

Blocos internos criam escopos próprios, vinculados
hierarquicamente ao escopo que os contém.

### 11.3. Declarações duplicadas

Declarações duplicadas são preservadas na AST.

A tabela de símbolos mantém a primeira declaração
registrada no escopo e o Parser armazena as ocorrências
duplicadas para tratamento posterior.

### 11.4. Tratamento de erros

O gerenciamento dos escopos utiliza try/finally,
garantindo seu encerramento mesmo quando ocorre
uma exceção sintática.

## 12. Visualização da AST

A classe AstPrinter fornece dois métodos públicos:

- format(Program): retorna a representação textual.
- print(Program): exibe a representação no terminal.

A árvore é percorrida recursivamente em profundidade,
na modalidade pré-ordem.

A identificação dos tipos concretos dos nós utiliza
pattern matching for switch, disponível no Java 21.

A indentação representa a profundidade dos nós.

Exemplo de programa:

    orgao osso main() {
        retorna 10 + 5 * 2;
    }

Representação textual:

    Program [1:1]
      FunctionDeclaration: main : osso [1:12]
        Parameters
        Block [1:19]
          ReturnStatement [2:5]
            BinaryExpression: + [2:16]
              IntegerLiteral: 10 [2:13]
              BinaryExpression: * [2:20]
                IntegerLiteral: 5 [2:18]
                IntegerLiteral: 2 [2:22]

Os valores entre colchetes representam linha e coluna.

## 13. Fluxo de execução

```mermaid
sequenceDiagram
    participant M as Main
    participant L as Lexer
    participant P as Parser
    participant T as SymbolTable
    participant A as AstPrinter

    M->>L: tokenize()
    L-->>M: List de Token

    M->>P: parse()

    loop Reconhecimento sintático
        P->>T: Registrar símbolos e escopos
        P->>P: Construir nós da AST
    end

    P-->>M: Program

    M->>P: getSymbolTable()
    P-->>M: SymbolTable

    M->>A: print(Program)
    A-->>M: Exibição da árvore
```

## 14. Execução

Compilar:

    mvn clean package

Executar o exemplo:

    java -jar target/anatomics-1.2.0.jar exemplos/ast.anat

Exibir somente a seção da AST:

    java -jar target/anatomics-1.2.0.jar exemplos/ast.anat | sed -n '/\[4\] ARVORE/,$p'

## 15. Testes

A validação da AST contempla:

- Construção individual dos nós.
- Imutabilidade das coleções.
- Construção automática a partir do código-fonte.
- Precedência e associatividade.
- Declarações e parâmetros.
- Comandos e estruturas de controle.
- Chamadas de rotinas.
- Associação entre blocos e escopos.
- Preservação das posições.
- Representação textual.
- Tratamento de erros sintáticos.
- Regressão dos analisadores léxico e sintático.

Os resultados quantitativos são registrados
no arquivo testes.md.

## 16. Limitações atuais

A construção da AST não corresponde à análise
semântica do programa.

Ainda não são realizadas verificações completas de:

- Compatibilidade entre tipos.
- Uso de identificadores não declarados.
- Ordem de declaração e utilização de variáveis.
- Compatibilidade dos argumentos das chamadas.
- Validade dos retornos.
- Uso de rompe e segue fora de repetições.
- Existência e assinatura da função principal.
- Limites dos valores inteiros.

Também não foram implementadas a representação
intermediária, a otimização e a geração de código.

## 17. Próximas etapas

A AST será utilizada como estrutura de entrada
para o analisador semântico.

A análise semântica percorrerá seus nós e consultará
a tabela de símbolos para verificar a consistência
do programa.

Após essa etapa, serão desenvolvidos os componentes
necessários à geração de código.

---

Projeto Anatomics

Daniela Oliveira — Universidade Federal do Agreste
de Pernambuco (UFAPE).
