# Esquema do wiki (instruções para o LLM)

Este diretório é um **LLM Wiki**: o LLM escreve e mantém as páginas; as pessoas leem e fazem perguntas.
Ele segue o formato **OKF 0.3** (Open Knowledge Format): cada página é um arquivo Markdown com
frontmatter YAML.

## Camadas

1. **Fontes brutas:** o próprio repositório (`src/`, `README.md`). O LLM lê e nunca altera
   uma fonte para acomodar o wiki.
2. **Wiki:** este diretório. `conceitos/` explica um tema; `fontes/` resume uma fonte.
3. **Esquema:** este arquivo. Ele não tem `type` no frontmatter, então não é uma página OKF.

## Formato de uma página

```yaml
---
type: Conceito            # obrigatório: Conceito ou Fonte
title: Snapshot do pedido
description: Uma frase, copiada igual no index.md.
tags: [mongodb]
status: stable            # draft, stable ou deprecated
generated:
  by: process:llm-wiki
  at: 2026-12-09          # data da última mudança de conteúdo
sources:
  - id: ps                # rótulo da nota de rodapé [^ps]
    resource: ../../src/main/java/br/edu/ifpb/es/bd2/service/PedidoService.java
    title: PedidoService.java
---
```

* Toda afirmação tirada de uma fonte leva uma nota `[^id]`, e todo `id` de `sources` aparece no texto.
* Links são Markdown relativos (`[texto](./outra.md)`), nunca `[[wikilinks]]`.
* `index.md` e `log.md` são reservados: não use esses nomes para páginas.

## Operações

* **Ingerir** uma fonte nova ou alterada: ler a fonte; criar ou atualizar as páginas afetadas;
  atualizar `generated.at`; atualizar o `index.md` da pasta e o da raiz com a mesma `description`;
  registrar no topo de `log.md`.
* **Consultar:** ler primeiro `index.md`, depois as páginas relevantes; responder citando as páginas.
  Uma resposta boa e reutilizável vira página nova.
* **Revisar (lint):** rodar `mvn test -Dtest=WikiOkfTest`, que confere frontmatter, links (inclusive
  para arquivos do repositório), índices, notas de rodapé e o formato do log. Depois, procurar
  contradições com o código atual, páginas órfãs e conceitos citados sem página.

## Log

`log.md` não tem frontmatter. Cada dia é um título `## AAAA-MM-DD`, o mais recente primeiro, com
itens `* **Criação**:`, `* **Ingestão**:`, `* **Consulta**:` ou `* **Revisão**:`.
