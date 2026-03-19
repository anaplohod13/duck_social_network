package com.ubb.repo;

import com.ubb.domain.Event;
import com.ubb.domain.RaceEvent;
import com.ubb.domain.User;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public  class EventDbRepository implements Repository<Long, Event> {

    private String url;
    private String username ;
    private String password;
    private Repository<Long, User> userRepo;

    private Map<Long, Event> data =new LinkedHashMap<>();

    public EventDbRepository(String url, String username, String password, Repository<Long, User> userRepo) {
        this.url = url;
        this.username = username;
        this.password = password;
        this.userRepo= userRepo;
        load();

    }
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    private void load() {
        data.clear();// inainte sa incarcam din baza de date stergem datele existente

        String sql="select id, name, type, m from events";
        try(Connection conn=getConnection();
            PreparedStatement ps= conn.prepareStatement(sql);
            ResultSet rs=ps.executeQuery())  {
            while(rs.next()){
                long id=rs.getLong("id");
                String name=rs.getString("name");
                String type =rs.getString("type");
                int m=rs.getInt("m");

                Event e;
                if("RACE".equals(type)){
                    e=new RaceEvent(id, name,m);
                } else {
                    throw new RuntimeException("Invalid type of event");
                }
                data.put(id,e);// adaugam eventul in data
            }
        }
            catch(SQLException ex){
                throw new RuntimeException("DB error load events: " + ex.getMessage());
            }
        String sql2="select event_id, user_id from event_subscribers";
        try(Connection conn=getConnection();
        PreparedStatement ps= conn.prepareStatement(sql2);
        ResultSet rs=ps.executeQuery()){
            while(rs.next()){
                long eventId=rs.getLong("event_id");
                long userId=rs.getLong("user_id");

                Event e=data.get(eventId);
                User u= userRepo.find(userId);

                if (e != null && u != null) {
                    e.subscribe(u); // foloseste logica din Event (nu dubleaza)
                }



            }
        }catch (SQLException ex) {
            throw new RuntimeException("DB error load event_subscribers: " + ex.getMessage());
        }


    }
    @Override
    public Event save (Event e){
        if (e ==null) throw new RuntimeException("Event is null");
        if (data.containsKey(e.getId())) {throw  new RuntimeException("Event already exists");}

        String sql="insert into events(id, name, type, m) values(?,?,?,?)";

        try(Connection conn=getConnection();
        PreparedStatement ps=conn.prepareStatement(sql)){
            ps.setLong(1,e.getId());
            ps.setString(2,e.getName());
            if(e instanceof RaceEvent){
                ps.setString(3,"RACE");
                ps.setInt(4,((RaceEvent) e).getM());

            }else throw new RuntimeException("Invalid type of event");
        ps.executeUpdate();
        }catch(SQLException ex){throw new RuntimeException("DB error save event: " + ex.getMessage());}
        for(User u: e.getSubscribers()){
            insertSubscriber(e.getId(),u.getId());
        }
        data.put(e.getId(),e);
        return null;

    }
    private void insertSubscriber(long eventId,long userId){

        String sql="insert into event_subscribers(event_id, user_id) values(?,?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, eventId);
            ps.setLong(2, userId);
            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException("DB error insert subscriber: " + ex.getMessage());
        }
    }
    @Override
    public Event delete(Long id) {
        Event old = data.remove(id);
        if (old == null) return null;

        String sql = "delete from events where id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException ex) {
            throw new RuntimeException("DB error delete event: " + ex.getMessage());
        }

        return old;
    }
    @Override
    public Event find(Long id) {
        return data.get(id);
    }

    @Override
    public Iterable<Event> getAll() {
        return data.values();
    }

    @Override
    public long size() {
        return data.size();
    }


    public void persistSubscribe(Long eventId, Long userId) {
        insertSubscriber(eventId, userId);
    }

}
