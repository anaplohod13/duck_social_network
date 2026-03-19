package com.ubb.domain;

public class FlyingDuck extends Duck implements Zburator {
    public FlyingDuck(Long id, String username, String email, String password,
                      double viteza, double rezistenta) {
        super(id, username, email, password, TipRata.FLYING, viteza, rezistenta);
    }
    @Override public void zboara() { System.out.println("Rata zboara cu viteza " + viteza); }
    @Override public void actiunePrincipala() { zboara(); }
    @Override public String displayName() { return "FlyingDuck " + username; }
}

