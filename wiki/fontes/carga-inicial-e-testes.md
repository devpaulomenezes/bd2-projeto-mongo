---
type: "Fonte"
title: "Carga inicial e testes"
description: "Como recriar os dados de exemplo e como rodar os testes, com e sem um MongoDB real."
tags: ["seed", "testes"]
status: stable
generated:
  by: "process:llm-wiki"
  at: 2026-12-09
sources:
  - id: "seed"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/service/SeedService.java"
    title: "SeedService.java"
  - id: "it"
    resource: "../../src/test/java/br/edu/ifpb/es/bd2/CatalogoMongoIntegrationTest.java"
    title: "CatalogoMongoIntegrationTest.java"
  - id: "readme"
    resource: "../../README.md"
    title: "README do projeto"
---

# Carga inicial e testes

`POST /api/seed/reset` apaga as 7 coleções e cria os dados de exemplo: categorias, usuários de
cada papel, produtos e cupons (`BEMVINDO10` e `FRETE15` ativos, `BLACKFRIDAY30` inativo e
`VERAO2025` expirado)[^seed]. Carrinhos, pedidos e avaliações nascem do uso da API. A conexão vem de
`spring.data.mongodb.uri` em `application.properties`, que fica fora do Git[^readme].

# Testes

* Os testes de serviço e de controller usam dublês e não precisam de banco.
* `CatalogoMongoIntegrationTest` roda contra um MongoDB real, e só quando a variável
  `BD2_TEST_MONGODB_URI` está definida[^it].
* `WikiOkfTest` valida este wiki; veja [AGENTS.md](../AGENTS.md).

[^seed]: [SeedService.java](../../src/main/java/br/edu/ifpb/es/bd2/service/SeedService.java)
[^it]: [CatalogoMongoIntegrationTest.java](../../src/test/java/br/edu/ifpb/es/bd2/CatalogoMongoIntegrationTest.java)
[^readme]: [README do projeto](../../README.md)
