package com.ubb.validators;

import com.ubb.domain.Friendship;

public class FriendshipValidator implements Validator<Friendship> {
    @Override
    public void validate(Friendship f) throws ValidatorException {
        if (f == null) throw new ValidatorException("Prietenie null");
        StringBuilder e = new StringBuilder();
        if (f.getId1() == null || f.getId2() == null)
            e.append("id null; ");
        if (f.getId1() != null && f.getId1().equals(f.getId2()))
            e.append("nu poti fi prieten cu tine; ");
        if (e.length() > 0) throw new ValidatorException(e.toString());
    }
}