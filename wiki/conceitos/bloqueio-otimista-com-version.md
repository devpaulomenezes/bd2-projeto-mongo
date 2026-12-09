---
type: "Conceito"
title: "Bloqueio otimista com @Version"
description: "O pedido tem um campo de versão; gravar com a versão velha falha e a API responde 409."
tags: ["mongodb", "concorrencia", "versao"]
status: stable
generated:
  by: "process:llm-wiki"
  at: 2026-12-09
sources:
  - id: "ped"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/model/Pedido.java"
    title: "Pedido.java"
  - id: "geh"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/exception/GlobalExceptionHandler.java"
    title: "GlobalExceptionHandler.java"
---

# Bloqueio otimista com @Version

`Pedido` tem `@Version private Long versao`[^ped]. Em cada `save`, o Spring Data filtra pelo `_id`
**e** pela versão lida e incrementa a versão. Se outro processo gravou antes, nenhum documento
casa e a operação lança `OptimisticLockingFailureException`, que vira 409[^geh].

É otimista porque nada fica travado entre a leitura e a escrita: o conflito só custa quando
acontece.

# Onde não é preciso

O estoque de produto não usa `@Version`: a baixa é uma
[operação atômica](./operacoes-atomicas-de-estoque.md) que não depende do valor lido. A edição de
produto usa `$set` direto, então duas edições simultâneas seguem a regra "a última gravação vence".

[^ped]: [Pedido.java](../../src/main/java/br/edu/ifpb/es/bd2/model/Pedido.java)
[^geh]: [GlobalExceptionHandler.java](../../src/main/java/br/edu/ifpb/es/bd2/exception/GlobalExceptionHandler.java)
