package learn.reserving.domain;

import learn.reserving.data.GuestRepositoryDouble;
import learn.reserving.data.HostRepositoryDouble;
import learn.reserving.data.ReservationRepositoryDouble;
import learn.reserving.models.Guest;
import learn.reserving.models.Host;
import learn.reserving.models.Reservation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ReservationServiceTest {

    private ReservationService service;
    private ReservationRepositoryDouble reservationRepository;
    private GuestRepositoryDouble guestRepository;
    private HostRepositoryDouble hostRepository;

    @BeforeEach
    void setup() {
        reservationRepository = new ReservationRepositoryDouble();
        guestRepository = new GuestRepositoryDouble();
        hostRepository = new HostRepositoryDouble();

        service = new ReservationService(reservationRepository, guestRepository, hostRepository);
    }

    @Test
    void add() throws Exception {

        Host host = hostRepository.findAll().get(0);
        Guest guest = guestRepository.findAll().get(0);

        Reservation reservation = new Reservation();
        reservation.setStartDate(LocalDate.of(2027, 4, 20));
        reservation.setEndDate(LocalDate.of(2027, 4, 22));
        reservation.setPrice(new BigDecimal("300.00"));
        reservation.setGuestEmail(guest.getEmail());

        Result<Reservation> result = service.add(reservation, host.getEmail());

        assertTrue(result.isSuccess());
        assertNotNull(result.getPayload());
        assertEquals(guest.getId(), result.getPayload().getGuestID());
    }

    @Test
    void update() throws Exception {

        Host host = hostRepository.findAll().get(0);

        Reservation reservation = reservationRepository.findAll().get(0);
        reservation.setPrice(new BigDecimal("999.00"));

        Result<Reservation> result = service.update(reservation, host);

        assertTrue(result.isSuccess());
        assertEquals(new BigDecimal("999.00"), result.getPayload().getPrice());
    }

    @Test
    void delete() throws Exception {

        Host host = hostRepository.findAll().get(0);
        Reservation reservation = reservationRepository.findAll().get(0);

        Result<Reservation> result = service.delete(reservation, host);

        assertTrue(result.isSuccess());
        assertEquals(reservation, result.getPayload());
    }
}