package com.ubb.validators;

import com.ubb.domain.Event;

public class EventValidator implements Validator<Event> {

    @Override
    public void validate(Event e) throws ValidatorException {
        if (e == null) throw new ValidatorException("Event null");
        StringBuilder err = new StringBuilder();

        if (e.getId() == null || e.getId() < 0)
            err.append("Id invalid; ");
        if (e.getName() == null || e.getName().trim().isEmpty())
            err.append("Nume gol; ");

        if (err.length() > 0)
            throw new ValidatorException(err.toString());
    }
}
