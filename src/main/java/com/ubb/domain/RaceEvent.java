package com.ubb.domain;

import com.ubb.race.*;
import java.util.ArrayList;
import java.util.List;

public class RaceEvent extends Event {

    private  int M;                 // numarul de balize/culoare
    private  List<Duck> candidates = new ArrayList<>(); // N rate candidate (N >= M)

    public RaceEvent(Long id, String name, int M) {
        super(id, name);
        if (M <= 0) throw new RuntimeException("nr balize invalid");
        this.M = M;
    }

    public int getM() { return M; }
    public List<Duck> getCandidates() { return candidates; }

    // COLECTEAZA TOATE ratele inotatoare
    public void collectSwimmers(Iterable<User> users) {
        candidates.clear();
        for (User u : users) {
            if (u instanceof Duck d &&
                    d instanceof Inotator) {
                candidates.add(d);
            }
        }
        if (candidates.size() < M)
            throw new RuntimeException("Nu exista suficiente rate inotatoare (N < M)");
    }

    @Override
    public void startEvent(Iterable<User> users) {
        notifySubscribers("Race started!");

        // cream M balize intregi
        int[] balize = new int[M];
        for (int i = 0; i < M; i++) {
            balize[i] = 100 - i * 10;  // valori intregi, in metri
        }

        // construim culoarele din balize (distante int)
        Culoar[] lanes = makeLanesFromDistances(balize);

        // ruleaza backtracking-ul si afiseaza rezultatele
        runRaceBT(lanes,users);
    }

    // RULEAZA CURSA folosind backtracking pe N rate si M culoare
    public RezultatCursa runRaceBT(Culoar[] culoare,Iterable<User> users) {
        collectSwimmers(users);
        if (culoare == null || culoare.length != M)
            throw new RuntimeException("Vector culoare invalid");
        if (candidates.size() < M)
            throw new RuntimeException("Prea putine rate candidate (N < M)");

        // construieste inputul pentru strategia ta: Duck[] (N) si Culoar[] (M)
        Duck[] arr = candidates.toArray(new Duck[0]);
        Cursa cursa = new Cursa(arr, culoare);

        OptimisationStrategy strategy = new BacktrackingStrategy();
        notifySubscribers("Race running...");
        RezultatCursa rez = strategy.solve(cursa);
        notifySubscribers(String.format("Race finished. Total time = %.2f sec", rez.getTimp()));

        System.out.println("Rezultatul cursei:");
        for (int i = 0; i < M; i++) {
            Duck d = rez.getAsignare()[i];
            Culoar c = culoare[i];
            double t = cursa.timpPeCuloar(d, c);
            System.out.printf("Culoar %d (dist=%dm): %s [viteza=%.2f rezistenta=%.2f] -> t=%.3f sec%n",
                    c.getIndex(), c.getDistantaBaliza(),
                    d.displayName(), d.getViteza(), d.getRezistenta(), t);
        }
        return rez;

    }
    public static Culoar[] makeLanesFromDistances(int[] d) {
        if (d == null) return null;
        Culoar[] lanes = new Culoar[d.length];
        for (int i = 0; i < d.length; i++) {
            lanes[i] = new Culoar(i + 1, d[i]);
        }
        return lanes;
    }


}
