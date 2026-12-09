---
type: "Conceito"
title: "Agregação de métricas de avaliação"
description: "Um pipeline $match e $group recalcula média e total de avaliações e grava o resultado no produto."
tags: ["mongodb", "agregacao"]
status: stable
generated:
  by: "process:llm-wiki"
  at: 2026-12-09
sources:
  - id: "repo"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/repository/AvaliacaoRepository.java"
    title: "AvaliacaoRepository.java"
  - id: "svc"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/service/AvaliacaoService.java"
    title: "AvaliacaoService.java"
---

# Agregação de métricas de avaliação

O *aggregation pipeline* processa documentos em estágios. Para as métricas de um produto[^repo]:

```json
{ "$match": { "produtoId": "<id>" } }
{ "$group": { "_id": null, "media": { "$avg": "$nota" }, "total": { "$sum": 1 } } }
```

* `$match` vem primeiro para usar o índice `{produtoId, criadoEm}` e reduzir o volume.
* `$group` com `_id: null` junta tudo num único resultado.

# Quando recalcular

Criar, editar e apagar uma avaliação chamam `recalcularMetricas`, que agrega de novo e grava
`mediaAvaliacoes` (arredondada) e `totalAvaliacoes` no produto[^svc]. Recalcular a partir da
coleção, em vez de somar e subtrair, corrige sozinho qualquer divergência.

O resultado vai para o produto por causa da
[desnormalização de leitura](./desnormalizacao-de-leitura.md).

[^repo]: [AvaliacaoRepository.java](../../src/main/java/br/edu/ifpb/es/bd2/repository/AvaliacaoRepository.java)
[^svc]: [AvaliacaoService.java](../../src/main/java/br/edu/ifpb/es/bd2/service/AvaliacaoService.java)
