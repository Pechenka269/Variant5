package ru.vsu.vadim.organizer.service;

import org.springframework.stereotype.Service;
import ru.vsu.vadim.organizer.api.EventRequest;
import ru.vsu.vadim.organizer.exception.EventNotFoundException;
import ru.vsu.vadim.organizer.exception.InvalidEventException;
import ru.vsu.vadim.organizer.model.Birthday;
import ru.vsu.vadim.organizer.model.Meeting;
import ru.vsu.vadim.organizer.model.Event;
import ru.vsu.vadim.organizer.repository.EventRepository;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class EventServiceImpl implements EventService {
    private final EventRepository repository;

    public EventServiceImpl(EventRepository repository) {
        this.repository = repository;
    }

    @Override
    public void addEvent(Event event) {
        repository.save(event);
    }

    @Override
    public Event create(EventRequest request) throws InvalidEventException {
        Event event = toEvent(UUID.randomUUID(), request);
        addEvent(event);
        return event;
    }

    @Override
    public Event update(UUID id, EventRequest request) throws InvalidEventException, EventNotFoundException {
        Event event = toEvent(id, request);
        if (!repository.update(event)) {
            throw new EventNotFoundException(id);
        }
        return event;
    }

    private Event toEvent(UUID id, EventRequest request) throws InvalidEventException {
        if (request.type() == null) {
            throw new InvalidEventException("Выберите тип события");
        }
        String date = request.date();
        try {
            if (date == null || !date.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}") || LocalDate.parse(date).getYear() == 0) {
                throw new InvalidEventException("Введите дату в формате ГГГГ-ММ-ДД");
            }
        } catch (DateTimeParseException e) {
            throw new InvalidEventException("Указана несуществующая дата");
        }

        return switch (request.type()) {
            case BIRTHDAY -> new Birthday(id, date, request.description(),
                    requiredText(request.name(), "Имя именинника", 255),
                    shortText(request.birthHour(), "Время рождения", 20),
                    shortText(request.gift(), "Подарок", 255));
            case MEETING -> new Meeting(id, date, request.description(),
                    requiredText(request.person(), "Собеседник", 255),
                    shortText(request.startTime(), "Время начала", 20));
        };
    }

    private String requiredText(String value, String field, int limit) throws InvalidEventException {
        String text = shortText(value, field, limit);
        if (text == null || text.isEmpty()) {
            throw new InvalidEventException("Заполните поле «" + field + "»");
        }
        return text;
    }

    private String shortText(String value, String field, int limit) throws InvalidEventException {
        String text = value == null ? null : value.strip();
        if (text != null && text.length() > limit) {
            throw new InvalidEventException("Поле «" + field + "» должно содержать до " + limit + " символов");
        }
        return text;
    }

    @Override
    public List<Event> getAllEvents() {
        return repository.findAll();
    }

    @Override
    public List<Event> getEventsByDatePrefix(String prefix) {
        List<Event> result = new ArrayList<>();
        for (Event event : repository.findAll()) {
            if (event.getDate().startsWith(prefix)) {
                result.add(event);
            }
        }
        return result;
    }

    @Override
    public Event getById(UUID id) throws EventNotFoundException {
        Event event = repository.findById(id);
        if (event == null) {
            throw new EventNotFoundException(id);
        }
        return event;
    }

    @Override
    public void deleteById(UUID id) throws EventNotFoundException {
        boolean deleted = repository.deleteById(id);
        if (!deleted) {
            throw new EventNotFoundException(id);
        }
    }
}
