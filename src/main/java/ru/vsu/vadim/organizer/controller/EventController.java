package ru.vsu.vadim.organizer.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.vsu.vadim.organizer.api.EventRequest;
import ru.vsu.vadim.organizer.exception.EventNotFoundException;
import ru.vsu.vadim.organizer.exception.InvalidEventException;
import ru.vsu.vadim.organizer.model.Event;
import ru.vsu.vadim.organizer.service.EventService;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
public class EventController {
    private final EventService service;

    public EventController(EventService service) {
        this.service = service;
    }

    @GetMapping
    public List<Event> list(@RequestParam(defaultValue = "") String datePrefix) {
        return datePrefix.isBlank() ? service.getAllEvents() : service.getEventsByDatePrefix(datePrefix.strip());
    }

    @GetMapping("/{id}")
    public Event get(@PathVariable UUID id) throws EventNotFoundException {
        return service.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Event create(@RequestBody EventRequest request) throws InvalidEventException {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public Event update(@PathVariable UUID id, @RequestBody EventRequest request)
            throws EventNotFoundException, InvalidEventException {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) throws EventNotFoundException {
        service.deleteById(id);
    }
}
