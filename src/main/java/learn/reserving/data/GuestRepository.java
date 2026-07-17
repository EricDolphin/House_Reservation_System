package learn.reserving.data;

import learn.reserving.models.Guest;

import java.util.List;

public interface GuestRepository {
    List<Guest> findAll();

    Guest findByUserID(int id);

    Guest findByEmail(String email);

    Guest add(Guest guest) throws DataException;

    boolean update(Guest guest)throws DataException;

    boolean delete(Guest guest)throws DataException;
}
