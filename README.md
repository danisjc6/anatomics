# Anatomics

Compilador acadêmico para uma linguagem de programação com identidade inspirada na anatomia, desenvolvido em Java, utilizando análise léxica manual e análise sintática descendente recursiva baseada em uma gramática LL(1), com construção automática de uma tabela de símbolos hierárquica.

## Sobre o projeto

O Anatomics foi desenvolvido como atividade acadêmica da disciplina de Compiladores, com o objetivo de aplicar conceitos de linguagens formais, análise léxica, análise sintática e gramáticas livres de contexto.

A linguagem utiliza palavras reservadas inspiradas em estruturas e funções anatômicas, preservando uma sintaxe de programação estruturada.

O projeto foi desenvolvido individualmente.

## Palavras reservadas

| Anatomics | Significado |
|---|---|
| `osso` | Tipo inteiro |
| `nervo` | Tipo booleano |
| `contrai` | Verdadeiro |
| `relaxa` | Falso |
| `orgao` | Declaração de função |
| `musculo` | Declaração de procedimento |
| `se` | Estrutura condicional |
| `senao` | Alternativa condicional |
| `ciclo` | Estrutura de repetição |
| `retorna` | Retorno |
| `rompe` | Interrupção de repetição |
| `segue` | Continuação de repetição |
| `expressa` | Impressão |

## Funcionalidades

- Declaração de variáveis inteiras e booleanas.
- Declaração de funções e procedimentos com ou sem parâmetros.
- Atribuição de valores.
- Chamadas de funções e procedimentos.
- Estruturas condicionais e de repetição.
- Comandos de retorno, interrupção e continuação.
- Impressão de constantes, variáveis e expressões.
- Operadores aritméticos e relacionais.
- Reconhecimento de comentários de linha e de bloco.
- Identificação de erros léxicos e sintáticos com indicação de linha e coluna.

- Construção automática da tabela de símbolos com tipos, categorias, escopos, posições e assinaturas.
- Detecção de declarações duplicadas, sem rejeição semântica nesta etapa.

### Árvore Sintática Abstrata (AST)

- Construção automática da AST durante a análise sintática.
- Representação de funções, procedimentos e parâmetros.
- Representação de expressões aritméticas e relacionais.
- Preservação da precedência e associatividade.
- Representação de atribuições e chamadas de rotinas.
- Representação de estruturas condicionais e de repetição.
- Representação de comandos de retorno, desvio e impressão.
- Preservação das posições no código-fonte.
- Associação dos blocos aos escopos da tabela de símbolos.
- Visualização textual por meio do AstPrinter.
- Testes unitários e de integração.


## Exemplo de código

```c
orgao osso main() {

    osso vertebras;
    nervo resposta;

    vertebras = 13 + 7;
    resposta = vertebras >= 20;

    se (resposta == contrai) {
        expressa("Contagem correta");
    } senao {
        expressa("Contagem incorreta");
    }

    retorna 0;
}
```

Os arquivos da linguagem utilizam a extensão `.anat`.

## Tecnologias utilizadas

- Java
- Apache Maven
- JUnit 5
- Visual Studio Code
- Git e GitHub

## Requisitos para execução

- JDK 21.
- Apache Maven (versão utilizada: 3.9.12).
- Terminal de linha de comando.

O projeto foi desenvolvido e validado em Linux (Ubuntu),
utilizando OpenJDK 21.0.13.1 e codificação UTF-8.

## Compilação

Na pasta raiz do projeto, execute:

```bash
mvn clean package
```

O executável será gerado na pasta `target`.

## Execução

Para analisar um programa:

```bash
java -jar target/anatomics-1.2.0.jar exemplos/programa.anat
```

Para analisar o programa completo de demonstração:

```bash
java -jar target/anatomics-1.2.0.jar exemplos/programa_completo.anat
```

Para demonstrar a tabela de símbolos:

```bash
java -jar target/anatomics-1.2.0.jar exemplos/tabela_simbolos.anat
```

O exemplo produz 131 tokens, 12 símbolos e 7 escopos.


### Demonstração da AST

```bash
java -jar target/anatomics-1.2.0.jar exemplos/ast.anat
```

O compilador apresenta:

1. Análise léxica.
2. Análise sintática.
3. Tabela de símbolos.
4. Árvore Sintática Abstrata.
5. Resultado da validação sintática.


## Tratamento de erros

Exemplo de erro léxico:

```bash
java -jar target/anatomics-1.2.0.jar exemplos/erro_lexico.anat
```

Exemplo de erro sintático:

```bash
java -jar target/anatomics-1.2.0.jar exemplos/erro_sintatico.anat
```

O sistema retorna código de saída `0` quando a análise é concluída com sucesso e `1` quando ocorre uma falha tratada.

## Testes automatizados

Os testes foram desenvolvidos utilizando JUnit 5 e contemplam:

- Reconhecimento de tokens.
- Palavras reservadas e identificadores.
- Operadores e delimitadores.
- Tratamento de comentários.
- Declarações de funções, procedimentos e variáveis.
- Comandos e estruturas de controle.
- Expressões aritméticas e relacionais.
- Integração entre os analisadores.
- Reconhecimento de programas válidos e inválidos.

Para executar todos os testes:

```bash
mvn clean test
```

### Resultados dos testes

A execução realizada em 01/12/2026 apresentou:

- Testes executados: 147.
- Falhas: 0.
- Erros: 0.
- Testes ignorados: 0.
- Taxa de aprovação: 100%.
- Resultado: BUILD SUCCESS.

A execução de 01/01/2027 confirmou 189 testes aprovados, sem falhas, erros ou testes ignorados (BUILD SUCCESS): 147 anteriores, 26 unitários da tabela de símbolos e 16 de integração.

## Arquitetura

O processamento é dividido nas seguintes etapas:

```text
Código-fonte (.anat)
        |
        v
Analisador léxico (Lexer)
        |
        v
Sequência de tokens
        |
        v
Analisador sintático (Parser)
        |
        v
Tabela de símbolos hierárquica
        |
        v
Resultado da análise
```

O analisador sintático utiliza a técnica de descida recursiva, com decisões baseadas em um token de antecipação.

## Documentação

- [Especificação léxica](docs/especificacao-lexica.md)
- [Gramática BNF](docs/gramatica-bnf.md)
- [Conjuntos FIRST e FOLLOW](docs/first-follow.md)
- [Tabela preditiva LL(1)](docs/tabela-preditiva.md)
- [Arquitetura do sistema](docs/arquitetura.md)
- [Documentação dos testes](docs/testes.md)
- [Tabela de símbolos](docs/tabela-simbolos.md)
- [Árvore Sintática Abstrata](docs/ast.md):
  arquitetura, diagramas UML, construção dos nós,
  integração com o Parser e tabela de símbolos.


## Escopo e limitações

A versão atual contempla as fases de análise léxica e sintática e a construção da tabela de símbolos. Declarações duplicadas são detectadas e apresentadas, mas ainda não provocam rejeição do programa.

Não estão incluídas a análise semântica, a verificação de tipos, a construção de uma árvore sintática abstrata, a geração de código ou a execução das instruções da linguagem.

Portanto, a aceitação de um programa indica sua conformidade léxica e sintática, não necessariamente sua validade semântica.

## Autoria

Daniela Oliveira — Universidade Federal do Agreste de Pernambuco (UFAPE).

Projeto acadêmico de desenvolvimento individual.
