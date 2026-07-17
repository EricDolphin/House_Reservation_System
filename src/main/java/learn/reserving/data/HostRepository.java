package learn.reserving.data;

import learn.reserving.models.Host;

import java.util.List;

public interface HostRepository {
    List<Host> findAll();

    Host findByHostEmail(String email);


    Host add(Host host) throws DataException;

    boolean update(Host host) throws DataException;

    boolean delete(Host host) throws DataException;
}
