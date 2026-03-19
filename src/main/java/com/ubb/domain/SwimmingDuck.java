package com.ubb.domain;

public class SwimmingDuck extends Duck implements Inotator {
    public SwimmingDuck(Long id, String username, String email, String password,
                        double viteza, double rezistenta) {
        super(id, username, email, password, TipRata.SWIMMING, viteza, rezistenta);
    }
    @Override public void inoata() {System.out.println("Rata inoata cu viteza " + viteza); }
    @Override public void actiunePrincipala() { inoata(); }
    @Override public String displayName() { return "SwimmingDuck " + username; }
}
