---
type: "Conceito"
title: "Limpeza de carrinhos"
description: "Um job agendado apaga carrinhos inativos e remove itens de produtos que não existem mais."
tags: ["mongodb", "agendamento", "carrinho"]
status: stable
generated:
  by: "process:llm-wiki"
  at: 2026-12-09
sources:
  - id: "svc"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/service/CarrinhoLimpezaService.java"
    title: "CarrinhoLimpezaService.java"
  - id: "sch"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/scheduler/CarrinhoLimpezaScheduler.java"
    title: "CarrinhoLimpezaScheduler.java"
---

# Limpeza de carrinhos

Sem chave estrangeira, apagar um produto não remove os itens que apontam para ele nos carrinhos.
A integridade referencial passa a ser responsabilidade da aplicação.

`CarrinhoLimpezaService.executar`[^svc]:

1. apaga carrinhos sem atualização há mais de `carrinho.limpeza.dias-inatividade` dias (padrão 7);
2. busca de uma vez os produtos citados nos carrinhos restantes;
3. remove os itens de produtos que não existem mais;
4. apaga os carrinhos que ficaram vazios.

Roda todo dia às 3h (`carrinho.limpeza.cron`) e também por `POST /carrinhos/limpeza`[^sch].

Alternativa do próprio MongoDB: um índice TTL em `atualizadoEm` apagaria carrinhos inativos sem
código, mas não limparia itens órfãos.

[^svc]: [CarrinhoLimpezaService.java](../../src/main/java/br/edu/ifpb/es/bd2/service/CarrinhoLimpezaService.java)
[^sch]: [CarrinhoLimpezaScheduler.java](../../src/main/java/br/edu/ifpb/es/bd2/scheduler/CarrinhoLimpezaScheduler.java)
