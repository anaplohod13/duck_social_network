package com.ubb.domain;

public class HybridDuck extends Duck implements Inotator, Zburator {
    public HybridDuck(Long id, String username, String email, String password,
                      double viteza, double rezistenta) {
        super(id, username, email, password, TipRata.FLYING_AND_SWIMMING, viteza, rezistenta);
    }
    @Override public void inoata() { System.out.println("Rata inoata cu viteza " + viteza); }
    @Override public void zboara() {System.out.println("Rata zboara cu viteza " + viteza); }
    @Override public void actiunePrincipala() { inoata();
    zboara();}
    @Override public String displayName() { return "HybridDuck " + username; }
}