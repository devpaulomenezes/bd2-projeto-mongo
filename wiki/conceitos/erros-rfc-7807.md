---
type: "Conceito"
title: "Erros no formato RFC 7807"
description: "Toda falha da API sai como Problem Details, com status, título, detalhe e timestamp."
tags: ["api", "erros", "rfc7807"]
status: stable
generated:
  by: "process:llm-wiki"
  at: 2026-12-09
sources:
  - id: "geh"
    resource: "../../src/main/java/br/edu/ifpb/es/bd2/exception/GlobalExceptionHandler.java"
    title: "GlobalExceptionHandler.java"
  - id: "test"
    resource: "../../src/test/java/br/edu/ifpb/es/bd2/GlobalExceptionHandlerTest.java"
    title: "GlobalExceptionHandlerTest.java"
---

# Erros no formato RFC 7807

A RFC 7807 define um formato JSON para erros HTTP (`application/problem+json`). O
`GlobalExceptionHandler` converte as exceções em `ProblemDetail` com `timestamp`, e os erros de
validação levam o campo `campos`[^geh].

| Origem | Status |
| :--- | ---: |
| `BusinessException` e subclasses (`EstoqueInsuficienteException`, `CupomInvalidoException`...) | o status da exceção |
| `DuplicateKeyException` (índice único) | 409 |
| `OptimisticLockingFailureException` (`@Version`) | 409 |
| Validação de corpo e parâmetros, `IllegalArgumentException` | 400 |
| `DataAccessResourceFailureException` (banco inacessível) | 503 |
| Qualquer outra | 500, sem detalhes internos |

Os erros do banco viram respostas que o cliente entende, e nenhum rastro interno sai na
resposta[^test].

[^geh]: [GlobalExceptionHandler.java](../../src/main/java/br/edu/ifpb/es/bd2/exception/GlobalExceptionHandler.java)
[^test]: [GlobalExceptionHandlerTest.java](../../src/test/java/br/edu/ifpb/es/bd2/GlobalExceptionHandlerTest.java)
