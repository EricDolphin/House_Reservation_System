package learn.reserving.data;

import learn.reserving.models.Host;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import static org.junit.jupiter.api.Assertions.*;

class HostFileRepositoryTest {

    static final String SEED_PATH = "./data/host_test/host-seed.csv";
    static final String TEST_PATH = "./data/host_test/host-test.csv";

    HostFileRepository repository = new HostFileRepository(TEST_PATH);


    @BeforeEach
    void setUp() throws IOException {
        Path seedPath = Paths.get(SEED_PATH);
        Path testPath = Paths.get(TEST_PATH);
        Files.copy(seedPath, testPath, StandardCopyOption.REPLACE_EXISTING);
    }


    @Test
    void findAll() {
        assertEquals(1000, repository.findAll().size());
    }

    @Test
    void findByHost() {
        Host host = repository.findAll().get(0);

        Host found = repository.findByHostEmail(host.getEmail());

        assertNotNull(found);
        assertEquals(host.getId(), found.getId());
    }

    @Test
    void add() throws DataException {
        Host host = new Host(
                "new-id",
                "Jane",
                "jane@email.com",
                "(123) 1234567",
                "123 Street",
                "City",
                "NJ",
                12345,
                new java.math.BigDecimal("100.00"),
                new java.math.BigDecimal("120.00")
        );

        Host added = repository.add(host);

        assertNotNull(added);
        assertEquals("Jane", added.getLastName());

        Host fromFile = repository.findByHostEmail("jane@email.com");
        assertNotNull(fromFile);
    }

    @Test
    void update() throws DataException {
        Host host = repository.findAll().get(0);
        host.setLastName("Updated");

        boolean result = repository.update(host);

        assertTrue(result);

        Host updated = repository.findAll().get(0);
        assertEquals("Updated", updated.getLastName());
    }

    @Test
    void delete() throws DataException {
        Host host = repository.findAll().get(0);

        boolean result = repository.delete(host);

        assertTrue(result);

        assertFalse(repository.findAll().stream()
                .anyMatch(h -> h.getId().equals(host.getId())));
    }
}