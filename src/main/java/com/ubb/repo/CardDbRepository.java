package com.ubb.repo;

import com.ubb.domain.Card;
import com.ubb.domain.Duck;
import com.ubb.domain.User;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class CardDbRepository implements Repository<Long, Card<Duck>> {

    private final String url;
    private final String username;
    private final String password;
    private final Repository<Long, User> userRepo;

    private final Map<Long, Card<Duck>> data = new LinkedHashMap<>();

    public CardDbRepository(String url, String username, String password, Repository<Long, User> userRepo) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.userRepo = userRepo;
        load();
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    private void load() {
        data.clear();

        // 1) load cards
        String sql = "select id, nume from cards";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                long id = rs.getLong("id");
                String nume = rs.getString("nume");
                data.put(id, new Card<>(id, nume));
            }

        } catch (SQLException ex) {
            throw new RuntimeException("DB error load cards: " + ex.getMessage());
        }

        // 2) load members
        String sql2 = "select card_id, duck_id from card_members";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql2);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                long cardId = rs.getLong("card_id");
                long duckId = rs.getLong("duck_id");

                Card<Duck> c = data.get(cardId);
                User u = userRepo.find(duckId);

                if (c != null && u instanceof Duck d) {
                    c.addDuck(d);
                }
            }

        } catch (SQLException ex) {
            throw new RuntimeException("DB error load card_members: " + ex.getMessage());
        }
    }

    @Override
    public Card<Duck> save(Card<Duck> c) {
        if (c == null) throw new RuntimeException("Card null");
        if (data.containsKey(c.getId())) throw new RuntimeException("Card duplicat");

        String sql = "insert into cards(id, nume) values (?,?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, c.getId());
            ps.setString(2, c.getNume());
            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException("DB error save card: " + ex.getMessage());
        }

        for (Duck d : c.getMembri()) {
            insertMember(c.getId(), d.getId());
        }

        data.put(c.getId(), c);
        return null;
    }

    private void insertMember(Long cardId, Long duckId) {
        String sql = "insert into card_members(card_id, duck_id) values (?,?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, cardId);
            ps.setLong(2, duckId);
            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException("DB error insert card member: " + ex.getMessage());
        }
    }

    @Override
    public Card<Duck> delete(Long id) {
        Card<Duck> old = data.remove(id);
        if (old == null) return null;

        String sql = "delete from cards where id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException("DB error delete card: " + ex.getMessage());
        }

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

    // OPTIONAL daca vrei persistenta imediata cand adaugi/scoti rata
    public void persistAddDuck(Long cardId, Long duckId) {
        insertMember(cardId, duckId);
    }

    public void persistRemoveDuck(Long cardId, Long duckId) {
        String sql = "delete from card_members where card_id = ? and duck_id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, cardId);
            ps.setLong(2, duckId);
            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException("DB error remove card member: " + ex.getMessage());
        }
    }
}
