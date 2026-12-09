---
type: "Conceito"
title: "Dinheiro com Decimal128"
description: "Preços e totais são gravados como Decimal128 para comparar e somar sem erro de ponto flutuante."
tags: ["mongodb", "tipos", "dinheiro"]
status: stable
generated:
  by: "process:llm-wiki"
  at: 2026-12-09
sources:
  - id: "prod"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/model/Produto.java"
    title: "Produto.java"
  - id: "ps"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/service/ProdutoService.java"
    title: "ProdutoService.java"
---

# Dinheiro com Decimal128

O Spring Data grava `BigDecimal` como **string** por padrão. Com string, a comparação de faixa de
preço é lexicográfica: `"10.00" < "9.00"`. Com `double`, `0.1 + 0.2` não dá `0.3`.

Os campos de dinheiro usam[^prod]:

```java
@Field(targetType = FieldType.DECIMAL128)
private BigDecimal preco;
```

`Decimal128` é o tipo decimal de 128 bits do BSON: exato e comparável numericamente. O filtro de
faixa de preço da vitrine monta os limites como `Decimal128`[^ps]. `Pedido` usa o mesmo tipo em
subtotal, desconto e total.

[^prod]: [Produto.java](../../src/main/java/br/edu/ifpb/es/bd2/model/Produto.java)
[^ps]: [ProdutoService.java](../../src/main/java/br/edu/ifpb/es/bd2/service/ProdutoService.java)
