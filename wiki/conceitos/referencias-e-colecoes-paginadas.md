---
type: "Conceito"
title: "Referência e coleções paginadas"
description: "Avaliações ficam numa coleção própria referenciando o produto, para não crescer um array sem limite."
tags: ["mongodb", "modelagem", "paginacao"]
status: stable
generated:
  by: "process:llm-wiki"
  at: 2026-12-09
sources:
  - id: "av"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/model/Avaliacao.java"
    title: "Avaliacao.java"
  - id: "repo"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/repository/AvaliacaoRepository.java"
    title: "AvaliacaoRepository.java"
  - id: "svc"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/service/AvaliacaoService.java"
    title: "AvaliacaoService.java"
---

# Referência e coleções paginadas

Embutir as avaliações no produto criaria um *unbounded array*: um produto popular acumularia
milhares de avaliações, o documento ficaria pesado em toda leitura da vitrine e poderia passar de
16 MB.

A coleção `avaliacoes` guarda cada avaliação com `produtoId` e `clienteId`[^av]. A leitura é
paginada, ordenada por `criadoEm` decrescente[^svc][^repo]:

```java
Page<Avaliacao> findByProdutoId(String produtoId, Pageable pageable);
```

# Índices que sustentam o desenho

* `{produtoId: 1, criadoEm: -1}` atende a página de avaliações de um produto já na ordem.
* `{clienteId: 1, produtoId: 1}` único: um cliente avalia cada produto uma vez. A tentativa
  duplicada vira 409.

Veja [Índices no MongoDB](./indices-mongodb.md). Para a vitrine não precisar ler esta coleção, o
produto guarda as métricas; veja [Agregação de métricas](./agregacao-de-metricas.md).

[^av]: [Avaliacao.java](../../src/main/java/br/edu/ifpb/es/bd2/model/Avaliacao.java)
[^repo]: [AvaliacaoRepository.java](../../src/main/java/br/edu/ifpb/es/bd2/repository/AvaliacaoRepository.java)
[^svc]: [AvaliacaoService.java](../../src/main/java/br/edu/ifpb/es/bd2/service/AvaliacaoService.java)
