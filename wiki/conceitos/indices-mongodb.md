---
type: "Conceito"
title: "Índices no MongoDB"
description: "Índices únicos e compostos declarados nas classes e criados na subida da aplicação."
tags: ["mongodb", "indice"]
status: stable
generated:
  by: "process:llm-wiki"
  at: 2026-12-09
sources:
  - id: "props"
    resource: "../../src/main/resources/application.properties.example"
    title: "application.properties.example"
  - id: "av"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/model/Avaliacao.java"
    title: "Avaliacao.java"
  - id: "ped"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/model/Pedido.java"
    title: "Pedido.java"
  - id: "geh"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/exception/GlobalExceptionHandler.java"
    title: "GlobalExceptionHandler.java"
---

# Índices no MongoDB

Os índices são declarados com anotações e criados pelo Spring Data na subida, porque
`spring.data.mongodb.auto-index-creation=true`[^props].

| Coleção | Índice | Para quê |
| :--- | :--- | :--- |
| `usuarios` | `email` único | Login e cadastro sem duplicidade |
| `categorias` | `nome` único | Sem categoria repetida |
| `cupons` | `codigo` único | Busca do cupom no checkout |
| `carrinhos` | `clienteId` único | Um carrinho por cliente |
| `produtos` | `nome`, `categoriaId`, `vendedorId` | Filtros da vitrine |
| `avaliacoes` | `{clienteId, produtoId}` único; `{produtoId, criadoEm: -1}` | Uma avaliação por cliente; página ordenada[^av] |
| `pedidos` | `{clienteId, criadoEm: -1}`; `status` | Histórico do cliente; filtro por status[^ped] |

# Regras práticas

* **Índice único é a garantia de verdade.** Conferir antes de inserir (`existsBy...`) melhora a
  mensagem, mas duas requisições simultâneas passam pela conferência; o índice recusa a segunda
  com `DuplicateKeyException`, que vira 409[^geh].
* **Ordem no índice composto importa:** a igualdade (`clienteId`) vem antes da ordenação
  (`criadoEm`).
* `explain("executionStats")` mostra se a consulta usou `IXSCAN` ou leu a coleção (`COLLSCAN`).

[^props]: [application.properties.example](../../src/main/resources/application.properties.example)
[^av]: [Avaliacao.java](../../src/main/java/br/edu/ifpb/es/bd2/model/Avaliacao.java)
[^ped]: [Pedido.java](../../src/main/java/br/edu/ifpb/es/bd2/model/Pedido.java)
[^geh]: [GlobalExceptionHandler.java](../../src/main/java/br/edu/ifpb/es/bd2/exception/GlobalExceptionHandler.java)
