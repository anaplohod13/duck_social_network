package com.ubb.validators;

public interface Validator<T> {
    void validate (T entity) throws ValidatorException;
}
