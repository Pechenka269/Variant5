package ru.vsu.vadim.organizer.service;

import ru.vsu.vadim.organizer.api.EventRequest;
import ru.vsu.vadim.organizer.exception.EventNotFoundException;
import ru.vsu.vadim.organizer.exception.InvalidEventException;
import ru.vsu.vadim.organizer.model.Event;

import java.util.List;
import java.util.UUID;

public interface EventService {
    void addEvent(Event event);
    Event create(EventRequest request) throws InvalidEventException;
    Event update(UUID id, EventRequest request) throws InvalidEventException, EventNotFoundException;
    List<Event> getAllEvents();
    List<Event> getEventsByDatePrefix(String prefix);
    Event getById(UUID id) throws EventNotFoundException;
    void deleteById(UUID id) throws EventNotFoundException;
}
