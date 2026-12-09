# Conceitos

Os conceitos de modelagem e operação no MongoDB tratados nos laboratórios, cada um ligado ao código que o aplica.

* [Agregação de métricas de avaliação](./agregacao-de-metricas.md) - Um pipeline $match e $group recalcula média e total de avaliações e grava o resultado no produto.
* [Bloqueio otimista com @Version](./bloqueio-otimista-com-version.md) - O pedido tem um campo de versão; gravar com a versão velha falha e a API responde 409.
* [Checkout e compensação](./checkout-e-compensacao.md) - Sem transação multi-documento, o checkout desfaz as baixas de estoque já feitas quando um passo falha.
* [Desnormalização de leitura](./desnormalizacao-de-leitura.md) - O produto guarda cópias do nome da categoria e do vendedor e as métricas de avaliação, para ser lido sem junções.
* [Dinheiro com Decimal128](./dinheiro-com-decimal128.md) - Preços e totais são gravados como Decimal128 para comparar e somar sem erro de ponto flutuante.
* [Erros no formato RFC 7807](./erros-rfc-7807.md) - Toda falha da API sai como Problem Details, com status, título, detalhe e timestamp.
* [Índices no MongoDB](./indices-mongodb.md) - Índices únicos e compostos declarados nas classes e criados na subida da aplicação.
* [Limpeza de carrinhos](./limpeza-de-carrinhos.md) - Um job agendado apaga carrinhos inativos e remove itens de produtos que não existem mais.
* [Modelagem orientada a documentos](./modelagem-orientada-a-documentos.md) - As 16 tabelas do modelo relacional viraram 7 coleções, desenhadas a partir de como os dados são lidos.
* [Operações atômicas de estoque](./operacoes-atomicas-de-estoque.md) - A baixa de estoque filtra e decrementa na mesma operação, então compras simultâneas não deixam o estoque negativo.
* [Referência e coleções paginadas](./referencias-e-colecoes-paginadas.md) - Avaliações ficam numa coleção própria referenciando o produto, para não crescer um array sem limite.
* [Snapshot do pedido](./snapshot-do-pedido.md) - O pedido congela preço, nome, desconto, cliente e endereço do momento da compra.
* [Subdocumentos embutidos](./subdocumentos-embutidos.md) - Itens de carrinho e de pedido, pagamento, entrega e endereços ficam dentro do documento pai.
