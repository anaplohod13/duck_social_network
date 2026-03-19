package com.ubb.repo;

import com.ubb.domain.Card;
import com.ubb.domain.Duck;
import com.ubb.domain.User;

import java.io.*;
import java.util.*;

public class FileCardRepository implements Repository<Long, Card<Duck>> {

    private final String fileName;
    private final Repository<Long, User> userRepo;
    private final Map<Long, Card<Duck>> data = new LinkedHashMap<>();

    public FileCardRepository(String fileName, Repository<Long, User> userRepo) {
        this.fileName = fileName;
        this.userRepo = userRepo;
        load();
    }

    private void load() {
        data.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;

                String[] t = line.split(";");
                Long id = Long.parseLong(t[0]);
                String nume = t[1];

                Card<Duck> c = new Card<>(id, nume);

                if (t.length >= 3 && !t[2].trim().isEmpty()) {
                    String[] ids = t[2].split(",");
                    for (String s : ids) {
                        Long duckId = Long.parseLong(s.trim());
                        User u = userRepo.find(duckId);
                        if (u instanceof Duck d) {
                            c.addDuck(d);
                        }
                    }
                }
                data.put(id, c);
            }
        } catch (FileNotFoundException e) {
            // prima rulare: fisierul poate lipsi
        } catch (IOException e) {
            throw new RuntimeException("Eroare la citirea cardurilor: " + e.getMessage());
        }
    }

    private void persist() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            for (Card<Duck> c : data.values()) {
                StringBuilder sb = new StringBuilder();
                sb.append(c.getId()).append(";").append(c.getNume()).append(";");

                boolean first = true;
                for (Duck d : c.getMembri()) {
                    if (!first) sb.append(",");
                    sb.append(d.getId());
                    first = false;
                }

                bw.write(sb.toString());
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Eroare la scrierea cardurilor: " + e.getMessage());
        }
    }

    @Override
    public Card<Duck> save(Card<Duck> c) {
        if (c == null) throw new RuntimeException("Card null");
        if (data.containsKey(c.getId())) throw new RuntimeException("Card duplicat");
        data.put(c.getId(), c);
        persist();
        return null;
    }

    @Override
    public Card<Duck> delete(Long id) {
        Card<Duck> old = data.remove(id);
        if (old != null) persist();
        return old;
    }

    @Override
    public Card<Duck> find(Long id) {
        return data.get(id);
    }

    @Override
    public Iterable<Card<Duck>> getAll() {
        return data.values();
    }

    @Override
    public long size() {
        return data.size();
    }
}
