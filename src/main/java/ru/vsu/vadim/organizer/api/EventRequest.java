package ru.vsu.vadim.organizer.api;

import ru.vsu.vadim.organizer.model.EventType;

public record EventRequest(
        EventType type,
        String date,
        String description,
        String name,
        String birthHour,
        String gift,
        String person,
        String startTime
) {
}
