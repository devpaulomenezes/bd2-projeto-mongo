---
type: "Conceito"
title: "Snapshot do pedido"
description: "O pedido congela preço, nome, desconto, cliente e endereço do momento da compra."
tags: ["mongodb", "pedido", "snapshot"]
status: stable
generated:
  by: "process:llm-wiki"
  at: 2026-12-09
sources:
  - id: "ps"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/service/PedidoService.java"
    title: "PedidoService.java"
  - id: "ip"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/model/ItemPedidoEmbedded.java"
    title: "ItemPedidoEmbedded.java"
  - id: "readme"
    resource: "../../README.md"
    title: "README do projeto"
---

# Snapshot do pedido

Um pedido registra um fato passado. Se ele guardasse só o `produtoId`, uma mudança de preço
alteraria o valor de compras antigas. Por isso o checkout copia para o pedido os valores do
momento[^readme]:

* `ItemPedidoEmbedded.de(produto, quantidade)` grava nome, preço unitário e subtotal[^ip];
* `ClienteSnapshotEmbedded` guarda nome e e-mail do cliente;
* o endereço de entrega é copiado (o informado, ou o primeiro cadastrado);
* o cupom aplicado guarda o código e o percentual.

O `produtoId` continua no item, para relatórios e devolução de estoque, mas nada no pedido depende
do produto atual.

# Cálculo

Subtotal é a soma dos itens; desconto é `subtotal × percentual / 100`, arredondado `HALF_UP` com 2
casas; total é subtotal menos desconto[^ps]. Os valores usam `BigDecimal`; veja
[Dinheiro com Decimal128](./dinheiro-com-decimal128.md).

[^ps]: [PedidoService.java](../../src/main/java/br/edu/ifpb/es/bd2/service/PedidoService.java)
[^ip]: [ItemPedidoEmbedded.java](../../src/main/java/br/edu/ifpb/es/bd2/model/ItemPedidoEmbedded.java)
[^readme]: [README do projeto](../../README.md)
