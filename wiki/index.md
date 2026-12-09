---
okf_version: "0.3"
title: "Wiki de Banco de Dados II: modelagem NoSQL com MongoDB"
description: "Conhecimento dos laboratórios de BD2 sobre a migração do modelo relacional para documentos no MongoDB, mantido por LLM no formato OKF."
---

Wiki no padrão LLM Wiki: o LLM lê as fontes brutas do repositório (código e README) e mantém estas
páginas. As regras de manutenção estão em [AGENTS.md](./AGENTS.md); o histórico, em [log.md](./log.md).

# Conceitos

* [Agregação de métricas de avaliação](./conceitos/agregacao-de-metricas.md) - Um pipeline $match e $group recalcula média e total de avaliações e grava o resultado no produto.
* [Bloqueio otimista com @Version](./conceitos/bloqueio-otimista-com-version.md) - O pedido tem um campo de versão; gravar com a versão velha falha e a API responde 409.
* [Checkout e compensação](./conceitos/checkout-e-compensacao.md) - Sem transação multi-documento, o checkout desfaz as baixas de estoque já feitas quando um passo falha.
* [Desnormalização de leitura](./conceitos/desnormalizacao-de-leitura.md) - O produto guarda cópias do nome da categoria e do vendedor e as métricas de avaliação, para ser lido sem junções.
* [Dinheiro com Decimal128](./conceitos/dinheiro-com-decimal128.md) - Preços e totais são gravados como Decimal128 para comparar e somar sem erro de ponto flutuante.
* [Erros no formato RFC 7807](./conceitos/erros-rfc-7807.md) - Toda falha da API sai como Problem Details, com status, título, detalhe e timestamp.
* [Índices no MongoDB](./conceitos/indices-mongodb.md) - Índices únicos e compostos declarados nas classes e criados na subida da aplicação.
* [Limpeza de carrinhos](./conceitos/limpeza-de-carrinhos.md) - Um job agendado apaga carrinhos inativos e remove itens de produtos que não existem mais.
* [Modelagem orientada a documentos](./conceitos/modelagem-orientada-a-documentos.md) - As 16 tabelas do modelo relacional viraram 7 coleções, desenhadas a partir de como os dados são lidos.
* [Operações atômicas de estoque](./conceitos/operacoes-atomicas-de-estoque.md) - A baixa de estoque filtra e decrementa na mesma operação, então compras simultâneas não deixam o estoque negativo.
* [Referência e coleções paginadas](./conceitos/referencias-e-colecoes-paginadas.md) - Avaliações ficam numa coleção própria referenciando o produto, para não crescer um array sem limite.
* [Snapshot do pedido](./conceitos/snapshot-do-pedido.md) - O pedido congela preço, nome, desconto, cliente e endereço do momento da compra.
* [Subdocumentos embutidos](./conceitos/subdocumentos-embutidos.md) - Itens de carrinho e de pedido, pagamento, entrega e endereços ficam dentro do documento pai.

# Fontes

* [Endpoints da API REST](./fontes/api-rest.md) - Mapa dos endpoints por recurso e do serviço que implementa cada um.
* [Carga inicial e testes](./fontes/carga-inicial-e-testes.md) - Como recriar os dados de exemplo e como rodar os testes, com e sem um MongoDB real.
* [Coleções e classes de modelo](./fontes/colecoes-e-modelos.md) - Resumo do pacote model: os documentos, os subdocumentos e os enums de status.
