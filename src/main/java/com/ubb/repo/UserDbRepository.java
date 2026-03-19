package com.ubb.repo;

import com.ubb.domain.*;
import com.ubb.repo.paging.Page;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UserDbRepository implements Repository<Long, User> {

    private String url;
    private String username;
    private String password;

    public UserDbRepository(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    // construieste un User (Person sau Duck) dintr-un rand din tabel
    private User buildUserFromResultSet(ResultSet rs) throws SQLException {
        Long id = rs.getLong("id");
        String type = rs.getString("type");
        String usern = rs.getString("username");
        String email = rs.getString("email");
        String pwd = rs.getString("password");

        if ("PERSON".equals(type)) {
            String nume = rs.getString("nume");
            String prenume = rs.getString("prenume");
            String ocupatie = rs.getString("ocupatie");
            int emp = rs.getInt("nivel_empatie");
            Date d = rs.getDate("data_nasterii");
            LocalDate dn = (d == null) ? null : d.toLocalDate();
            return new Person(id, usern, email, pwd, nume, prenume, ocupatie, emp, dn);
        } else if ("DUCK".equals(type)) {
            String tipStr = rs.getString("tip_rata");
            TipRata tip = TipRata.valueOf(tipStr);
            double viteza = rs.getDouble("viteza");
            double rez = rs.getDouble("rezistenta");

            if (tip == TipRata.SWIMMING) {
                return new SwimmingDuck(id, usern, email, pwd, viteza, rez);
            } else if (tip == TipRata.FLYING) {
                return new FlyingDuck(id, usern, email, pwd, viteza, rez);
            } else { // FLYING_AND_SWIMMING
                return new HybridDuck(id, usern, email, pwd, viteza, rez);
            }
        } else {
            throw new RuntimeException("Tip necunoscut in DB: " + type);
        }
    }



    @Override
    public User find(Long id) {
        if (id == null) return null;

        String sql = "select * from users where id = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return buildUserFromResultSet(rs);
                } else {
                    return null;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("DB error at find: " + e.getMessage());
        }
    }

    @Override
    public Iterable<User> getAll() {
        Set<User> users = new HashSet<>();
        String sql = "select * from users";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                users.add(buildUserFromResultSet(rs));
            }
            return users;
        } catch (SQLException e) {
            throw new RuntimeException("DB error at getAll: " + e.getMessage());
        }
    }

    public Iterable<User> getPage(int page, int size) {


        int offset = page * size;

        Set<User> users = new HashSet<>();
        String sql = "select * from users order by id limit ? offset ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, size);
            statement.setInt(2, offset);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    users.add(buildUserFromResultSet(rs));
                }
            }
            return users;

        } catch (SQLException e) {
            throw new RuntimeException("DB error at getPage: " + e.getMessage());
        }
    }

    public Iterable<User> getDucksPage(int page, int size, TipRata tip) {
        if (page < 0) page = 0;
        if (size <= 0) size = 10;
        int offset = page * size;

        Set<User> users = new HashSet<>();

        String sqlAll =
                "select * from users " +
                        "where type = 'DUCK' " +
                        "order by id " +
                        "limit ? offset ?";

        String sqlTip =
                "select * from users " +
                        "where type = 'DUCK' and tip_rata = ? " +
                        "order by id " +
                        "limit ? offset ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(tip == null ? sqlAll : sqlTip)) {

            int k = 1;
            if (tip != null) {
                statement.setString(k++, tip.name()); // tip_rata e stocat ca text (name) :contentReference[oaicite:1]{index=1}
            }
            statement.setInt(k++, size);
            statement.setInt(k, offset);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    users.add(buildUserFromResultSet(rs)); // iti construieste Duck corect :contentReference[oaicite:2]{index=2}
                }
            }
            return users;

        } catch (SQLException e) {
            throw new RuntimeException("DB error at getDucksPage: " + e.getMessage());
        }
    }


    public long count() {
        String sql = "select count(*) from users";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            rs.next();               // avem exact un singur rand rezultat
            return rs.getLong(1);    // coloana 1 = count(*)

        } catch (SQLException e) {
            throw new RuntimeException("DB error at count: " + e.getMessage());
        }
    }
    public long countDucks(TipRata tip) {
        String sqlAll = "select count(*) as cnt from users where type = 'DUCK'";
        String sqlTip = "select count(*) as cnt from users where type = 'DUCK' and tip_rata = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(tip == null ? sqlAll : sqlTip)) {

            if (tip != null) {
                statement.setString(1, tip.name());
            }

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) return rs.getLong("cnt");
                return 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("DB error at countDucks: " + e.getMessage());
        }
    }



    @Override
    public User save(User entity) {


        //  daca exista id-ul, nu salvam
        if (find(entity.getId()) != null) {
            return entity; // deja exista
        }

        String sql = "insert into users(" +
                "id, type, username, email, password, " +
                "nume, prenume, ocupatie, nivel_empatie, data_nasterii, " +
                "tip_rata, viteza, rezistenta) " +
                "values (?,?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, entity.getId());

            if (entity instanceof Person p) {
                statement.setString(2, "PERSON");
                statement.setString(3, p.getUsername());
                statement.setString(4, p.getEmail());
                statement.setString(5, p.getPassword());

                statement.setString(6, p.getNume());
                statement.setString(7, p.getPrenume());
                statement.setString(8, p.getOcupatie());
                statement.setInt(9, p.getNivelEmpatie());
                if (p.getDataNasterii() == null) {
                    statement.setDate(10, null);
                } else {
                    statement.setDate(10, Date.valueOf(p.getDataNasterii()));
                }

                statement.setNull(11, Types.VARCHAR);
                statement.setNull(12, Types.DOUBLE);
                statement.setNull(13, Types.DOUBLE);

            } else if (entity instanceof Duck d) {
                statement.setString(2, "DUCK");
                statement.setString(3, d.getUsername());
                statement.setString(4, d.getEmail());
                statement.setString(5, d.getPassword());

                statement.setNull(6, Types.VARCHAR);
                statement.setNull(7, Types.VARCHAR);
                statement.setNull(8, Types.VARCHAR);
                statement.setNull(9, Types.INTEGER);
                statement.setNull(10, Types.DATE);

                statement.setString(11, d.getTip().name());
                statement.setDouble(12, d.getViteza());
                statement.setDouble(13, d.getRezistenta());
            } else {
                throw new RuntimeException("Tip necunoscut la save user");
            }

            int response = statement.executeUpdate();
            //daca am reusit sa salvam returnam userul altfel null
            return response == 0 ? entity : null;

        } catch (SQLException e) {
            throw new RuntimeException("DB error at save: " + e.getMessage());
        }
    }

    @Override
    public User delete(Long id) {
        if (id == null) {
            throw new IllegalArgumentException("Id cannot be null");
        }

        User found = find(id);
        if (found == null) return null;

        String sql = "delete from users where id = ?";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, id);
            int response = statement.executeUpdate();
            return response == 0 ? null : found;

        } catch (SQLException e) {
            throw new RuntimeException("DB error at delete: " + e.getMessage());
        }
    }


    @Override
    public long size() {
        String sql = "select count(*) as cnt from users";

        try (Connection connection = DriverManager.getConnection(url, username, password);
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            if (rs.next()) {
                return rs.getLong("cnt");
            }
            return 0;
        } catch (SQLException e) {
            throw new RuntimeException("DB error at size: " + e.getMessage());
        }
    }
}
