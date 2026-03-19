package com.ubb.repo;

import com.ubb.domain.*;
import com.ubb.validators.Validator;
import com.ubb.validators.ValidatorException;

import java.io.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
/**
 * Clasa FileUserRepository gestioneaza persistenta utilizatorilor in fisier CSV.
 * Este responsabila pentru incarcarea si salvarea automata a datelor despre
 * utilizatori (Person si Duck) intr-un fisier text.
 * */
public class FileUserRepository implements Repository<Long, User> {

    private final String fileName;
    private final Map<Long, User> data = new LinkedHashMap<>();
    /**
     * Constructorul principal.
     * @param fileName numele fisierului CSV de intrare
     */
    public FileUserRepository(String fileName) {
        this.fileName = fileName;
        loadFromFile();
    }
    /**
     * Incarca toti utilizatorii din fisierul CSV in memorie.
     * Fiecare linie este transformata intr-un obiect Person sau Duck.
     */
    private void loadFromFile() {
        data.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                User u = createEntity(line);
                data.put(u.getId(), u);
            }
        } catch (FileNotFoundException e) {
            // prima rulare, fisierul poate lipsi — nu e eroare
        } catch (IOException e) {
            throw new RepositoryException("Eroare la citire din fisier: " + e.getMessage());
        }
    }
    /**
     * Rescrie fisierul CSV pe baza datelor curente din memorie
     * Este apelata automat dupa operatiile de adaugare sau stergere
     */
    private void writeToFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            for (User u : data.values()) {
                bw.write(entityToLine(u));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RepositoryException("Eroare la scriere in fisier: " + e.getMessage());
        }
    }
    /**
     * Creeaza un obiect Java (Person sau Duck) pe baza unei linii din fisier.
     * @param line linia text din fisier
     * @return obiectul User corespunzator
     */
    private User createEntity(String line) {
        String[] t = line.split(";");
        Long id = Long.parseLong(t[0]);
        String type = t[1];
        String username = t[2];
        String email = t[3];
        String password = t[4];

        if ("PERSON".equals(type)) {
            String nume = t[5];
            String prenume = t[6];
            String ocupatie = t[7];
            int emp = Integer.parseInt(t[8]);
            LocalDate dn = "gol".equalsIgnoreCase(t[9]) ? null : LocalDate.parse(t[9]);
            return new Person(id, username, email, password, nume, prenume, ocupatie, emp, dn);
        } else if ("DUCK".equals(type)) {
            TipRata tip = TipRata.valueOf(t[5]);
            double viteza = Double.parseDouble(t[6]);
            double rez = Double.parseDouble(t[7]);
            if (tip == TipRata.SWIMMING) {
                return new SwimmingDuck(id, username, email, password, viteza, rez);
            } else if (tip == TipRata.FLYING) {
                return new FlyingDuck(id, username, email, password, viteza, rez);
            } else { // FLYING_AND_SWIMMING
                return new HybridDuck(id, username, email, password, viteza, rez);
            }
        } else {
            throw new RuntimeException("Tip necunoscut: " + type);
        }
    }
    /**
     * Transforma un obiect User in linie de text CSV
     * @param u utilizatorul care va fi scris in fisier
     * @return linia CSV corespunzatoare obiectului
     */
    private String entityToLine(User u) {
        if (u instanceof Person p) {
            String dn = (p.getDataNasterii() == null) ? "gol" : p.getDataNasterii().toString();
            return p.getId() + ";" + "PERSON" + ";" + p.getUsername() + ";" + p.getEmail() + ";" +
                    p.getPassword() + ";" + p.getNume() + ";" + p.getPrenume() + ";" + p.getOcupatie() +
                    ";" + p.getNivelEmpatie() + ";" + dn;
        } else if (u instanceof Duck d) {
            return d.getId() + ";" + "DUCK" + ";" + d.getUsername() + ";" + d.getEmail() + ";" +
                    d.getPassword() + ";" + d.getTip().name() + ";" + d.getViteza() + ";" + d.getRezistenta();
        } else {
            throw new RuntimeException("Tip necunoscut la scriere");
        }
    }


    /** Salveaza un nou utilizator in memorie si fisier. */
    @Override
    public User save(User e) {

        if (data.containsKey(e.getId()))
            throw new RuntimeException("Exista deja un user cu acest id");
        data.put(e.getId(), e);
        writeToFile();
        return null;
    }
    /** Sterge un utilizator dupa id si actualizeaza fisierul. */

    @Override
    public User delete(Long id) {
        User old = data.remove(id);
        if (old != null)
            writeToFile();
        return old;
    }
    /** Cauta un utilizator dupa id */
    @Override
    public User find(Long id) {
        return data.get(id);
    }
    /** @return toti utilizatorii stocati in memorie */
    @Override
    public Iterable<User> getAll() {
        return data.values();
    }
    /** @return numarul total de utilizatori */
    @Override
    public long size() {
        return data.size();
    }
}
