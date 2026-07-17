package learn.reserving.domain;

import learn.reserving.data.GuestRepositoryDouble;
import learn.reserving.models.Guest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GuestServiceTest {

    GuestService service;

    @BeforeEach
    void setup() {
        service = new GuestService(new GuestRepositoryDouble());
    }

    @Test
    void findByLastName() {
        List<Guest> result = service.findByLastName("Jam");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Jameson", result.get(0).getLastName());
    }

    @Test
    void findByLastNameNoMatch() {
        List<Guest> result = service.findByLastName("XYZ");

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    void addValid() throws Exception {
        Guest guest = new Guest(0, "Eric", "Smith", "eric@gmail.com", "(123) 1234567", "NJ");

        Result<Guest> result = service.add(guest);

        assertTrue(result.isSuccess());
        assertNotNull(result.getPayload());
        assertEquals("Eric", result.getPayload().getFirstName());
        assertTrue(result.getPayload().getId() > 0);
    }

    @Test
    void addInvalidEmail() throws Exception {
        Guest guest = new Guest(0, "Eric", "Smith", "bademail", "(123) 1234567", "NJ");

        Result<Guest> result = service.add(guest);

        assertFalse(result.isSuccess());
        assertNull(result.getPayload());
    }

    @Test
    void addInvalidPhone() throws Exception {
        Guest guest = new Guest(0, "Eric", "Smith", "eric@gmail.com", "1234567", "NJ");

        Result<Guest> result = service.add(guest);

        assertFalse(result.isSuccess());
    }

    @Test
    void addInvalidState() throws Exception {
        Guest guest = new Guest(0, "Eric", "Smith", "eric@gmail.com", "(123) 1234567", "New Jersey");

        Result<Guest> result = service.add(guest);

        assertFalse(result.isSuccess());
    }

    @Test
    void addNullGuest() throws Exception {
        Result<Guest> result = service.add(null);

        assertFalse(result.isSuccess());
    }

    @Test
    void updateValid() throws Exception {
        // ID 1 exists in the double
        Guest guest = new Guest(1, "Mel", "Updated", "Melj@gmail.com", "(555) 2345687", "NJ");

        Result<Guest> result = service.update(guest);

        assertTrue(result.isSuccess());
        assertEquals("Updated", result.getPayload().getLastName());
    }

    @Test
    void updateNotFound() throws Exception {
        Guest guest = new Guest(999, "Fake", "User", "fake@gmail.com", "(123) 1234567", "NJ");

        Result<Guest> result = service.update(guest);

        assertFalse(result.isSuccess());
    }

    @Test
    void updateInvalid() throws Exception {
        Guest guest = new Guest(1, "", "", "bad", "123", "N");

        Result<Guest> result = service.update(guest);

        assertFalse(result.isSuccess());
    }

    @Test
    void deleteValid() throws Exception {
        Guest guest = new Guest(1, "Mel", "Jameson", "Melj@gmail.com", "(555) 2345687", "NJ");

        Result<Guest> result = service.delete(guest);

        assertTrue(result.isSuccess());
    }

    @Test
    void deleteNotFound() throws Exception {
        Guest guest = new Guest(999, "Fake", "User", "fake@gmail.com", "(123) 1234567", "NJ");

        Result<Guest> result = service.delete(guest);

        assertFalse(result.isSuccess());
    }

    @Test
    void deleteNull() throws Exception {
        Result<Guest> result = service.delete(null);

        assertFalse(result.isSuccess());
    }
}