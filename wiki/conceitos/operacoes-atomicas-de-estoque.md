---
type: "Conceito"
title: "Operações atômicas de estoque"
description: "A baixa de estoque filtra e decrementa na mesma operação, então compras simultâneas não deixam o estoque negativo."
tags: ["mongodb", "concorrencia", "atomicidade"]
status: stable
generated:
  by: "process:llm-wiki"
  at: 2026-12-09
sources:
  - id: "ps"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/service/ProdutoService.java"
    title: "ProdutoService.java"
---

# Operações atômicas de estoque

Ler o estoque, conferir na aplicação e gravar o novo valor tem uma janela: duas compras leem 1,
as duas conferem e as duas gravam 0, vendendo o mesmo item duas vezes.

O projeto junta a conferência e a escrita numa única operação no servidor[^ps]:

```java
Query comEstoque = porId(id).addCriteria(Criteria.where("estoque").gte(quantidade));
mongoTemplate.findAndModify(comEstoque, new Update().inc("estoque", -quantidade), Produto.class);
```

* O filtro `estoque >= quantidade` e o `$inc` são aplicados atomicamente no documento.
* Se nenhum documento casa, o retorno é `null`: ou o produto não existe (404) ou o estoque é
  insuficiente (`EstoqueInsuficienteException`).
* A devolução usa `$inc` positivo, sem ler antes.

É o equivalente ao `UPDATE ... WHERE estoque >= ?` do mundo relacional. O uso no checkout está em
[Checkout e compensação](./checkout-e-compensacao.md).

[^ps]: [ProdutoService.java](../../src/main/java/br/edu/ifpb/es/bd2/service/ProdutoService.java)
