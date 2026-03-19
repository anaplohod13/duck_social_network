package com.ubb.validators;

import com.ubb.domain.Duck;

public class DuckValidator implements Validator<Duck> {
    @Override
    public void validate(Duck d) throws ValidatorException {
        if (d == null) throw new ValidatorException("Duck null");
        StringBuilder e = new StringBuilder();
        if (isBlank(d.getUsername())) e.append("username gol; ");
        if (isBlank(d.getEmail()) || !d.getEmail().contains("@")) e.append("email invalid; ");
        if (d.getTip() == null) e.append("tip rata null; ");
        if (d.getViteza() <= 0) e.append("viteza trebuie > 0; ");
        if (d.getRezistenta() < 0) e.append("rezistenta negativa; ");
        if (e.length() > 0) throw new ValidatorException(e.toString());
    }

    private boolean isBlank(String s) { return s == null || s.trim().isEmpty(); }
}