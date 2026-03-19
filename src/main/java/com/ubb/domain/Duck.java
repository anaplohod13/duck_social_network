package com.ubb.domain;
/**
        * Clasa abstracta Duck reprezinta modelul general pentru toate tipurile de rate.
        * Este o subclasa a clasei User si serveste drept baza pentru ratele concrete:
        * SwimmingDuck, FlyingDuck si HybridDuck.
 */
public abstract class Duck extends User{
    /** Tipul ratei (zburatoare, inotatoare sau mixta). */
    protected TipRata tip;
    /** Viteza de deplasare (m/s). */
    protected double viteza;
    /** Rezistenta  ratei */
    protected double rezistenta;
    /**
     * Constructorul clasei Duck.
     * @param id          identificatorul unic al utilizatorului
     * @param username    numele de utilizator
     * @param email       adresa de email
     * @param password    parola contului
     * @param tip         tipul ratei (FLYING, SWIMMING, FLYING_AND_SWIMMING)
     * @param viteza      viteza de deplasare
     * @param rezistenta  rezistenta fizica
     */
    public Duck (Long id, String username, String email, String password, TipRata tip, double viteza, double rezistenta){
        super(id, username, email, password);
        this.tip = tip;
        this.viteza = viteza;
        this.rezistenta = rezistenta;
    }

    public TipRata getTip() {return tip;}
    public void setTip(TipRata tip) {this.tip = tip;}
    public double getViteza() {return viteza;}
    public void setViteza(double viteza) {this.viteza = viteza;}
    public double getRezistenta() {return rezistenta;}
    public void setRezistenta(double rezistenta) {this.rezistenta = rezistenta;}

    /**
     * Metoda abstracta ce reprezinta actiunea principala a ratei.
     * Este implementata in subclase:
     *  - SwimmingDuck: metoda actiunePrincipala() realizeaza inoata().
     *  - FlyingDuck: metoda actiunePrincipala() realizeaza zboara().
     *  - HybridDuck: poate face ambele actiuni.
     */
    public abstract void actiunePrincipala();

    /** @return un text de afisare cu tipul si username-ul ratei. */
    @Override
    public String displayName() {
        return "Duck"+ username;
    }
}
