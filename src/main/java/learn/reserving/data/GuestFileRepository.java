package learn.reserving.data;

import learn.reserving.models.Guest;
import learn.reserving.models.Reservation;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class GuestFileRepository implements GuestRepository {

    private final String filePath;


    private static final String HEADER = "guest_id,first_name,last_name,email,phone,state";
    public GuestFileRepository(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public List<Guest> findAll(){

        ArrayList<Guest> result = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))){

            reader.readLine();

            for (String line = reader.readLine(); line != null; line = reader.readLine()){

                String[] fields = line.split(",", -1);
                if (fields.length == 6) {
                    result.add(deserialize(fields));
                }
            }

        }catch (IOException ex) {

        }

        return result;
    }

    @Override
    public Guest findByUserID(int id){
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
    public Guest add(Guest guest) throws DataException{
        if (guest == null) {
            return null;
        }

        List<Guest> all = findAll();

        int nextId = all.stream()
                .mapToInt(Guest::getId)
                .max()
                .orElse(0) + 1;

        guest.setId(nextId);

        all.add(guest);
        writeAll(all);

        return guest;
    }


    @Override
    public boolean update(Guest guest) throws DataException{

        if (guest == null) {
            return false;
        }

        List<Guest> all = findAll();
        for (int i = 0; i < all.size(); i++) {
            if (guest.getId() == all.get(i).getId()) {
                all.set(i, guest);
                writeAll(all);
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean delete(Guest guest) throws DataException{
        if (guest == null) {
            return false;
        }

        List<Guest> all = findAll();

        boolean removed = false;

        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId() == guest.getId()) {
                all.remove(i);
                removed = true;
                break;
            }
        }

        if (!removed) {
            return false;
        }

        writeAll(all);
        return true;
    }

    private String serialize(Guest guest) {
        return String.format("%s,%s,%s,%s,%s,%s",
                guest.getId(),
                guest.getFirstName(),
                guest.getLastName(),
                guest.getEmail(),
                guest.getPhone(),
                guest.getState());
    }

    private Guest deserialize(String[] fields) {
        Guest result = new Guest();
        result.setId(Integer.parseInt(fields[0]));
        result.setFirstName(fields[1]);
        result.setLastName(fields[2]);
        result.setEmail(fields[3]);
        result.setPhone(fields[4]);
        result.setState(fields[5]);
        return result;
    }

    protected void writeAll(List<Guest> guests) throws DataException {
        try (PrintWriter writer = new PrintWriter(filePath)) {

            writer.println(HEADER);

            if (guests == null) {
                return;
            }

            for (Guest guest: guests) {
                writer.println(serialize(guest));
            }

        } catch (FileNotFoundException ex) {
            throw new DataException(ex);
        }
    }


}
