# Documentação dos testes — Anatomics

## 1. Objetivo e metodologia

Os testes automatizados utilizam JUnit Jupiter 5.11.4 e Maven Surefire 3.5.2. A estratégia combina testes unitários de tokens e reconhecimento léxico, testes sintáticos com entradas controladas e testes de integração entre Lexer e Parser. Casos positivos verificam aceitação; casos negativos verificam o lançamento da exceção apropriada.

## 2. Organização da suíte

| Classe | Testes | Finalidade |
|---|---:|---|
| TokenTest | 5 | Estrutura de tokens e exceções léxicas |
| LexerTest | 23 | Palavras reservadas, identificadores, literais, operadores, delimitadores, comentários, posições e erros |
| ParserTest | 21 | Declarações, tipos, parâmetros e blocos |
| ComandosTest | 38 | Atribuições, chamadas, condicionais, laços, retornos e impressão |
| ExpressoesTest | 40 | Expressões aritméticas, relacionais, unárias e chamadas em expressões |
| IntegracaoTest | 20 | Programas completos, arquivos de exemplo e entradas inválidas |
| SymbolTest | 6 | Dados dos símbolos e imutabilidade |
| ScopeTest | 8 | Escopos, duplicidades e resolução |
| SymbolTableTest | 12 | Gerenciamento hierárquico da tabela |
| ParserSymbolTableTest | 16 | Integração do Parser com a tabela |
| **Total** | **189** | |

A distribuição de todas as classes foi confirmada pelo log de 01/01/2027.

## 3. Cobertura funcional

| Requisito | Evidência de teste |
|---|---|
| Tipos inteiro e booleano | LexerTest, ParserTest |
| Funções e procedimentos com ou sem parâmetros | ParserTest, IntegracaoTest |
| Declarações locais e atribuições | ParserTest, ComandosTest |
| Chamadas com ou sem argumentos | ComandosTest, ExpressoesTest |
| Condicionais e repetição | ComandosTest, IntegracaoTest |
| Retorno, interrupção e continuação | ComandosTest, IntegracaoTest |
| Impressão de constantes, variáveis e expressões | ComandosTest, ExpressoesTest |
| Operadores aritméticos e relacionais | LexerTest, ExpressoesTest |
| Comentários e posição de tokens | LexerTest, IntegracaoTest |
| Erros léxicos e sintáticos | Todas as suítes pertinentes |

| Construção da tabela de símbolos | SymbolTest, ScopeTest, SymbolTableTest, ParserSymbolTableTest |
| Assinaturas, shadowing, duplicidades e restauração de escopos | ParserSymbolTableTest |

## 4. Arquivos de integração

| Arquivo | Resultado esperado |
|---|---|
| `exemplos/programa.anat` | Aceitação léxica e sintática |
| `exemplos/programa_completo.anat` | Aceitação de programa que reúne os requisitos |
| `exemplos/erro_lexico.anat` | LexicalException por caractere inválido |
| `exemplos/erro_sintatico.anat` | Lexer aceita; Parser rejeita ausência de ponto e vírgula |

O exemplo `exemplos/tabela_simbolos.anat` foi validado manualmente: 131 tokens, 12 símbolos e 7 escopos.

Os testes que leem esses arquivos devem ser executados a partir da raiz do projeto.

## 5. Teste de regressão CRLF

Durante a integração foi identificado que o reconhecimento de comentários de linha não interrompia o consumo ao encontrar CR. Como `advance()` consome CRLF em conjunto, a linha seguinte poderia ser descartada. A correção passou a interromper o comentário tanto em LF quanto em CR. Foi acrescentado um teste de regressão com a entrada `// Comentario\r\nosso x;`, esperando OSSO, ID, SEMICOLON e EOF.

## 6. Reprodução dos testes

```bash
mvn clean test
mvn test -Dtest=LexerTest
mvn test -Dtest=IntegracaoTest
mvn test -Dtest=SymbolTest,ScopeTest,SymbolTableTest
mvn test -Dtest=ParserSymbolTableTest
mvn clean package
```

Para consultar os relatórios individuais, utilize `target/surefire-reports/` após a execução.

## 7. Resultados confirmados

Execução registrada em 01/12/2026, às 17:40:56 (UTC-03:00), com OpenJDK 21.0.13.1, Maven 3.9.12, Ubuntu amd64 e UTF-8. O código estava no commit `1153ecc` da branch `main`.

```text
Tests run: 147, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 0.753 s
Finished at: 2026-12-01T17:40:56-03:00
```

| Indicador | Resultado |
|---|---:|
| Executados | 147 |
| Aprovados | 147 |
| Falhas | 0 |
| Erros | 0 |
| Ignorados | 0 |
| Taxa de aprovação | 100% |

O tempo informado corresponde à execução Maven registrada, não a um benchmark de desempenho.

### Atualização de 01/01/2027

```text
Tests run: 189, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Foram aprovados os 147 testes anteriores e os 42 novos (26 unitários e 16 de integração), totalizando 189 testes e 100% de aprovação. O log fornecido não inclui o tempo total nem o hash do commit desta execução.

## 8. Validação manual do JAR

```bash
mvn clean package
java -jar target/anatomics-1.0-SNAPSHOT.jar exemplos/programa_completo.anat
java -jar target/anatomics-1.0-SNAPSHOT.jar exemplos/erro_lexico.anat
java -jar target/anatomics-1.0-SNAPSHOT.jar exemplos/erro_sintatico.anat
java -jar target/anatomics-1.0-SNAPSHOT.jar exemplos/inexistente.anat
```

O resultado esperado é código de saída 0 para entrada válida e 1 para falhas tratadas. O funcionamento do executável foi confirmado pela desenvolvedora; não foram fornecidos logs individuais de todos os comandos manuais.

## 9. Limitações da validação

A taxa de aprovação não equivale a 100% de cobertura de linhas ou ramificações; não foi apresentada medição por ferramenta de cobertura. Os testes verificam reconhecimento léxico e sintático e construção da tabela de símbolos, não execução de programas, resultados aritméticos, compatibilidade de tipos ou outras propriedades semânticas. A ausência de conflitos LL(1) deve ser demonstrada separadamente pela análise formal da gramática.
