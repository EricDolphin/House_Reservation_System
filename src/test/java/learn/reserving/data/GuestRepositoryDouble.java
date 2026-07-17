package learn.reserving.data;

import learn.reserving.models.Guest;

import java.util.ArrayList;
import java.util.List;

public class GuestRepositoryDouble implements GuestRepository{

    public final static Guest GUEST = new Guest(1, "Mel", "Jameson", "Melj@gmail.com", "(555) 2345687", "NJ");
    private final ArrayList<Guest> guests = new ArrayList<>();

    public GuestRepositoryDouble(){guests.add(GUEST);}

    @Override
    public List<Guest> findAll() {
        return new ArrayList<>(guests);
    }

    @Override
    public Guest findByUserID(int id) {
        return findAll().stream()
                .filter(i -> i.getId() == id)
                .findFirst()
                .orElse(null);
    }

    @Override
    public Guest findByEmail(String email) {
        return findAll().stream()
                .filter(g -> g.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);
    }

    @Override
    public Guest add(Guest guest) throws DataException {

        int nextId = guests.stream()
                .mapToInt(Guest::getId)
                .max()
                .orElse(0) + 1;

        guest.setId(nextId);

        guests.add(guest);

        return guest;
    }

    @Override
    public boolean update(Guest guest) throws DataException {
        for (int i = 0; i < guests.size(); i++) {
            if (guest.getId() == guests.get(i).getId()) {
                guests.set(i, guest);
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean delete(Guest guest) throws DataException {

        boolean removed = false;

        for (int i = 0; i < guests.size(); i++) {
            if (guests.get(i).getId() == guest.getId()) {
                guests.remove(i);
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
