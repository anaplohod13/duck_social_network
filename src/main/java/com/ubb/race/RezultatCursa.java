package com.ubb.race;

import com.ubb.domain.Duck;

public class RezultatCursa {

    private final Duck[] asignareRataPeCuloar; // lungime m
    private final double timp;                 // timpul cursei (max)

    public RezultatCursa(Duck[] asignare, double timp) {
        this.asignareRataPeCuloar = asignare;
        this.timp = timp;
    }

    public Duck[] getAsignare() { return asignareRataPeCuloar; }
    public double getTimp() { return timp; }
}
