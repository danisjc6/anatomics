# Tabela preditiva LL(1)

Para cada produção A → α, insere-se a produção nas células M[A,t] para t em FIRST(α) sem ε; se α é anulável, também para t em FOLLOW(A). A tabela abaixo usa representação esparsa: cada linha lista todas as colunas preenchidas pela produção. Células não listadas indicam erro.

| Nº | Não terminal | Produção (lado direito) | Tokens de antecipação |
|---|---|---|---|
| 1 | Programa | `ListaDecl EOF` | `EOF`, `musculo`, `orgao` |
| 2 | ListaDecl | `Decl ListaDecl` | `musculo`, `orgao` |
| 3 | ListaDecl | `ε` | `EOF` |
| 4 | Decl | `orgao Tipo ID ( ParamsOpt ) Bloco` | `orgao` |
| 5 | Decl | `musculo ID ( ParamsOpt ) Bloco` | `musculo` |
| 6 | Tipo | `osso` | `osso` |
| 7 | Tipo | `nervo` | `nervo` |
| 8 | ParamsOpt | `Params` | `nervo`, `osso` |
| 9 | ParamsOpt | `ε` | `)` |
| 10 | Params | `Tipo ID ParamsResto` | `nervo`, `osso` |
| 11 | ParamsResto | `, Tipo ID ParamsResto` | `,` |
| 12 | ParamsResto | `ε` | `)` |
| 13 | Bloco | `{ ListaComandos }` | `{` |
| 14 | ListaComandos | `Comando ListaComandos` | `ID`, `ciclo`, `expressa`, `nervo`, `osso`, `retorna`, `rompe`, `se`, `segue`, `{` |
| 15 | ListaComandos | `ε` | `}` |
| 16 | Comando | `Tipo ID ;` | `nervo`, `osso` |
| 17 | Comando | `ID ComandoID` | `ID` |
| 18 | Comando | `se ( Expr ) Bloco SenaoOpt` | `se` |
| 19 | Comando | `ciclo ( Expr ) Bloco` | `ciclo` |
| 20 | Comando | `retorna RetornoOpt ;` | `retorna` |
| 21 | Comando | `rompe ;` | `rompe` |
| 22 | Comando | `segue ;` | `segue` |
| 23 | Comando | `expressa ( Imprimivel ) ;` | `expressa` |
| 24 | Comando | `Bloco` | `{` |
| 25 | ComandoID | `= Expr ;` | `=` |
| 26 | ComandoID | `( ArgsOpt ) ;` | `(` |
| 27 | SenaoOpt | `senao Bloco` | `senao` |
| 28 | SenaoOpt | `ε` | `ID`, `ciclo`, `expressa`, `nervo`, `osso`, `retorna`, `rompe`, `se`, `segue`, `{`, `}` |
| 29 | RetornoOpt | `Expr` | `(`, `-`, `ID`, `NUM`, `contrai`, `relaxa` |
| 30 | RetornoOpt | `ε` | `;` |
| 31 | Imprimivel | `STRING` | `STRING` |
| 32 | Imprimivel | `Expr` | `(`, `-`, `ID`, `NUM`, `contrai`, `relaxa` |
| 33 | ArgsOpt | `Args` | `(`, `-`, `ID`, `NUM`, `contrai`, `relaxa` |
| 34 | ArgsOpt | `ε` | `)` |
| 35 | Args | `Expr ArgsResto` | `(`, `-`, `ID`, `NUM`, `contrai`, `relaxa` |
| 36 | ArgsResto | `, Expr ArgsResto` | `,` |
| 37 | ArgsResto | `ε` | `)` |
| 38 | Expr | `ExprArit ExprRelOpt` | `(`, `-`, `ID`, `NUM`, `contrai`, `relaxa` |
| 39 | ExprRelOpt | `OpRel ExprArit` | `!=`, `<`, `<=`, `==`, `>`, `>=` |
| 40 | ExprRelOpt | `ε` | `)`, `,`, `;` |
| 41 | OpRel | `==` | `==` |
| 42 | OpRel | `!=` | `!=` |
| 43 | OpRel | `>` | `>` |
| 44 | OpRel | `>=` | `>=` |
| 45 | OpRel | `<` | `<` |
| 46 | OpRel | `<=` | `<=` |
| 47 | ExprArit | `Termo ExprAritResto` | `(`, `-`, `ID`, `NUM`, `contrai`, `relaxa` |
| 48 | ExprAritResto | `+ Termo ExprAritResto` | `+` |
| 49 | ExprAritResto | `- Termo ExprAritResto` | `-` |
| 50 | ExprAritResto | `ε` | `!=`, `)`, `,`, `;`, `<`, `<=`, `==`, `>`, `>=` |
| 51 | Termo | `Unario TermoResto` | `(`, `-`, `ID`, `NUM`, `contrai`, `relaxa` |
| 52 | TermoResto | `* Unario TermoResto` | `*` |
| 53 | TermoResto | `/ Unario TermoResto` | `/` |
| 54 | TermoResto | `ε` | `!=`, `)`, `+`, `,`, `-`, `;`, `<`, `<=`, `==`, `>`, `>=` |
| 55 | Unario | `- Unario` | `-` |
| 56 | Unario | `Fator` | `(`, `ID`, `NUM`, `contrai`, `relaxa` |
| 57 | Fator | `NUM` | `NUM` |
| 58 | Fator | `contrai` | `contrai` |
| 59 | Fator | `relaxa` | `relaxa` |
| 60 | Fator | `ID FatorID` | `ID` |
| 61 | Fator | `( Expr )` | `(` |
| 62 | FatorID | `( ArgsOpt )` | `(` |
| 63 | FatorID | `ε` | `!=`, `)`, `*`, `+`, `,`, `-`, `/`, `;`, `<`, `<=`, `==`, `>`, `>=` |

## Verificação

- Não terminais: 27
- Produções: 63
- Células preenchidas: 164
- Células com conflitos: 0

Como nenhuma célula contém mais de uma produção, a gramática é LL(1).
