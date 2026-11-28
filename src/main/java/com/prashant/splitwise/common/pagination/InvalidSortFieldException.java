package com.prashant.splitwise.common.pagination;

import java.util.Set;
import java.util.TreeSet;

import com.prashant.splitwise.common.exception.BadRequestException;

public class InvalidSortFieldException extends BadRequestException {
    public InvalidSortFieldException(String field, Set<String> allowedFields) {
        super("Cannot sort by '%s'. Allowed fields: %s".formatted(field, new TreeSet<>(allowedFields)));
    }
}
