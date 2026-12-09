---
type: "Conceito"
title: "Desnormalização de leitura"
description: "O produto guarda cópias do nome da categoria e do vendedor e as métricas de avaliação, para ser lido sem junções."
tags: ["mongodb", "desnormalizacao", "produto"]
status: stable
generated:
  by: "process:llm-wiki"
  at: 2026-12-09
sources:
  - id: "prod"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/model/Produto.java"
    title: "Produto.java"
  - id: "ps"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/service/ProdutoService.java"
    title: "ProdutoService.java"
  - id: "cs"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/service/CategoriaService.java"
    title: "CategoriaService.java"
  - id: "repo"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/repository/ProdutoRepository.java"
    title: "ProdutoRepository.java"
---

# Desnormalização de leitura

A vitrine é a consulta mais frequente. Para montá-la num único acesso, o documento de produto
copia dados de outras coleções[^prod]:

* `categoriaNome` ao lado de `categoriaId`;
* `vendedorNome` ao lado de `vendedorId`;
* `mediaAvaliacoes` e `totalAvaliacoes`, pré-calculados; veja
  [Agregação de métricas de avaliação](./agregacao-de-metricas.md).

# O preço da cópia

Uma cópia pode ficar velha. A regra é copiar só o que muda pouco e decidir quem atualiza a cópia.

* Na criação e na edição do produto, os nomes são lidos de novo da categoria e do vendedor[^ps].
* Na edição, um `$set` só nos campos editáveis evita sobrescrever as métricas que o serviço de
  avaliações mantém[^ps].
* Renomear uma categoria propaga o nome novo para os produtos dela[^cs]. É um único `updateMulti`
  no servidor, filtrado por `categoriaId`, que roda só quando o nome mudou[^repo]:

  ```java
  @Query("{ 'categoriaId' : ?0 }")
  @Update("{ '$set' : { 'categoriaNome' : ?1 } }")
  void atualizarCategoriaNome(String categoriaId, String categoriaNome);
  ```

  A categoria e os produtos são documentos diferentes, e não há transação entre eles: se o processo
  cair entre as duas gravações, os produtos ficam com o nome antigo até a próxima renomeação.
* `vendedorNome` não tem esse problema hoje, porque a API não tem rota para editar o usuário.

[^prod]: [Produto.java](../../src/main/java/br/edu/ifpb/es/bd2/model/Produto.java)
[^ps]: [ProdutoService.java](../../src/main/java/br/edu/ifpb/es/bd2/service/ProdutoService.java)
[^cs]: [CategoriaService.java](../../src/main/java/br/edu/ifpb/es/bd2/service/CategoriaService.java)
[^repo]: [ProdutoRepository.java](../../src/main/java/br/edu/ifpb/es/bd2/repository/ProdutoRepository.java)
