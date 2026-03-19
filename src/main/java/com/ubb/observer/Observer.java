
package com.ubb.observer;

import com.ubb.domain.Event;

public interface Observer {
    void update(Event event, String message);
}
