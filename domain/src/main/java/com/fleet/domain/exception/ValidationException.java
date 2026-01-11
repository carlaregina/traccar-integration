package com.fleet.domain.exception;

/**
 * Exceção para erros de validação no domínio.
 */
public class ValidationException extends DomainException {

    public ValidationException(String message) {
        super(message);
    }
}
