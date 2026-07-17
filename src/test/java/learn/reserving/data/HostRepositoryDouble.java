package learn.reserving.data;

import learn.reserving.models.Host;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class HostRepositoryDouble implements HostRepository{

    public final static Host HOST = new Host("0e4707f4-407e-4ec9-9665-baca0aabe88c","Host", "host@gmail.com", "(123) 4567890","12 Host Street"
                                                ,"Hostville","FL",12345,new BigDecimal("250.00"),new BigDecimal("220.00"));
    private final ArrayList<Host> hosts = new ArrayList<>();

    public HostRepositoryDouble(){hosts.add(HOST);}

    @Override
    public List<Host> findAll() {
        return new ArrayList<>(hosts);
    }

    @Override
    public Host findByHostEmail(String email) {
        return findAll().stream().filter(h -> h.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);
    }

    @Override
    public Host add(Host host) throws DataException {


        hosts.add(host);

        return host;
    }

    @Override
    public boolean update(Host host) throws DataException {
        for (int i = 0; i < hosts.size(); i++) {
            if (Objects.equals(host.getId(), hosts.get(i).getId())) {
                hosts.set(i, host);
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean delete(Host host) throws DataException {

        boolean removed = false;

        for (int i = 0; i < hosts.size(); i++) {
            if (Objects.equals(hosts.get(i).getId(), host.getId())) {
                hosts.remove(i);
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
