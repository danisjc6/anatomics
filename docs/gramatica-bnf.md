# Gramática BNF — Anatomics

`ID`, `NUM`, `STRING` e `EOF` são categorias de tokens. ε representa a produção vazia. Os demais terminais são lexemas.

```bnf
<Programa> ::= <ListaDecl> "EOF"
<ListaDecl> ::= <Decl> <ListaDecl> | ε
<Decl> ::= "orgao" <Tipo> "ID" "(" <ParamsOpt> ")" <Bloco> | "musculo" "ID" "(" <ParamsOpt> ")" <Bloco>
<Tipo> ::= "osso" | "nervo"
<ParamsOpt> ::= <Params> | ε
<Params> ::= <Tipo> "ID" <ParamsResto>
<ParamsResto> ::= "," <Tipo> "ID" <ParamsResto> | ε
<Bloco> ::= "{" <ListaComandos> "}"
<ListaComandos> ::= <Comando> <ListaComandos> | ε
<Comando> ::= <Tipo> "ID" ";" | "ID" <ComandoID> | "se" "(" <Expr> ")" <Bloco> <SenaoOpt> | "ciclo" "(" <Expr> ")" <Bloco> | "retorna" <RetornoOpt> ";" | "rompe" ";" | "segue" ";" | "expressa" "(" <Imprimivel> ")" ";" | <Bloco>
<ComandoID> ::= "=" <Expr> ";" | "(" <ArgsOpt> ")" ";"
<SenaoOpt> ::= "senao" <Bloco> | ε
<RetornoOpt> ::= <Expr> | ε
<Imprimivel> ::= "STRING" | <Expr>
<ArgsOpt> ::= <Args> | ε
<Args> ::= <Expr> <ArgsResto>
<ArgsResto> ::= "," <Expr> <ArgsResto> | ε
<Expr> ::= <ExprArit> <ExprRelOpt>
<ExprRelOpt> ::= <OpRel> <ExprArit> | ε
<OpRel> ::= "==" | "!=" | ">" | ">=" | "<" | "<="
<ExprArit> ::= <Termo> <ExprAritResto>
<ExprAritResto> ::= "+" <Termo> <ExprAritResto> | "-" <Termo> <ExprAritResto> | ε
<Termo> ::= <Unario> <TermoResto>
<TermoResto> ::= "*" <Unario> <TermoResto> | "/" <Unario> <TermoResto> | ε
<Unario> ::= "-" <Unario> | <Fator>
<Fator> ::= "NUM" | "contrai" | "relaxa" | "ID" <FatorID> | "(" <Expr> ")"
<FatorID> ::= "(" <ArgsOpt> ")" | ε
```

A gramática aceita programas vazios; a exigência de main e a verificação de tipos são semânticas e não são implementadas.
