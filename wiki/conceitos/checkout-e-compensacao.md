---
type: "Conceito"
title: "Checkout e compensação"
description: "Sem transação multi-documento, o checkout desfaz as baixas de estoque já feitas quando um passo falha."
tags: ["mongodb", "transacao", "checkout", "acid"]
status: stable
generated:
  by: "process:llm-wiki"
  at: 2026-12-09
sources:
  - id: "ps"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/service/PedidoService.java"
    title: "PedidoService.java"
  - id: "test"
    resource: "../../src/test/java/br/edu/ifpb/es/bd2/PedidoServiceTest.java"
    title: "PedidoServiceTest.java"
---

# Checkout e compensação

O checkout mexe em vários documentos: um produto por item, o pedido novo e o carrinho. O MongoDB
garante atomicidade **por documento**; atomicidade entre documentos exigiria uma transação
multi-documento, que depende de *replica set*. O projeto não a usa e aplica **compensação**[^ps]:

1. Valida cliente, carrinho não vazio, cupom e endereço antes de tocar no estoque.
2. Para cada item, baixa o estoque com a [operação atômica](./operacoes-atomicas-de-estoque.md) e
   guarda o item debitado.
3. Salva o pedido com o [snapshot](./snapshot-do-pedido.md).
4. Se algum passo falhar, devolve o estoque de cada item já debitado e relança o erro. Falhas na
   devolução são anexadas como `suppressed`, para não esconder a causa original.
5. Só depois do pedido salvo apaga o carrinho.

# O que isso garante e o que não garante

* O estoque nunca fica negativo e uma falha comum não deixa estoque preso.
* Há uma janela em que o estoque já baixou e o pedido ainda não existe; outra compra vê o estoque
  menor. Se o processo morrer nessa janela, a compensação não roda.
* Os testes cobrem a devolução quando um item falha no meio[^test].

No modelo relacional a mesma operação cabe numa transação ACID. A comparação é o principal ponto
de discussão entre os dois modelos.

[^ps]: [PedidoService.java](../../src/main/java/br/edu/ifpb/es/bd2/service/PedidoService.java)
[^test]: [PedidoServiceTest.java](../../src/test/java/br/edu/ifpb/es/bd2/PedidoServiceTest.java)
