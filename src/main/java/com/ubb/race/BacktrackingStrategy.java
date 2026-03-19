package com.ubb.race;

import com.ubb.domain.Duck;

public class BacktrackingStrategy implements OptimisationStrategy {
    private double bestTime;
    private Duck[] bestAssign;
    private boolean[] used;

    @Override
    public RezultatCursa solve(Cursa cursa) {
        int m = cursa.getM();
        int n = cursa.getN();

        bestTime = Double.MAX_VALUE;
        bestAssign = new Duck[m];
        used = new boolean[n];
        Duck[] asign = new Duck[m];

        bt(0, -1.0, 0.0, asign, cursa);
        return new RezultatCursa(bestAssign, bestTime);
    }

    private void bt(int idx, double prevRezistenta, double currentMax,
                    Duck[] asign, Cursa cursa) {
        int m = cursa.getM();
        int n = cursa.getN();

        if (idx == m) {
            double total = currentMax; // solutie completa
            if (total < bestTime) {
                bestTime = total;
                for (int i = 0; i < m; i++) bestAssign[i] = asign[i];
            }
            return;
        }

        for (int i = 0; i < n; i++) {
            if (used[i]) continue;

            Duck r = cursa.getRata(i);
            if (idx > 0 && r.getRezistenta() < prevRezistenta) continue; // conditia ta de ordonare

            double t = cursa.timpPeCuloar(r, cursa.getCuloar(idx));
            double newMax = (t > currentMax) ? t : currentMax;
            if (newMax >= bestTime) continue; // pruning

            asign[idx] = r;
            used[i] = true;
            bt(idx + 1, r.getRezistenta(), newMax, asign, cursa);
            used[i] = false;
        }
    }
}
