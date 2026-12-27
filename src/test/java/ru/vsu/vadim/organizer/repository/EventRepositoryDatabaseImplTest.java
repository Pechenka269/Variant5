package ru.vsu.vadim.organizer.repository;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import ru.vsu.vadim.organizer.model.Birthday;
import ru.vsu.vadim.organizer.model.Event;
import ru.vsu.vadim.organizer.model.Meeting;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EventRepositoryDatabaseImplTest {

    private static DataSource dataSource;

    private EventRepository repository;
    private final List<UUID> createdIds = new ArrayList<>();

    @BeforeAll
    static void initDatabase() {
        var environment = System.getenv();
        dataSource = new DriverManagerDataSource(
                environment.getOrDefault("DB_URL", "jdbc:postgresql://localhost:5433/organizer"),
                environment.getOrDefault("DB_USER", "organizer"),
                environment.getOrDefault("DB_PASSWORD", "organizer"));
        new ResourceDatabasePopulator(new ClassPathResource("schema.sql")).execute(dataSource);
    }

    @BeforeEach
    void setUp() {
        repository = new EventRepositoryDatabaseImpl(dataSource);
    }

    @AfterEach
    void tearDown() {
        for (UUID id : createdIds) {
            repository.deleteById(id);
        }
    }

    private void saveEvent(Event event) {
        repository.save(event);
        createdIds.add(event.getId());
    }

    @Test
    void testSaveAndFindByIdBirthday() {
        Birthday birthday = new Birthday("2006-10-15", "ДР", "Роман", "18:00", "Книга");
        saveEvent(birthday);

        Event found = repository.findById(birthday.getId());

        assertInstanceOf(Birthday.class, found);
        Birthday foundBirthday = (Birthday) found;
        assertEquals(birthday.getDate(), foundBirthday.getDate());
        assertEquals(birthday.getDescription(), foundBirthday.getDescription());
        assertEquals("Роман", foundBirthday.getName());
        assertEquals("18:00", foundBirthday.getBirthHour());
        assertEquals("Книга", foundBirthday.getGift());
    }

    @Test
    void testSaveAndFindByIdMeeting() {
        Meeting meeting = new Meeting("2026-09-20", "Встреча", "Андрей", "10:00");
        saveEvent(meeting);

        Event found = repository.findById(meeting.getId());

        assertInstanceOf(Meeting.class, found);
        Meeting foundMeeting = (Meeting) found;
        assertEquals(meeting.getDate(), foundMeeting.getDate());
        assertEquals("Андрей", foundMeeting.getPerson());
        assertEquals("10:00", foundMeeting.getStartTime());
    }

    @Test
    void testFindAll() {
        Event birthday = new Birthday("2026-08-01", "Праздник", "Мама", "12:00", "Цветы");
        Event meeting = new Meeting("2026-07-10", "БК", "Роман", "14:00");
        saveEvent(birthday);
        saveEvent(meeting);

        List<UUID> ids = repository.findAll().stream().map(Event::getId).toList();

        assertTrue(ids.contains(birthday.getId()));
        assertTrue(ids.contains(meeting.getId()));
    }

    @Test
    void testFindByIdNotFound() {
        Event found = repository.findById(UUID.randomUUID());
        assertNull(found);
    }

    @Test
    void testDeleteById() {
        Event meeting = new Meeting("2026-07-10", "БК", "Роман", "14:00");
        saveEvent(meeting);

        boolean deleted = repository.deleteById(meeting.getId());

        assertTrue(deleted);
        assertNull(repository.findById(meeting.getId()));
    }

    @Test
    void testDeleteByIdNotFound() {
        boolean deleted = repository.deleteById(UUID.randomUUID());
        assertFalse(deleted);
    }
}