---
type: "Conceito"
title: "Modelagem orientada a documentos"
description: "As 16 tabelas do modelo relacional viraram 7 coleções, desenhadas a partir de como os dados são lidos."
tags: ["mongodb", "modelagem", "nosql"]
status: stable
generated:
  by: "process:llm-wiki"
  at: 2026-12-09
sources:
  - id: "readme"
    resource: "../../README.md"
    title: "README do projeto"
  - id: "model"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/model/"
    title: "Pacote model"
---

# Modelagem orientada a documentos

No modelo relacional, a 3ª forma normal espalha uma compra por várias tabelas, e ler um pedido
exige vários `JOIN`s. No MongoDB a regra é outra: **dados acessados juntos ficam juntos**[^readme].
O desenho parte das consultas da aplicação, não das entidades.

# De 16 tabelas para 7 coleções

| Coleção | Absorve | Técnica |
| :--- | :--- | :--- |
| `usuarios` | `usuario`, `admin`, `cliente`, `vendedor`, `endereco` | Papel como campo; endereços embutidos |
| `categorias` | `categoria` | Coleção própria |
| `produtos` | `produto` | [Desnormalização de leitura](./desnormalizacao-de-leitura.md) |
| `carrinhos` | `carrinho`, `item_carrinho` | [Subdocumentos embutidos](./subdocumentos-embutidos.md) |
| `cupons` | `cupom` | Coleção própria |
| `pedidos` | `pedido`, `item_pedido`, `pagamento`, `entrega`, `devolucao` | [Snapshot do pedido](./snapshot-do-pedido.md) |
| `avaliacoes` | `avaliacao` | [Referência e paginação](./referencias-e-colecoes-paginadas.md) |

Cada classe com `@Document` em `model/` é uma coleção; as classes `*Embedded` são
subdocumentos[^model].

# Embutir ou referenciar

* **Embutir** quando o filho só existe com o pai, é lido junto e tem tamanho limitado.
* **Referenciar** (guardar o `_id`) quando o filho cresce sem limite, é lido sozinho ou é
  compartilhado por vários pais.
* **Copiar** campos do outro documento quando a leitura precisa deles e eles mudam pouco.

[^readme]: [README do projeto](../../README.md)
[^model]: [Pacote model](../../src/main/java/br/edu/ifpb/es/bd2/model/)
