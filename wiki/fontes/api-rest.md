---
type: "Fonte"
title: "Endpoints da API REST"
description: "Mapa dos endpoints por recurso e do serviço que implementa cada um."
tags: ["api", "rest"]
status: stable
generated:
  by: "process:llm-wiki"
  at: 2026-12-09
sources:
  - id: "ctl"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/controller/"
    title: "Pacote controller"
  - id: "cfg"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/config/OpenApiConfig.java"
    title: "OpenApiConfig.java"
---

# Endpoints da API REST

Os controllers ficam em `controller/`[^ctl], e a documentação interativa é gerada pelo SpringDoc
(Swagger UI)[^cfg].

| Recurso | Endpoints |
| :--- | :--- |
| Usuários | `POST/GET /usuarios`, `GET/DELETE /usuarios/{id}` |
| Categorias | CRUD em `/categorias` |
| Produtos | CRUD em `/produtos`, com filtros de nome, categoria e faixa de preço |
| Cupons | CRUD em `/cupons`, `GET /cupons/validar/{codigo}` |
| Carrinho | `/carrinhos/{clienteId}` e `/carrinhos/{clienteId}/itens/{produtoId}` |
| Limpeza | `POST /carrinhos/limpeza` |
| Pedidos | `POST /pedidos/checkout`, `GET /pedidos/{id}`, `GET /pedidos?clienteId=` |
| Avaliações | `/produtos/{produtoId}/avaliacoes` e `/avaliacoes/{id}` |
| Carga inicial | `POST /api/seed/reset` |

Conceitos ligados: [Checkout e compensação](../conceitos/checkout-e-compensacao.md),
[Limpeza de carrinhos](../conceitos/limpeza-de-carrinhos.md),
[Erros RFC 7807](../conceitos/erros-rfc-7807.md).

[^ctl]: [Pacote controller](../../src/main/java/br/edu/ifpb/es/bd2/controller/)
[^cfg]: [OpenApiConfig.java](../../src/main/java/br/edu/ifpb/es/bd2/config/OpenApiConfig.java)
