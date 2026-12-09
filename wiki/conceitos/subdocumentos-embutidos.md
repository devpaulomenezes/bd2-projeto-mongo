---
type: "Conceito"
title: "Subdocumentos embutidos"
description: "Itens de carrinho e de pedido, pagamento, entrega e endereços ficam dentro do documento pai."
tags: ["mongodb", "modelagem", "embedded"]
status: stable
generated:
  by: "process:llm-wiki"
  at: 2026-12-09
sources:
  - id: "car"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/model/Carrinho.java"
    title: "Carrinho.java"
  - id: "ped"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/model/Pedido.java"
    title: "Pedido.java"
  - id: "usu"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/model/Usuario.java"
    title: "Usuario.java"
---

# Subdocumentos embutidos

Um subdocumento é um objeto guardado dentro de outro documento. Ele substitui a tabela associativa
e a chave composta do modelo relacional (`ItemCarrinhoId`, `ItemPedidoId`).

* `Carrinho.itens` é uma lista de `ItemCarrinhoEmbedded`[^car].
* `Pedido` embute `itens`, `pagamento`, `entrega`, `devolucao`, `cupom` e um snapshot do
  `cliente`[^ped].
* `Usuario.enderecos` é uma lista de `EnderecoEmbedded`[^usu].

# Por que funciona aqui

* **Uma leitura traz tudo:** o pedido inteiro sai num único acesso por `_id`.
* **Escrita atômica:** no MongoDB a atualização de **um** documento é atômica, com todos os
  subdocumentos. Trocar a quantidade de um item e o `atualizadoEm` do carrinho nunca fica pela
  metade.
* **Tamanho limitado:** carrinho e pedido têm poucos itens. Um documento tem limite de 16 MB, por
  isso o que cresce sem limite não é embutido; veja
  [Referência e coleções paginadas](./referencias-e-colecoes-paginadas.md).

[^car]: [Carrinho.java](../../src/main/java/br/edu/ifpb/es/bd2/model/Carrinho.java)
[^ped]: [Pedido.java](../../src/main/java/br/edu/ifpb/es/bd2/model/Pedido.java)
[^usu]: [Usuario.java](../../src/main/java/br/edu/ifpb/es/bd2/model/Usuario.java)
