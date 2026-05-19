package com.huy.graphql.common.error;

public interface IErrorDefinition {
    String name();
    int httpStatus();
    int customCode();
    String message();
}
