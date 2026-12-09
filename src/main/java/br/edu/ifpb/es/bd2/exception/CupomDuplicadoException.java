package br.edu.ifpb.es.bd2.exception;

import org.springframework.http.HttpStatus;

public class CupomDuplicadoException extends BusinessException {
    public CupomDuplicadoException(String codigo) {
        super("Já existe um cupom com o código: " + codigo, HttpStatus.CONFLICT);
    }
}
