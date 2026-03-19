package com.ubb.repo;

import com.ubb.domain.Friendship;
import com.ubb.validators.Validator;
import com.ubb.validators.ValidatorException;

import java.io.*;

public class FileFriendshipRepo extends InMemoryFriendshipRepo {
    private final String fileName;

    public FileFriendshipRepo(String fileName, Validator<Friendship> validator) {
        super(validator);
        this.fileName = fileName;
        load();
    }

    private void load() {
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] t = line.split(";");
                Long id1 = Long.parseLong(t[0]);
                Long id2 = Long.parseLong(t[1]);
                // folosim super.save ca sa treaca prin validare si set
                try { super.save(new Friendship(id1, id2)); }
                catch (RuntimeException ignore) { /* pt dubluri sau erori din fisier */ }
            }
        } catch (FileNotFoundException e) {
        } catch (IOException e) {
            throw new RuntimeException("Eroare la citire prietenii: " + e.getMessage());
        }
    }

    private void persist() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(fileName))) {
            for (Friendship f : getAll()) {
                bw.write(f.getId1() + ";" + f.getId2());
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Eroare la scriere prietenii: " + e.getMessage());
        }
    }

    @Override
    public Friendship save(Friendship f) {
        Friendship r = super.save(f);
        persist();
        return r;
    }

    @Override
    public Friendship delete(Long id1, Long id2) {
        Friendship r = super.delete(id1, id2);
        if (r != null) persist();
        return r;
    }

    @Override
    public void deleteAllWith(Long userId) {
        super.deleteAllWith(userId);
        persist();
    }
}
