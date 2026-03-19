package com.ubb.repo;

import com.ubb.domain.FriendRequest;
import com.ubb.domain.RequestStatus;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FriendRequestDbRepository {

    private final String url;
    private final String username;
    private final String password;

    public FriendRequestDbRepository(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    public void save(FriendRequest r) {
        String sql = "insert into friend_requests(id, from_id, to_id, status) values (?,?,?,?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, r.getId());
            ps.setLong(2, r.getFromId());
            ps.setLong(3, r.getToId());
            ps.setString(4, r.getStatus().name());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("DB error save friend_request: " + e.getMessage());
        }
    }

    public FriendRequest find(Long id) {
        String sql = "select * from friend_requests where id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                long rid = rs.getLong("id");
                long from = rs.getLong("from_id");
                long to = rs.getLong("to_id");
                RequestStatus st = RequestStatus.valueOf(rs.getString("status"));

                return new FriendRequest(rid, from, to, st);
            }

        } catch (SQLException e) {
            throw new RuntimeException("DB error find friend_request: " + e.getMessage());
        }
    }

    public void updateStatus(Long id, RequestStatus status) {
        String sql = "update friend_requests set status = ? where id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setLong(2, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("DB error updateStatus friend_request: " + e.getMessage());
        }
    }

    // verificare daca exista deja request PENDING intre 2 useri (in orice directie)
    public boolean existsPendingBetween(Long a, Long b) {
        String sql = """
            select count(*) as cnt
            from friend_requests
            where status = 'PENDING'
              and ((from_id = ? and to_id = ?) or (from_id = ? and to_id = ?))
            """;
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, a);
            ps.setLong(2, b);
            ps.setLong(3, b);
            ps.setLong(4, a);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong("cnt") > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("DB error existsPendingBetween: " + e.getMessage());
        }
    }

    // cererile primite de user (PENDING)
    public List<FriendRequest> findPendingForUser(Long userId) {
        String sql = "select * from friend_requests where to_id = ? and status = 'PENDING' order by id";
        List<FriendRequest> rez = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long id = rs.getLong("id");
                    long from = rs.getLong("from_id");
                    long to = rs.getLong("to_id");
                    RequestStatus st = RequestStatus.valueOf(rs.getString("status"));
                    rez.add(new FriendRequest(id, from, to, st));
                }
            }
            return rez;

        } catch (SQLException e) {
            throw new RuntimeException("DB error findPendingForUser: " + e.getMessage());
        }
    }
}
