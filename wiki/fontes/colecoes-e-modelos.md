---
type: "Fonte"
title: "Coleções e classes de modelo"
description: "Resumo do pacote model: os documentos, os subdocumentos e os enums de status."
tags: ["mongodb", "modelo"]
status: stable
generated:
  by: "process:llm-wiki"
  at: 2026-12-09
sources:
  - id: "model"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/model/"
    title: "Pacote model"
---

# Coleções e classes de modelo

O pacote `model/` define o esquema que o MongoDB não impõe[^model].

* **Documentos (`@Document`):** `Usuario`, `Categoria`, `Produto`, `Carrinho`, `Cupom`, `Pedido`,
  `Avaliacao`.
* **Subdocumentos (`*Embedded`):** `EnderecoEmbedded`, `ItemCarrinhoEmbedded`,
  `ItemPedidoEmbedded`, `ClienteSnapshotEmbedded`, `CupomAplicadoEmbedded`, `PagamentoEmbedded`,
  `EntregaEmbedded`, `DevolucaoEmbedded`.
* **Enums:** `Role`, `FormaPagamento`, `StatusPedido`, `StatusPagamento`, `StatusEntrega`,
  `StatusDevolucao`, `StatusCupom`.

Conceitos: [Modelagem orientada a documentos](../conceitos/modelagem-orientada-a-documentos.md),
[Subdocumentos embutidos](../conceitos/subdocumentos-embutidos.md),
[Índices](../conceitos/indices-mongodb.md).

[^model]: [Pacote model](../../src/main/java/br/edu/ifpb/es/bd2/model/)
