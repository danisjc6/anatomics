
# Tabela de Símbolos — Anatomics

## 1. Introdução

A tabela de símbolos é uma estrutura de dados utilizada
pelo compilador Anatomics para armazenar e organizar
informações sobre os identificadores declarados em um
programa.

Sua construção ocorre durante a análise sintática,
por meio de ações associadas às produções da gramática
LL(1), sem modificar as regras sintáticas da linguagem.

A tabela de símbolos constitui a base para a implementação
posterior da análise semântica e da geração de código.

## 2. Objetivos

- Armazenar os identificadores declarados.
- Identificar suas categorias e tipos de dados.
- Organizar os símbolos em escopos hierárquicos.
- Registrar assinaturas de funções e procedimentos.
- Detectar declarações duplicadas no mesmo escopo.
- Registrar a localização das declarações no código-fonte.
- Disponibilizar mecanismos de resolução de identificadores.

## 3. Estrutura da implementação

As classes responsáveis pela tabela de símbolos estão
localizadas no pacote anatomics.symbol.

| Classe | Responsabilidade |
|---|---|
| DataType | Representação dos tipos de dados |
| SymbolKind | Classificação dos símbolos |
| Symbol | Armazenamento das informações de um identificador |
| Scope | Gerenciamento de um escopo |
| SymbolTable | Gerenciamento hierárquico dos escopos |
| SymbolTablePrinter | Apresentação da tabela no terminal |

## 4. Tipos de dados

| Tipo | Representação interna | Significado |
|---|---|---|
| osso | OSSO | Número inteiro |
| nervo | NERVO | Valor booleano |
| Sem retorno | VOID | Ausência de valor de retorno |

VOID é uma representação interna do compilador e não
constitui uma palavra reservada da linguagem Anatomics.

## 5. Categorias de símbolos

| Categoria | Representação interna |
|---|---|
| Variável | VARIABLE |
| Parâmetro | PARAMETER |
| Função | FUNCTION |
| Procedimento | PROCEDURE |

## 6. Informações armazenadas

Cada símbolo possui:

- Nome do identificador.
- Categoria.
- Tipo de dado ou tipo de retorno.
- Linha da declaração.
- Coluna da declaração.
- Lista ordenada dos tipos dos parâmetros, quando aplicável.

O escopo ao qual pertence um símbolo é determinado pela
estrutura hierárquica da tabela de símbolos.

## 7. Organização dos escopos

A tabela utiliza uma estrutura hierárquica de escopos.

O escopo global armazena as funções e os procedimentos
declarados no programa.

Cada função ou procedimento possui um escopo próprio,
no qual são registrados seus parâmetros e suas variáveis
locais.

Os comandos se, senao, ciclo e os blocos independentes
criam novos escopos internos.

Os escopos encerrados permanecem armazenados para
consulta, documentação e apresentação da tabela.

## 8. Regras de visibilidade

1. Um identificador pode ser declarado apenas uma vez
   no mesmo escopo.

2. Parâmetros e variáveis locais do corpo principal de
   uma rotina compartilham o mesmo escopo.

3. Identificadores com o mesmo nome podem existir em
   escopos distintos.

4. Um identificador declarado em um escopo interno pode
   ocultar um identificador de mesmo nome declarado em
   um escopo ancestral (shadowing).

5. A resolução de um identificador começa no escopo
   consultado e prossegue pelos seus escopos ancestrais.

6. Símbolos de escopos irmãos ou descendentes não são
   acessíveis por esse mecanismo de resolução.

7. Declarações duplicadas são registradas separadamente,
   preservando-se a primeira declaração na tabela.

## 9. Integração com o Parser

A construção da tabela ocorre durante a execução do
analisador sintático descendente recursivo.

| Método do Parser | Responsabilidade |
|---|---|
| decl() | Registrar funções e procedimentos |
| tipo() | Recuperar o tipo de dado |
| paramsOpt() | Recuperar a assinatura dos parâmetros |
| params() | Processar a lista de parâmetros |
| paramsResto() | Processar parâmetros adicionais |
| registrarParametro() | Registrar um parâmetro |
| declaracaoVariavel() | Registrar uma variável |
| blocoPrincipal() | Processar o corpo principal da rotina |
| bloco() | Criar e encerrar escopos internos |
| getSymbolTable() | Disponibilizar a tabela construída |
| getDuplicateDeclarations() | Recuperar duplicidades |

A entrada e a saída dos escopos são protegidas por
estruturas try/finally, garantindo a restauração do
escopo anterior mesmo diante de erros sintáticos.

## 10. Complexidade computacional

Cada escopo utiliza uma estrutura LinkedHashMap para
armazenar seus símbolos.

A inserção e a consulta local apresentam complexidade
média O(1).

A resolução hierárquica apresenta complexidade média
O(h), em que h representa a quantidade de escopos
consultados na cadeia de ancestrais.

A memória utilizada é proporcional à quantidade de
símbolos, escopos, tipos de parâmetros e registros
de declarações duplicadas armazenados.

## 11. Exemplo de utilização

O arquivo exemplos/tabela_simbolos.anat demonstra:

- Declarações de funções e procedimentos.
- Parâmetros formais.
- Variáveis locais.
- Escopos condicionais.
- Escopos de repetição.
- Identificadores de mesmo nome em escopos distintos.

Para executar:

    mvn clean package

    java -jar target/anatomics-1.2.0.jar \
        exemplos/tabela_simbolos.anat

Resultado observado:

- 131 tokens.
- 12 símbolos.
- 7 escopos.
- 2 funções.
- 1 procedimento.
- 3 parâmetros.
- 6 variáveis.

## 12. Validação

A implementação é avaliada por 26 testes unitários
e 16 testes de integração específicos da tabela
de símbolos.

Os testes verificam:

- Criação e armazenamento de símbolos.
- Organização hierárquica dos escopos.
- Resolução de identificadores.
- Shadowing.
- Assinaturas de funções e procedimentos.
- Detecção de declarações duplicadas.
- Registro de linhas e colunas.
- Restauração dos escopos após erros sintáticos.

## 13. Limitações atuais

A construção da tabela de símbolos não representa
uma análise semântica completa.

Nesta versão, as declarações duplicadas são detectadas,
mas não provocam a rejeição do programa.

Ainda não são realizadas verificações completas de:

- Utilização de identificadores não declarados.
- Utilização de variáveis antes da declaração.
- Compatibilidade de tipos.
- Quantidade e tipos dos argumentos das chamadas.
- Compatibilidade dos valores de retorno.
- Existência e assinatura da função principal.
- Validade contextual dos comandos rompe e segue.
- Inicialização de variáveis.

Essas verificações serão implementadas na etapa
de análise semântica.

## 14. Trabalhos futuros

- Implementação da árvore sintática abstrata (AST).
- Desenvolvimento do analisador semântico.
- Implementação de uma representação intermediária.
- Geração de código-alvo.
- Avaliação de técnicas de otimização.


## Integração com a Árvore Sintática Abstrata

A implementação da AST ampliou a integração entre
o analisador sintático e a tabela de símbolos.

Cada objeto Block da AST está associado ao objeto
Scope correspondente.

O Parser mantém essa associação utilizando:

    Map<Block, Scope> blockScopes

A implementação utiliza IdentityHashMap para distinguir
os blocos pela identidade dos objetos.

A consulta pode ser realizada pelos métodos:

    parser.getScope(block)
    parser.getBlockScopes()

Essa associação permitirá que o futuro analisador
semântico identifique o contexto de cada bloco e
realize consultas aos símbolos visíveis em seu escopo.

A AST permanece independente da tabela de símbolos,
evitando duplicação de informações e dependências
diretas entre seus nós e os objetos Scope.

As declarações duplicadas são preservadas na AST,
enquanto a tabela de símbolos mantém a primeira
declaração registrada no respectivo escopo.

Mais informações estão disponíveis na documentação
da [Árvore Sintática Abstrata](ast.md).
