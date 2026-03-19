package com.ubb.service;

import com.ubb.domain.Friendship;
import com.ubb.domain.User;
import com.ubb.repo.InMemoryFriendshipRepo;
import com.ubb.repo.Repository;

import java.util.*;

public class CommunityService {

    private final Repository<Long, User> userRepo;
    private final InMemoryFriendshipRepo friendshipRepo;

    public CommunityService(Repository<Long, User> userRepo, InMemoryFriendshipRepo friendshipRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
    }

    public int numberOfCommunities() {
        Map<Long, Set<Long>> g = buildGraph();
        Set<Long> viz = new HashSet<>();
        int comp = 0;

        for (Long u : g.keySet()) {
            if (!viz.contains(u)) {
                comp++;
                bfs(u, g, viz);
            }
        }
        return comp;
    }

    //Cea mai sociabila comunitate = componenta cu diametrul maxim
    public Set<Long> mostSociableCommunity() {
        Map<Long, Set<Long>> g = buildGraph();
        Set<Long> viz = new HashSet<>();
        Set<Long> best = Collections.emptySet();
        int bestDiam = -1;

        for (Long u : g.keySet()) {
            if (!viz.contains(u)) {
                Set<Long> comp = new HashSet<>();
                bfsCollect(u, g, viz, comp);
                int diam = diameter(g, comp);
                if (diam > bestDiam) {
                    bestDiam = diam;
                    best = comp;
                }
            }
        }
        return best;
    }

    private Map<Long, Set<Long>> buildGraph() {
        Map<Long, Set<Long>> g = new HashMap<>();

        // noduri
        for (User u : userRepo.getAll()) {
            g.put(u.getId(), new HashSet<>());
        }

        // muchii (bidirecționale)
        for (Friendship f : friendshipRepo.getAll()) {
            g.get(f.getId1()).add(f.getId2());
            g.get(f.getId2()).add(f.getId1());
        }
        return g;
    }

    /** BFS simplu: marchează componenta lui src în 'viz'. */
    private void bfs(Long src, Map<Long, Set<Long>> g, Set<Long> viz) {
        ArrayList<Long> q = new ArrayList<>();
        q.add(src);
        viz.add(src);
        for (int i = 0; i < q.size(); i++) {
            Long x = q.get(i);
            for (Long y : g.getOrDefault(x, Collections.emptySet())) {
                if (viz.add(y)) q.add(y);
            }
        }
    }

    /** BFS care mai și colectează nodurile din componentă. */
    private void bfsCollect(Long src, Map<Long, Set<Long>> g, Set<Long> viz, Set<Long> comp) {
        ArrayList<Long> q = new ArrayList<>();
        q.add(src);
        viz.add(src);
        comp.add(src);
        for (int i = 0; i < q.size(); i++) {
            Long x = q.get(i);
            for (Long y : g.getOrDefault(x, Collections.emptySet())) {
                if (viz.add(y)) {
                    q.add(y);
                    comp.add(y);
                }
            }
        }
    }

    //Diametrul unei componente: Bfs dintr-un nod, apoi Bfs din cel mai indepartat
    private int diameter(Map<Long, Set<Long>> g, Set<Long> comp) {
        if (comp.isEmpty()) return 0;
        Long start = comp.iterator().next();
        Long far = farthest(start, g, comp);
        return maxDist(far, g, comp);
    }

    private Long farthest(Long s, Map<Long, Set<Long>> g, Set<Long> comp) {
        Map<Long, Integer> d = distMap(s, g, comp);
        return d.entrySet().stream().max(Map.Entry.comparingByValue()).get().getKey();
    }

    private int maxDist(Long s, Map<Long, Set<Long>> g, Set<Long> comp) {
        return distMap(s, g, comp).values().stream().max(Integer::compareTo).orElse(0);
    }


    private Map<Long, Integer> distMap(Long s, Map<Long, Set<Long>> g, Set<Long> comp) {
        Map<Long, Integer> d = new HashMap<>();
        ArrayList<Long> q = new ArrayList<>();
        q.add(s);
        d.put(s, 0);
        for (int i = 0; i < q.size(); i++) {
            Long x = q.get(i);
            for (Long y : g.getOrDefault(x, Collections.emptySet())) {
                if (comp.contains(y) && !d.containsKey(y)) {
                    d.put(y, d.get(x) + 1);
                    q.add(y);
                }
            }
        }
        return d;
    }

}
