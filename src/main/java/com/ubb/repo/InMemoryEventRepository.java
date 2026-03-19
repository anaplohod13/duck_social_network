package com.ubb.repo;

import com.ubb.domain.Event;

import java.util.LinkedHashMap;
import java.util.Map;

public class InMemoryEventRepository implements Repository<Long, Event> {

    private final Map<Long, Event> data = new LinkedHashMap<>();// evenimentele

    @Override
    public Event save(Event e) {
        if (e == null) throw new RuntimeException("Event null");
        if (data.containsKey(e.getId())) throw new RuntimeException("Event duplicat");
        data.put(e.getId(), e);
        return null;
    }

    @Override
    public Event delete(Long id) {
        return data.remove(id);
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
}
