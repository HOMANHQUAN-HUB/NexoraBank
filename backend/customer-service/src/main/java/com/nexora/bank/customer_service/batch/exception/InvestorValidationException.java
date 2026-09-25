package com.nexora.bank.customer_service.batch.exception;

import lombok.Getter;

import java.util.List;

/**
 * Ném khi 1 dòng CSV không hợp lệ. Được config là 1 "skippable exception"
 * trong Step -> Spring Batch sẽ skip đúng item này thay vì fail cả job.
 */
@Getter
public class InvestorValidationException extends Exception {

    private final List<String> errors;

    public InvestorValidationException(List<String> errors) {
        super(String.join("; ", errors));
        this.errors = errors;
    }
}