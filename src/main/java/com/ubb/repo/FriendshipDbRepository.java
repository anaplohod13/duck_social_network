package com.ubb.repo;

import com.ubb.domain.Friendship;
import com.ubb.validators.Validator;

import java.sql.*;

/**
 * Repo de prietenii cu persistenta in baza de date (tabela friendships).
 * Extinde InMemoryFriendshipRepo: logica de Set + validator ramane,
 * iar aici adaugam operatiile JDBC (INSERT / DELETE).
 */
public class FriendshipDbRepository extends InMemoryFriendshipRepo {

    private final String url;
    private final String username;
    private final String password;

    public FriendshipDbRepository(String url,
                                  String username,
                                  String password,
                                  Validator<Friendship> validator) {
        super(validator);
        this.url = url;
        this.username = username;
        this.password = password;
        loadFromDb();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /** Citeste toate prieteniile din tabela friendships in memorie. */
    private void loadFromDb() {
        String sql = "select id1, id2 from friendships";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                long id1 = rs.getLong("id1");
                long id2 = rs.getLong("id2");
                try {
                    super.save(new Friendship(id1, id2));
                } catch (RuntimeException ignore) {
                    // daca sunt dubluri sau erori in DB, le sarim
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("DB error load friendships: " + e.getMessage());
        }
    }

    /** INSERT in DB + in memorie. */
    @Override
    public Friendship save(Friendship f) {
        // intai logica de memorie (validator + verificare dubluri)
        Friendship rez = super.save(f);

        // daca nu a aruncat exceptie, bagam si in DB
        String sql = "insert into friendships(id1, id2) values (?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, f.getId1());
            ps.setLong(2, f.getId2());
            ps.executeUpdate();
            return rez;
        } catch (SQLException e) {
            throw new RuntimeException("DB error save friendship: " + e.getMessage());
        }
    }

    /** Sterge o prietenie (id1,id2) din memorie + DB. */
    @Override
    public Friendship delete(Long id1, Long id2) {
        Friendship old = super.delete(id1, id2);
        if (old == null) return null;

        String sql = "delete from friendships where id1 = ? and id2 = ? or id1 = ? and id2 = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // prietenia este nedirectionala, deci stergem (id1,id2) si (id2,id1)
            ps.setLong(1, id1);
            ps.setLong(2, id2);
            ps.setLong(3, id2);
            ps.setLong(4, id1);
            ps.executeUpdate();
            return old;
        } catch (SQLException e) {
            throw new RuntimeException("DB error delete friendship: " + e.getMessage());
        }
    }

    /** Sterge toate prieteniile in care apare userId (memorie + DB). */
    @Override
    public void deleteAllWith(Long userId) {
        super.deleteAllWith(userId);

        String sql = "delete from friendships where id1 = ? or id2 = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.setLong(2, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("DB error deleteAllWith: " + e.getMessage());
        }
    }
}
