package com.market.common.exception;

/**
 * Levée pour une violation de règle métier (ex: stock insuffisant).
 */
public class BusinessException extends RuntimeException {

    public BusinessException(String message) {
        super(message);
    }
}
