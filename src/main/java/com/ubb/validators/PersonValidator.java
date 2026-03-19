package com.ubb.validators;

import com.ubb.domain.Person;

import java.time.LocalDate;

public class PersonValidator implements Validator<Person> {
    @Override
    public void validate (Person p) throws ValidatorException {
        if(p==null)throw new ValidatorException("Persoana null");
        StringBuilder e =new StringBuilder();

        if(isBlank(p.getUsername())) e.append("Username gol");
        if(isBlank(p.getEmail())||!p.getEmail().contains("@")) e.append("Email gol sau invalid");
        if(isBlank(p.getNume()))e.append("Nume gol ");
        if (isBlank(p.getPrenume())) e.append("prenume gol; ");
        if (p.getNivelEmpatie() < 0 || p.getNivelEmpatie() > 10) e.append("nivel Empatie invalid; ");
        if (p.getDataNasterii() != null && !p.getDataNasterii().isBefore(LocalDate.now()))
            e.append("data nasterii invalida; ");
        if (e.length() > 0) throw new ValidatorException(e.toString());
    }

    private boolean isBlank(String s) { return s== null|| s.trim().isEmpty(); }
}
