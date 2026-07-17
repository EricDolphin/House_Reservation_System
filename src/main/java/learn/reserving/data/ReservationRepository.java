package learn.reserving.data;

import learn.reserving.models.Host;
import learn.reserving.models.Reservation;

import java.util.List;

public interface ReservationRepository {
    List<Reservation> findAll();

    List<Reservation> findByHost(String id);


    Reservation add(Reservation reservation, Host host) throws DataException;

    boolean update(Reservation reservation, String id) throws DataException;

    boolean delete(Reservation reservation, String id) throws DataException;

}
