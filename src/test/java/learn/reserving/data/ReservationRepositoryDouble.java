package learn.reserving.data;

import learn.reserving.models.Host;
import learn.reserving.models.Reservation;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ReservationRepositoryDouble implements ReservationRepository{

    final LocalDate start = LocalDate.of(2027,4,12);
    final LocalDate end = LocalDate.of(2027,4,19);

    private final ArrayList<Reservation> reservations = new ArrayList<>();

    public ReservationRepositoryDouble(){
        Reservation reservation = new Reservation();
        reservation.setId(1);
        reservation.setStartDate(start);
        reservation.setEndDate(end);
        reservation.setGuestID(GuestRepositoryDouble.GUEST.getId());
        reservation.setHostID(HostRepositoryDouble.HOST.getId());
        reservation.setPrice(new BigDecimal("450.00"));
        reservations.add(reservation);
    }

    @Override
    public List<Reservation> findAll() {
        return reservations;
    }

    @Override
    public List<Reservation> findByHost(String id) {
        return reservations.stream()
                .filter(r -> r.getHostID().equals(id))
                .collect(Collectors.toList());
    }

    @Override
    public Reservation add(Reservation reservation, Host host) throws DataException {
        List<Reservation> all = findByHost(host.getId());

        int nextId = all.stream()
                .mapToInt(Reservation::getId)
                .max()
                .orElse(0) + 1;

        reservation.setId(nextId);

        all.add(reservation);


        return reservation;
    }

    @Override
    public boolean update(Reservation reservation, String id) throws DataException {
        List<Reservation> all = findByHost(id);

        for (Reservation existing : all) {
            if (existing.getId() == reservation.getId()) {

                existing.setStartDate(reservation.getStartDate());
                existing.setEndDate(reservation.getEndDate());
                existing.setGuestID(reservation.getGuestID());
                existing.setPrice(reservation.getPrice());

                return true;
            }
        }

        return false;
    }

    @Override
    public boolean delete(Reservation reservation, String id) throws DataException {
        List<Reservation> all = findByHost(id);

        boolean removed = false;

        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId() == reservation.getId()) {
                all.remove(i);
                removed = true;
                break;
            }
        }

        if (!removed) {
            return false;
        }

        return true;
    }
}
