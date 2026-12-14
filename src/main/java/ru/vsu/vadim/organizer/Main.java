package ru.vsu.vadim.organizer;

import org.postgresql.ds.PGSimpleDataSource;
import ru.vsu.vadim.organizer.controller.CmdController;
import ru.vsu.vadim.organizer.repository.EventRepository;
import ru.vsu.vadim.organizer.repository.EventRepositoryDatabaseImpl;
import ru.vsu.vadim.organizer.service.EventService;
import ru.vsu.vadim.organizer.service.EventServiceImpl;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        DataSource dataSource = createDataSource();
        initializeDatabase(dataSource);

        Scanner scanner = new Scanner(System.in);
        EventRepository repository = new EventRepositoryDatabaseImpl(dataSource);
        EventService service = new EventServiceImpl(repository);
        CmdController controller = new CmdController(service, scanner);
        controller.run();
    }

    public static DataSource createDataSource() {
        PGSimpleDataSource dataSource = new PGSimpleDataSource();

        dataSource.setServerNames(new String[]{"localhost"});
        dataSource.setPortNumbers(new int[]{5432});
        dataSource.setDatabaseName("organizer");
        dataSource.setUser("organizer");
        dataSource.setPassword("organizer");

        return dataSource;
    }


    public static void initializeDatabase(DataSource dataSource) {
        var query = """
                CREATE TABLE IF NOT EXISTS event (
                    id          UUID PRIMARY KEY,
                    type        VARCHAR(20)  NOT NULL,
                    date        VARCHAR(10)  NOT NULL,
                    description TEXT,
                    name        VARCHAR(255),
                    birth_hour  VARCHAR(20),
                    gift        VARCHAR(255),
                    person      VARCHAR(255),
                    start_time  VARCHAR(20)
                )
                """;

        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(query);
        } catch (SQLException e) {
            throw new RuntimeException("Не удалось инициализировать базу данных", e);
        }
    }
}
