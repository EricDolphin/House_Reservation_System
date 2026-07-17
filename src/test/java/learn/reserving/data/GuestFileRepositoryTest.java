package learn.reserving.data;

import learn.reserving.models.Guest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

import static org.junit.jupiter.api.Assertions.*;

class GuestFileRepositoryTest {

    static final String SEED_PATH = "./data/guest_test/guest-seed.csv";
    static final String TEST_PATH = "./data/guest_test/guest-test.csv";
    static final int NEXT_ID = 1001;

    GuestFileRepository repository = new GuestFileRepository(TEST_PATH);

    @BeforeEach
    void setUp() throws IOException {
        Path seedPath = Paths.get(SEED_PATH);
        Path testPath = Paths.get(TEST_PATH);
        Files.copy(seedPath, testPath, StandardCopyOption.REPLACE_EXISTING);
    }

    @Test
    void shouldFindAll() {
        assertTrue(repository.findAll().size() == NEXT_ID - 1);
    }

    @Test
    void findByUserID() {
        Guest guest = repository.findByUserID(1);

        assertNotNull(guest);
        assertEquals(1, guest.getId());
    }

    @Test
    void add() throws DataException {
        Guest guest = new Guest(0, "Test", "User", "test@email.com", "(123) 1234567", "NJ");

        Guest added = repository.add(guest);

        assertNotNull(added);
        assertEquals(NEXT_ID, added.getId());

        Guest fromFile = repository.findByUserID(NEXT_ID);
        assertNotNull(fromFile);
        assertEquals("Test", fromFile.getFirstName());
    }

    @Test
    void update() throws DataException {
        Guest guest = repository.findByUserID(1);
        guest.setLastName("Updated");

        boolean result = repository.update(guest);

        assertTrue(result);

        Guest updated = repository.findByUserID(1);
        assertEquals("Updated", updated.getLastName());
    }

    @Test
    void delete() throws DataException {
        Guest guest = repository.findByUserID(1);

        boolean result = repository.delete(guest);

        assertTrue(result);

        assertNull(repository.findByUserID(1));
    }
}