package com.ubb.race;

import com.ubb.domain.Duck;

public class Cursa {
    private final Duck[] rate;      // N rate
    private final Culoar[] culoare; // M culoare
    private final int n, m;

    public Cursa(Duck[] rate, Culoar[] culoare) {
        this.rate = rate;
        this.culoare = culoare;
        this.n = rate.length;
        this.m = culoare.length;
    }

    public int getN() { return n; }
    public int getM() { return m; }
    public Duck getRata(int i) { return rate[i]; }
    public Culoar getCuloar(int i) { return culoare[i]; }

    public double timpPeCuloar(Duck r, Culoar c) {
        return (2.0 * c.getDistantaBaliza()) / r.getViteza();
    }

    public double timpTotal(Duck[] asignare) {
        double max = 0.0;
        for (int i = 0; i < m; i++) {
            double t = timpPeCuloar(asignare[i], culoare[i]);
            if (t > max) max = t;
        }
        return max;
    }
}
