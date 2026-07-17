package learn.reserving.data;


import learn.reserving.models.Guest;
import learn.reserving.models.Host;

import java.io.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class HostFileRepository implements HostRepository {

    private static final String HEADER = "id,last_name,email,phone,address,city,state,postal_code,standard_rate,weekend_rate";
    private final String filePath;


    public HostFileRepository(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public List<Host> findAll(){

        ArrayList<Host> result = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))){

            reader.readLine();

            for (String line = reader.readLine(); line != null; line = reader.readLine()){

                String[] fields = line.split(",", -1);
                if (fields.length == 10) {
                    result.add(deserialize(fields));
                }
            }

        }catch (IOException ex) {
            //
        }

        return result;
    }

    @Override
    public Host findByHostEmail(String email){
        return findAll().stream().filter(h -> h.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);
    }

    @Override
    public Host add(Host host) throws DataException{

        if (host == null) {
            return null;
        }

        host.setId(java.util.UUID.randomUUID().toString());

        List<Host> all = findAll();

        all.add(host);
        writeAll(all);

        return host;
        }


    @Override
    public boolean update(Host host) throws DataException {
        if (host == null) {
            return false;
        }

        List<Host> all = findAll();
        for (int i = 0; i < all.size(); i++) {
            if (Objects.equals(host.getId(), all.get(i).getId())) {
                all.set(i, host);
                writeAll(all);
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean delete(Host host) throws DataException {
        if (host == null) {
            return false;
        }

        List<Host> all = findAll();

        boolean removed = false;

        for (int i = 0; i < all.size(); i++) {
            if (Objects.equals(all.get(i).getId(), host.getId())) {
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




    //id,last_name,email,phone,address,city,state,postal_code,standard_rate,weekend_rate
    private Host deserialize(String[] fields) {
        Host result = new Host();
        result.setId(fields[0]);
        result.setLastName(fields[1]);
        result.setEmail(fields[2]);
        result.setPhone(fields[3]);
        result.setAddress(fields[4]);
        result.setCity(fields[5]);
        result.setState(fields[6]);
        result.setPostal_code(Integer.parseInt(fields[7]));
        result.setStandard_rate(new BigDecimal(fields[8]));
        result.setWeekend_rate(new BigDecimal(fields[9]));
        return result;
    }

    private String serialize(Host host){
        return String.format("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s",
                host.getId(),
                host.getLastName(),
                host.getEmail(),
                host.getPhone(),
                host.getAddress(),
                host.getCity(),
                host.getState(),
                host.getPostal_code(),
                host.getStandard_rate(),
                host.getWeekend_rate());

    }

    protected void writeAll(List<Host> hosts) throws DataException {
        try (PrintWriter writer = new PrintWriter(filePath)) {

            writer.println(HEADER);

            if (hosts == null) {
                return;
            }

            for (Host host: hosts) {
                writer.println(serialize(host));
            }

        } catch (FileNotFoundException ex) {
            throw new DataException(ex);
        }
    }

}

