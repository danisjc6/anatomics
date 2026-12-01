# Conjuntos FIRST e FOLLOW

FIRST contém os terminais iniciais possíveis e ε quando aplicável. FOLLOW contém os terminais que podem suceder um não terminal. `$` é o marcador formal externo de fim da derivação, distinto do token EOF explícito. Os conjuntos foram calculados iterativamente até estabilização.

| Não terminal | FIRST | FOLLOW |
|---|---|---|
| Programa | `EOF`, `musculo`, `orgao` | `$` |
| ListaDecl | `musculo`, `orgao`, `ε` | `EOF` |
| Decl | `musculo`, `orgao` | `EOF`, `musculo`, `orgao` |
| Tipo | `nervo`, `osso` | `ID` |
| ParamsOpt | `nervo`, `osso`, `ε` | `)` |
| Params | `nervo`, `osso` | `)` |
| ParamsResto | `,`, `ε` | `)` |
| Bloco | `{` | `EOF`, `ID`, `ciclo`, `expressa`, `musculo`, `nervo`, `orgao`, `osso`, `retorna`, `rompe`, `se`, `segue`, `senao`, `{`, `}` |
| ListaComandos | `ID`, `ciclo`, `expressa`, `nervo`, `osso`, `retorna`, `rompe`, `se`, `segue`, `{`, `ε` | `}` |
| Comando | `ID`, `ciclo`, `expressa`, `nervo`, `osso`, `retorna`, `rompe`, `se`, `segue`, `{` | `ID`, `ciclo`, `expressa`, `nervo`, `osso`, `retorna`, `rompe`, `se`, `segue`, `{`, `}` |
| ComandoID | `(`, `=` | `ID`, `ciclo`, `expressa`, `nervo`, `osso`, `retorna`, `rompe`, `se`, `segue`, `{`, `}` |
| SenaoOpt | `senao`, `ε` | `ID`, `ciclo`, `expressa`, `nervo`, `osso`, `retorna`, `rompe`, `se`, `segue`, `{`, `}` |
| RetornoOpt | `(`, `-`, `ID`, `NUM`, `contrai`, `relaxa`, `ε` | `;` |
| Imprimivel | `(`, `-`, `ID`, `NUM`, `STRING`, `contrai`, `relaxa` | `)` |
| ArgsOpt | `(`, `-`, `ID`, `NUM`, `contrai`, `relaxa`, `ε` | `)` |
| Args | `(`, `-`, `ID`, `NUM`, `contrai`, `relaxa` | `)` |
| ArgsResto | `,`, `ε` | `)` |
| Expr | `(`, `-`, `ID`, `NUM`, `contrai`, `relaxa` | `)`, `,`, `;` |
| ExprRelOpt | `!=`, `<`, `<=`, `==`, `>`, `>=`, `ε` | `)`, `,`, `;` |
| OpRel | `!=`, `<`, `<=`, `==`, `>`, `>=` | `(`, `-`, `ID`, `NUM`, `contrai`, `relaxa` |
| ExprArit | `(`, `-`, `ID`, `NUM`, `contrai`, `relaxa` | `!=`, `)`, `,`, `;`, `<`, `<=`, `==`, `>`, `>=` |
| ExprAritResto | `+`, `-`, `ε` | `!=`, `)`, `,`, `;`, `<`, `<=`, `==`, `>`, `>=` |
| Termo | `(`, `-`, `ID`, `NUM`, `contrai`, `relaxa` | `!=`, `)`, `+`, `,`, `-`, `;`, `<`, `<=`, `==`, `>`, `>=` |
| TermoResto | `*`, `/`, `ε` | `!=`, `)`, `+`, `,`, `-`, `;`, `<`, `<=`, `==`, `>`, `>=` |
| Unario | `(`, `-`, `ID`, `NUM`, `contrai`, `relaxa` | `!=`, `)`, `*`, `+`, `,`, `-`, `/`, `;`, `<`, `<=`, `==`, `>`, `>=` |
| Fator | `(`, `ID`, `NUM`, `contrai`, `relaxa` | `!=`, `)`, `*`, `+`, `,`, `-`, `/`, `;`, `<`, `<=`, `==`, `>`, `>=` |
| FatorID | `(`, `ε` | `!=`, `)`, `*`, `+`, `,`, `-`, `/`, `;`, `<`, `<=`, `==`, `>`, `>=` |
