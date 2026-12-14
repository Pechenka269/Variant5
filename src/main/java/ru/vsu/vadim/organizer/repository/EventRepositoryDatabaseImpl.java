package ru.vsu.vadim.organizer.repository;

import ru.vsu.vadim.organizer.model.Birthday;
import ru.vsu.vadim.organizer.model.Event;
import ru.vsu.vadim.organizer.model.Meeting;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class EventRepositoryDatabaseImpl implements EventRepository {

    private static final String TYPE_BIRTHDAY = "BIRTHDAY";
    private static final String TYPE_MEETING = "MEETING";

    private final DataSource dataSource;

    public EventRepositoryDatabaseImpl(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void save(Event event) {
        var query = "INSERT INTO event (id, type, date, description, name, birth_hour, gift, person, start_time) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setObject(1, event.getId());
            statement.setString(3, event.getDate());
            statement.setString(4, event.getDescription());

            if (event instanceof Birthday birthday) {
                statement.setString(2, TYPE_BIRTHDAY);
                statement.setString(5, birthday.getName());
                statement.setString(6, birthday.getBirthHour());
                statement.setString(7, birthday.getGift());
                statement.setNull(8, java.sql.Types.VARCHAR);
                statement.setNull(9, java.sql.Types.VARCHAR);
            } else if (event instanceof Meeting meeting) {
                statement.setString(2, TYPE_MEETING);
                statement.setNull(5, java.sql.Types.VARCHAR);
                statement.setNull(6, java.sql.Types.VARCHAR);
                statement.setNull(7, java.sql.Types.VARCHAR);
                statement.setString(8, meeting.getPerson());
                statement.setString(9, meeting.getStartTime());
            } else {
                throw new IllegalArgumentException("Неизвестный тип события: " + event.getClass());
            }

            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось сохранить событие", e);
        }
    }

    @Override
    public List<Event> findAll() {
        var query = "SELECT * FROM event ORDER BY date";

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            var events = new ArrayList<Event>();
            while (resultSet.next()) {
                events.add(mapEvent(resultSet));
            }
            return events;
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось получить список событий", e);
        }
    }

    @Override
    public Event findById(UUID id) {
        var query = "SELECT * FROM event WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapEvent(resultSet);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось найти событие", e);
        }
    }

    @Override
    public boolean deleteById(UUID id) {
        var query = "DELETE FROM event WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {

            statement.setObject(1, id);
            return statement.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось удалить событие", e);
        }
    }

    private Event mapEvent(ResultSet resultSet) throws SQLException {
        UUID id = resultSet.getObject("id", UUID.class);
        String type = resultSet.getString("type");
        String date = resultSet.getString("date");
        String description = resultSet.getString("description");

        if (TYPE_BIRTHDAY.equals(type)) {
            return new Birthday(
                    id,
                    date,
                    description,
                    resultSet.getString("name"),
                    resultSet.getString("birth_hour"),
                    resultSet.getString("gift")
            );
        }
        if (TYPE_MEETING.equals(type)) {
            return new Meeting(
                    id,
                    date,
                    description,
                    resultSet.getString("person"),
                    resultSet.getString("start_time")
            );
        }
        throw new IllegalStateException("Неизвестный тип события в БД: " + type);
    }
}
