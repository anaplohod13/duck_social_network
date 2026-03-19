package com.ubb.domain;

import java.time.LocalDate;
/**
 * Clasa Person reprezinta un utilizator de tip persoana umana
 * din rețeaua DuckSocialNetwork.
 * Extinde clasa de baza User*/
public class Person extends User {
    private String nume,prenume,ocupatie;
    private int nivelEmpatie;
    private LocalDate dataNasterii;

    /**
     * Constructorul clasei Person
     *
     * @param id            identificatorul unic al utilizatorului
     * @param username      numele de utilizator
     * @param email         adresa de email
     * @param password      parola contului
     * @param nume          numele de familie
     * @param prenume       prenumele
     * @param ocupatie      ocupatia/profesia
     * @param nivelEmpatie  nivelul de empatie (0–10)
     * @param dataNasterii  data nașterii (poate fi null)
     */
    public Person(Long id, String username, String email, String password,String nume, String prenume, String ocupatie, int nivelEmpatie,
                  LocalDate dataNasterii){
        super(id, username, email, password);
        this.nume = nume;
        this.prenume = prenume;
        this.ocupatie = ocupatie;
        this.nivelEmpatie = nivelEmpatie;
        this.dataNasterii = dataNasterii;

    }
    public String getNume() {return nume;}
    public String getPrenume() {return prenume;}
    public String getOcupatie() {return ocupatie;}
    public int getNivelEmpatie() {return nivelEmpatie;}
    public LocalDate getDataNasterii() {return dataNasterii;}
@Override
    public String displayName(){
        return nume+" "+prenume;
}

    public void setEmpatie(int nivelEmpatie){this.nivelEmpatie=nivelEmpatie;}
}
