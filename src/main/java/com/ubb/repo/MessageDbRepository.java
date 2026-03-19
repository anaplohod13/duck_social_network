package com.ubb.repo;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.ubb.domain.Message;
import com.ubb.domain.ReplyMessage;
import com.ubb.domain.User;

import java.sql.*;
import java.util.List;

public class MessageDbRepository {
    private final String url;
    private final String dbUser;
    private final String dbPass;
    private  Repository<Long, User> userRepo;


    public MessageDbRepository(String url, String dbUser, String dbPass,
                               Repository<Long, User> userRepo) {
        this.url = url;
        this.dbUser = dbUser;
        this.dbPass = dbPass;
        this.userRepo = userRepo;
    }

    public void save(Message m) {
        String sqlMsg = "insert into messages(id, from_id, text, date_time, reply_to) values (?,?,?,?,?)";
        String sqlRec = "insert into message_receivers(message_id, to_id) values (?,?)";

        try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass)) {
            conn.setAutoCommit(false);

            // 1) insert in messages
            try (PreparedStatement ps = conn.prepareStatement(sqlMsg)) {
                ps.setLong(1, m.getId());
                ps.setLong(2, m.getFrom().getId());
                ps.setString(3, m.getMessage());
                ps.setTimestamp(4, Timestamp.valueOf(m.getDate()));

                Long replyId = null;
                if (m instanceof ReplyMessage rm) {
                    replyId = rm.getRepliedTo().getId();
                }

                if (replyId == null) ps.setNull(5, Types.BIGINT);
                else ps.setLong(5, replyId);

                ps.executeUpdate();
            }

            // 2) insert in message_receivers
            try (PreparedStatement ps = conn.prepareStatement(sqlRec)) {
                List<User> to = m.getTo();
                for (User u : to) {
                    ps.setLong(1, m.getId());
                    ps.setLong(2, u.getId());
                    ps.executeUpdate();
                }
            }

            conn.commit();
            conn.setAutoCommit(true);

        } catch (SQLException e) {
            throw new RuntimeException("DB error save message: " + e.getMessage());
        }
    }

    //lista tututor userilor cu care a vorbit un user anume cu userId
    public List<Long> findChatPartnerIds(Long userId) {
        List<Long> partners = new ArrayList<>();

        String sql =
                "select distinct partner_id " +
                        "from ( " +
                        "   select mr.to_id as partner_id " +
                        "   from messages m " +
                        "   join message_receivers mr on mr.message_id = m.id " +
                        "   where m.from_id = ? " +
                        "   union " +
                        "   select m.from_id as partner_id " +
                        "   from messages m " +
                        "   join message_receivers mr on mr.message_id = m.id " +
                        "   where mr.to_id = ? " +
                        ") t " +
                        "where partner_id <> ?";

        try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, userId);
            ps.setLong(2, userId);
            ps.setLong(3, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    partners.add(rs.getLong("partner_id"));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("DB error findChatPartnerIds: " + e.getMessage());
        }

        return partners;
    }
    // metoda care returneaza lista  tuturor userilor carora a fost trimis mesajul cu messageId
    private List<User> loadReceivers(Connection conn, long messageId) throws SQLException {
        List<User> toUsers = new ArrayList<>();
        String sql = "select to_id from message_receivers where message_id = ?";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, messageId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long toId = rs.getLong("to_id");
                    User u = this.userRepo.find(toId);
                    if (u != null) toUsers.add(u);
                }
            }
        }

        return toUsers;
    }
    // metoda care ne da un mesaj dupa id si us
    public Message findOneMessage(Long id) {
        String sql = "select id, from_id, text, date_time, reply_to from messages where id = ?";

        try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                long mid = rs.getLong("id");
                long fromId = rs.getLong("from_id");
                String text = rs.getString("text");
                LocalDateTime dt = rs.getTimestamp("date_time").toLocalDateTime();
                Long replyTo = rs.getObject("reply_to") == null ? null : rs.getLong("reply_to");

                User from = this.userRepo.find(fromId);
                List<User> toList = loadReceivers(conn, mid);

                if (replyTo == null) {
                    return new Message(mid, from, toList, text, dt);
                } else {
                    Message replied = findOneMessage(replyTo); // mesajul REAL
                    return new ReplyMessage(mid, from, toList, text, dt, replied);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("DB error findOneMessage: " + e.getMessage());
        }
    }

    public List<Message> findConversation(Long u1, Long u2) {
        List<Message> msgs = new ArrayList<>();

        String sql =
                "select distinct m.id, m.from_id, m.text, m.date_time, m.reply_to " +
                        "from messages m " +
                        "join message_receivers mr on mr.message_id = m.id " +
                        "where (m.from_id = ? and mr.to_id = ?) " +
                        "   or (m.from_id = ? and mr.to_id = ?) " +
                        "order by m.date_time";

        try (Connection conn = DriverManager.getConnection(url, dbUser, dbPass);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, u1);
            ps.setLong(2, u2);
            ps.setLong(3, u2);
            ps.setLong(4, u1);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    long id = rs.getLong("id");
                    long fromId = rs.getLong("from_id");
                    String text = rs.getString("text");
                    LocalDateTime dt = rs.getTimestamp("date_time").toLocalDateTime();

                    Long replyTo = rs.getObject("reply_to") == null ? null : rs.getLong("reply_to");

                    User from = this.userRepo.find(fromId);
                    List<User> toList = loadReceivers(conn, id);

                    if (replyTo == null) {
                        msgs.add(new Message(id, from, toList, text, dt));
                    } else {
                        Message replied = findOneMessage(replyTo);
                        msgs.add(new ReplyMessage(id, from, toList, text, dt, replied));
                    }
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("DB error findConversation: " + e.getMessage());
        }

        return msgs;
    }


}
