package learn.reserving.domain;

import learn.reserving.data.HostRepositoryDouble;
import learn.reserving.models.Host;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HostServiceTest {

    HostService service;

    @BeforeEach
    void setup() {
        service = new HostService(new HostRepositoryDouble());
    }

    @Test
    void findByLastName() {
        List<Host> result = service.findByLastName("Hos");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Host", result.get(0).getLastName());
    }

    @Test
    void findByLastNameNoMatch() {
        List<Host> result = service.findByLastName("XYZ");

        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    void addValid() throws Exception {
        Host host = new Host(
                "abc123",
                "Jane",
                "Jane@gmail.com",
                "(123) 1234567",
                "123 Street",
                "City",
                "NJ",
                12345,
                new BigDecimal("100.00"),
                new BigDecimal("120.00")
        );

        Result<Host> result = service.add(host);

        assertTrue(result.isSuccess());
        assertNotNull(result.getPayload());
        assertEquals("Jane", result.getPayload().getLastName());
    }

    @Test
    void addInvalidEmail() throws Exception {
        Host host = new Host(
                "abc123",
                "Jane",
                "Jane@gmail.com",
                "(123) 1234567",
                "123 Street",
                "City",
                "NJ",
                12345,
                new BigDecimal("100.00"),
                new BigDecimal("120.00")
        );

        host.setEmail("bademail");

        Result<Host> result = service.add(host);

        assertFalse(result.isSuccess());
    }

    @Test
    void addInvalidPhone() throws Exception {
        Host host = new Host(
                "abc123",
                "Jane",
                "Jane@gmail.com",
                "1234567",
                "123 Street",
                "City",
                "NJ",
                12345,
                new BigDecimal("100.00"),
                new BigDecimal("120.00")
        );

        Result<Host> result = service.add(host);

        assertFalse(result.isSuccess());
    }

    @Test
    void addInvalidState() throws Exception {
        Host host = new Host(
                "abc123",
                "Jane",
                "Jane@gmail.com",
                "(123) 1234567",
                "123 Street",
                "City",
                "New Jersey",
                12345,
                new BigDecimal("100.00"),
                new BigDecimal("120.00")
        );

        Result<Host> result = service.add(host);

        assertFalse(result.isSuccess());
    }

    @Test
    void addInvalidRates() throws Exception {
        Host host = new Host(
                "abc123",
                "Jane",
                "Jane@gmail.com",
                "(123) 1234567",
                "123 Street",
                "City",
                "NJ",
                12345,
                new BigDecimal("0"),
                new BigDecimal("-1")
        );

        Result<Host> result = service.add(host);

        assertFalse(result.isSuccess());
    }

    @Test
    void updateValid() throws Exception {
        // existing ID from double
        Host host = new Host(
                "0e4707f4-407e-4ec9-9665-baca0aabe88c",
                "Updated",
                "Jane@gmail.com",
                "(123) 4567890",
                "12 Host Street",
                "Hostville",
                "FL",
                12345,
                new BigDecimal("250.00"),
                new BigDecimal("220.00")
        );

        Result<Host> result = service.update(host);

        assertTrue(result.isSuccess());
        assertEquals("Updated", result.getPayload().getLastName());
    }

    @Test
    void updateNotFound() throws Exception {
        Host host = new Host(
                "does-not-exist",
                "Fake",
                "User",
                "(123) 1234567",
                "123 Street",
                "City",
                "NJ",
                12345,
                new BigDecimal("100.00"),
                new BigDecimal("120.00")
        );

        Result<Host> result = service.update(host);

        assertFalse(result.isSuccess());
    }

    @Test
    void updateInvalid() throws Exception {
        Host host = new Host(
                "0e4707f4-407e-4ec9-9665-baca0aabe88c",
                "Joe",
                "",
                "bad",
                "12 Host Street",
                "Hostville",
                "F",
                12345,
                new BigDecimal("0"),
                new BigDecimal("0")
        );

        Result<Host> result = service.update(host);

        assertFalse(result.isSuccess());
    }

    @Test
    void deleteValid() throws Exception {
        Host host = HostRepositoryDouble.HOST;

        Result<Host> result = service.delete(host);

        assertTrue(result.isSuccess());
    }

    @Test
    void deleteNotFound() throws Exception {
        Host host = new Host(
                "fake-id",
                "Fake",
                "User",
                "(123) 1234567",
                "123 Street",
                "City",
                "NJ",
                12345,
                new BigDecimal("100.00"),
                new BigDecimal("120.00")
        );

        Result<Host> result = service.delete(host);

        assertFalse(result.isSuccess());
    }

    @Test
    void deleteNull() throws Exception {
        Result<Host> result = service.delete(null);

        assertFalse(result.isSuccess());
    }
}