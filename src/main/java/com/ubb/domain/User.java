package com.ubb.domain;

import com.ubb.observer.Observer;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
/**
 * Clasa abstracta User reprezinta modelul de baza pentru toti utilizatorii
 * aplicatiei DuckSocialNetwork.
 *
 * Este clasa parinte pentru tipurile concrete de utilizatori:
 *  - Person
 *  - Duck
 */
public abstract class User implements Observer {

    protected Long id;
    protected String username,email,password;

    /**
     * Constructorul clasei User.
     *
     * @param id        identificatorul unic al utilizatorului
     * @param username  numele de utilizator
     * @param email     adresa de email
     * @param password  parola contului
     */
    protected User(Long id, String username, String email, String password) {this.id=id;this.username=username;this.email=email;this.password=password;}

    public Long getId() {return id;}
    public void setId(Long id) {this.id = id;}

    public String getUsername() {return username;}
    public String getEmail() {return email;}
    public String getPassword() {return password;}

    /**
     * Metoda abstracta ce returneaza modul de afisare al numelui utilizatorului.
     * Este implementata diferit in clasele derivate:
     *  - in  Person – afiseaza "nume prenume"
     *  - in  Duck – afiseaza "Duck username"
     *
     * @return un text reprezentativ pentru afisare
     */
    public abstract String displayName();
    @Override
    public void update(Event event, String message) {
        System.out.println("[EVENT " + event.getName() + "] -> " + displayName() + " : " + message);
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User u)) return false;
        return id != null && id.equals(u.id);
    }
    @Override
    public int hashCode() { return id != null ? id.hashCode() : 0; }

}
