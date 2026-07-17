package learn.reserving.data;

import learn.reserving.models.Host;
import learn.reserving.models.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReservationFileRepositoryTest {

    static final String SEED_PATH = "./data/reservations_test/reservations-seed.csv";
    static final String TEST_PATH = "./data/reservations_test/";
    static final String HOST_ID = "9d469342-ad0b-4f5a-8d28-e81e690ba29a";
    final LocalDate startDate = LocalDate.of(2020, 8,6);
    final LocalDate endDate = LocalDate.of(2020, 8,9);
    static final int NEXT_ID = 2;


    ReservationFileRepository reservationRepository = new ReservationFileRepository(TEST_PATH);

    @BeforeEach
    void setUp() throws IOException {
        Path seedPath = Paths.get(SEED_PATH);
        Path testPath = Paths.get(TEST_PATH, HOST_ID + ".csv");
        Files.copy(seedPath, testPath, StandardCopyOption.REPLACE_EXISTING);
    }


    @Test
    void findAll() {

    }

    @Test
    void findByHost() {
        assertTrue(reservationRepository.findByHost(HOST_ID).size() == NEXT_ID - 1);
    }

    @Test
    void add() throws DataException {
        Reservation expected = new Reservation();
        expected.setId(NEXT_ID);
        expected.setStartDate(startDate);
        expected.setEndDate(endDate);
        expected.setGuestID(19);
        expected.setPrice(new BigDecimal("450.00"));


        Reservation reservation = new Reservation();
        reservation.setId(NEXT_ID);
        reservation.setStartDate(startDate);
        reservation.setEndDate(endDate);
        reservation.setGuestID(19);
        reservation.setPrice(new BigDecimal("450.00"));

        Host host = new Host();
        host.setId("9d469342-ad0b-4f5a-8d28-e81e690ba29a");

        Reservation actual = reservationRepository.add(reservation, host);

        assertEquals(expected, actual);

    }

    @Test
    void update() throws DataException, IOException {
        Host host = new Host();
        host.setId(HOST_ID);

        // Step 1: create original reservation
        Reservation original = new Reservation();
        original.setId(NEXT_ID);
        original.setStartDate(startDate);
        original.setEndDate(endDate);
        original.setGuestID(20);
        original.setPrice(new BigDecimal("450.00"));

        Reservation added = reservationRepository.add(original, host);

        // Step 2: create updated version
        Reservation updated = new Reservation();
        updated.setId(added.getId());
        updated.setStartDate(startDate.plusDays(1));
        updated.setEndDate(endDate.plusDays(1));
        updated.setGuestID(20);
        updated.setPrice(new BigDecimal("999.00"));

        // Step 3: call update
        boolean result = reservationRepository.update(updated, HOST_ID);

        // Step 4: reload data
        List<Reservation> all = reservationRepository.findByHost(HOST_ID);

        // Step 5: verify
        assertTrue(result);

        assertEquals(2, all.size());
        assertEquals(updated, all.get(1));

    }

    @Test
    void delete() throws DataException {
        Host host = new Host();
        host.setId(HOST_ID);

        // Step 1: add reservation
        Reservation original = new Reservation();
        original.setStartDate(startDate);
        original.setEndDate(endDate);
        original.setGuestID(19);
        original.setPrice(new BigDecimal("450.00"));

        Reservation added = reservationRepository.add(original, host);

        // Step 2: delete it
        boolean result = reservationRepository.delete(added, HOST_ID);

        // Step 3: reload data
        List<Reservation> all = reservationRepository.findByHost(HOST_ID);

        // Step 4: verify
        assertTrue(result);

        // seed file still exists, but added reservation should be gone
        assertEquals(1, all.size());

        assertFalse(
                all.stream().anyMatch(r -> r.getId() == added.getId())
        );
    }
}