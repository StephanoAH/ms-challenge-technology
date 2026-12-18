package com.pragma.technology.domain.exceptions;

import com.pragma.technology.domain.enums.TechnicalMessage;

public class BusinessException extends ProcessorException {

    public BusinessException(TechnicalMessage technicalMessage) {
        super(technicalMessage.getMessage(), technicalMessage);
    }
}
