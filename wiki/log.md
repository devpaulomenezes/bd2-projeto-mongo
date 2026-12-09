# Log do wiki

Registro das ingestões, consultas e revisões, da mais recente para a mais antiga.

## 2026-12-09

* **Revisão**: [Desnormalização de leitura](./conceitos/desnormalizacao-de-leitura.md) dizia que renomear uma categoria não atualizava os produtos. Está errado: `CategoriaService.atualizar` chama `ProdutoRepository.atualizarCategoriaNome` desde 04/11/2026, coberto por `CatalogoMongoIntegrationTest`. A página foi corrigida.
* **Criação**: pacote OKF 0.3 com 13 conceitos e 3 fontes.
* **Ingestão**: `README.md` e os pacotes `model`, `repository`, `service`, `controller`, `exception` e `scheduler`.
* **Revisão**: `WikiOkfTest` validou frontmatter, links, índices e este log.
