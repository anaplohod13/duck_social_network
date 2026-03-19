package com.ubb.domain;

import java.util.ArrayList;
import java.util.List;

public  class Card<T extends Duck> {
    protected Long id;
    protected String nume;
    protected  List<T> membri = new ArrayList<>();

    public Card(Long id, String nume) {
        this.id = id;
        this.nume = nume;
    }

    public Long getId() { return id; }
    public String getNume() { return nume; }
    public List<T> getMembri() { return membri; }

    public void addDuck(T d) {
        if (d == null) throw new RuntimeException("Rata null");
        if (!membri.contains(d)) membri.add(d);
    }

    public void removeDuck(T d) {
        membri.remove(d);
    }

    // metoda comuna tuturor cardurilor (calcul performanta medie)
    public double[] getPerformantaMedie() {
        if (membri.isEmpty()) return new double[]{0.0,0.0};
        double sumV = 0, sumR = 0;
        for (T d : membri) {
            sumV += d.getViteza();
            sumR += d.getRezistenta();
        }
        double medieviteza=sumV/membri.size();
        double medierezistenta=sumR/membri.size();
        return new double[]{medieviteza,medierezistenta};

    }

    @Override
    public String toString() {
        return "Card{" + id + ", " + nume + ", membri=" + membri.size() + "}";
    }
}
