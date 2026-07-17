package learn.reserving.data;

import learn.reserving.models.Host;
import learn.reserving.models.Reservation;

import java.io.*;
import java.math.BigDecimal;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReservationFileRepository implements ReservationRepository {

    private final String directory;
    private static final String HEADER = "id,start_date,end_date,guest_id,total";


    public ReservationFileRepository(String directory) {
        this.directory = directory;
    }

    private String getDirectory(String id){
        return Paths.get(directory, id + ".csv").toString();
    }


    @Override
    public List<Reservation> findAll(){
        return null;
    }

    @Override
    public List<Reservation> findByHost(String id){
        ArrayList<Reservation> result = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(getDirectory(id)))) {

            reader.readLine();

            for(String line = reader.readLine(); line != null; line = reader.readLine()){

                String[] fields = line.split(",",-1);
                if(fields.length == 5){
                    Reservation r = (deserialize(fields));
                    r.setHostID(id);
                    result.add(r);
                }
            }

        } catch (IOException ex) {
            //
        }


        return result;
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
        writeAll(all, host.getId());


        return reservation;


    }

    @Override
    public boolean update(Reservation reservation, String hostID) throws DataException {

        if (reservation == null) {
            return false;
        }

        List<Reservation> all = findByHost(hostID);

        for (Reservation existing : all) {
            if (existing.getId() == reservation.getId()) {

                existing.setStartDate(reservation.getStartDate());
                existing.setEndDate(reservation.getEndDate());
                existing.setGuestID(reservation.getGuestID());
                existing.setPrice(reservation.getPrice());

                writeAll(all, hostID);
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean delete(Reservation reservation, String hostId) throws DataException {

        if (reservation == null) {
            return false;
        }

        List<Reservation> all = findByHost(hostId);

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

        writeAll(all, hostId);
        return true;
    }





    private String serialize(Reservation reservation) {
        return String.format("%s,%s,%s,%s,%s",
                reservation.getId(),
                reservation.getStartDate(),
                reservation.getEndDate(),
                reservation.getGuestID(),
                reservation.getPrice());
    }

    private Reservation deserialize(String[] fields) {
        Reservation result = new Reservation();

        result.setId(Integer.parseInt(fields[0]));
        result.setStartDate(LocalDate.parse(fields[1]));
        result.setEndDate(LocalDate.parse(fields[2]));

        result.setGuestID(Integer.parseInt(fields[3]));

        result.setPrice(new BigDecimal(fields[4]));

        return result;
    }

    public void writeAll(List<Reservation> reservations, String id) throws DataException {

        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter(getDirectory(id), false))) {



            writer.write(HEADER);
            writer.newLine();

            for (Reservation r : reservations) {

                writer.write(serialize(r));
                writer.newLine();
            }

        } catch (IOException e) {
            throw new DataException(e.getMessage());
        }
    }

}
