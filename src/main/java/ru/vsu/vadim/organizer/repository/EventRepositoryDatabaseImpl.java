package ru.vsu.vadim.organizer.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import ru.vsu.vadim.organizer.model.Birthday;
import ru.vsu.vadim.organizer.model.Event;
import ru.vsu.vadim.organizer.model.EventType;
import ru.vsu.vadim.organizer.model.Meeting;

import javax.sql.DataSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

@Repository
public class EventRepositoryDatabaseImpl implements EventRepository {
    private final JdbcTemplate jdbc;

    public EventRepositoryDatabaseImpl(DataSource dataSource) {
        jdbc = new JdbcTemplate(dataSource);
    }

    @Override
    public void save(Event event) {
        jdbc.update("""
                INSERT INTO event (type, date, description, name, birth_hour, gift, person, start_time, id)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """, eventValues(event));
    }

    @Override
    public boolean update(Event event) {
        return jdbc.update("""
                UPDATE event
                SET type = ?, date = ?, description = ?, name = ?, birth_hour = ?, gift = ?,
                    person = ?, start_time = ?
                WHERE id = ?
                """, eventValues(event)) > 0;
    }

    @Override
    public List<Event> findAll() {
        return jdbc.query("SELECT * FROM event ORDER BY date, id", this::mapEvent);
    }

    @Override
    public Event findById(UUID id) {
        return jdbc.query("SELECT * FROM event WHERE id = ?", this::mapEvent, id)
                .stream().findFirst().orElse(null);
    }

    @Override
    public boolean deleteById(UUID id) {
        return jdbc.update("DELETE FROM event WHERE id = ?", id) > 0;
    }

    private Object[] eventValues(Event event) {
        Birthday birthday = event instanceof Birthday item ? item : null;
        Meeting meeting = event instanceof Meeting item ? item : null;
        return new Object[] {
                event.getType().name(), event.getDate(), event.getDescription(),
                birthday == null ? null : birthday.getName(),
                birthday == null ? null : birthday.getBirthHour(),
                birthday == null ? null : birthday.getGift(),
                meeting == null ? null : meeting.getPerson(),
                meeting == null ? null : meeting.getStartTime(),
                event.getId()
        };
    }

    private Event mapEvent(ResultSet row, int rowNumber) throws SQLException {
        UUID id = row.getObject("id", UUID.class);
        String date = row.getString("date");
        String description = row.getString("description");

        return switch (EventType.valueOf(row.getString("type"))) {
            case BIRTHDAY -> new Birthday(id, date, description,
                    row.getString("name"), row.getString("birth_hour"), row.getString("gift"));
            case MEETING -> new Meeting(id, date, description,
                    row.getString("person"), row.getString("start_time"));
        };
    }
}
