package learn.reserving.domain;

import learn.reserving.data.DataException;
import learn.reserving.data.HostRepository;
import learn.reserving.models.Guest;
import learn.reserving.models.Host;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

public class HostService {

    private final HostRepository hostRepository;

    public HostService(HostRepository hostRepository){
        this.hostRepository = hostRepository;
    }

    public List<Host> findByLastName(String prefix) {
        return hostRepository.findAll().stream()
                .filter(i -> i.getLastName().startsWith(prefix))
                .collect(Collectors.toList());
    }

    public Result<Host> add (Host host) throws DataException {

        Result<Host> result = new Result<>();


        if (host == null){
            result.addErrorMessage("Host must not be null.");
            return result;
        }

        host.setLastName(removeComma(host.getLastName()));
        host.setPhone(removeComma(host.getPhone()));
        host.setEmail(removeComma(host.getEmail()));
        host.setCity(removeComma(host.getCity()));
        host.setAddress(removeComma(host.getAddress()));
        host.setState(removeComma(host.getState()));



        if (host.getLastName() == null || host.getLastName().isBlank()){
            result.addErrorMessage("Host needs a Last Name.");
            return result;
        }

        if (host.getEmail() == null || host.getEmail().isBlank()){
            result.addErrorMessage("Host needs an Email.");
            return result;
        }else if (!host.getEmail().matches(".+@.+\\..+")){
            result.addErrorMessage("Email must be a valid Email. (must include '@' and '.xxx') ");
            return result;
        }

        Host existing = hostRepository.findByHostEmail(host.getEmail());

        if (existing != null && existing.getId() != host.getId()) {
            result.addErrorMessage("Email must be unique.");
            return result;
        }

        if (host.getPhone() == null || host.getPhone().isBlank()){
            result.addErrorMessage("Host needs a phone number.");
            return result;
        } else if (!host.getPhone().matches("\\(\\d{3}\\) \\d{7}")){
            result.addErrorMessage("Please use the format '(XXX) xxxxxxx'.");
            return result;
        }

        if (host.getState() == null || host.getState().isBlank()){
            result.addErrorMessage("Host needs a state.");
            return result;
        } else if (!(host.getState().length() == 2)) {
            result.addErrorMessage("Please use the abbreviated version of the state name.");
            return result;
        }

        if (host.getStandard_rate().compareTo(BigDecimal.ZERO) < 1){
            result.addErrorMessage("Standard Rate must be greater than 0");
            return result;
        }

        if (host.getWeekend_rate().compareTo(BigDecimal.ZERO) < 1){
            result.addErrorMessage("Weekend Rate must be greater than 0");
            return result;
        }

        if (!result.isSuccess()){
            return result;
        }

        result.setPayload(hostRepository.add(host));

        return result;

    }

    public Result<Host> update(Host host) throws DataException{
        Result<Host> result = new Result<>();


        if (host == null){
            result.addErrorMessage("Host must not be null.");
            return result;
        }

        host.setLastName(removeComma(host.getLastName()));
        host.setPhone(removeComma(host.getPhone()));
        host.setEmail(removeComma(host.getEmail()));
        host.setCity(removeComma(host.getCity()));
        host.setAddress(removeComma(host.getAddress()));
        host.setState(removeComma(host.getState()));



        if (host.getLastName() == null || host.getLastName().isBlank()){
            result.addErrorMessage("Host needs a Last Name.");
            return result;
        }

        if (host.getEmail() == null || host.getEmail().isBlank()){
            result.addErrorMessage("Host needs an Email.");
            return result;
        }else if (!host.getEmail().matches(".+@.+\\..+")){
            result.addErrorMessage("Email must be a valid Email. (must include '@' and '.xxx') ");
            return result;
        }

        if (host.getPhone() == null || host.getPhone().isBlank()){
            result.addErrorMessage("Host needs a phone number.");
            return result;
        } else if (!host.getPhone().matches("\\(\\d{3}\\) \\d{7}")){
            result.addErrorMessage("Please use the format '(XXX) xxxxxxx'.");
            return result;
        }

        if (host.getState() == null || host.getState().isBlank()){
            result.addErrorMessage("Host needs a state.");
            return result;
        } else if (!(host.getState().length() == 2)) {
            result.addErrorMessage("Please use the abbreviated version of the state name.");
            return result;
        }

        if (host.getStandard_rate().compareTo(BigDecimal.ZERO) < 1){
            result.addErrorMessage("Standard Rate must be greater than 0");
            return result;
        }

        if (host.getWeekend_rate().compareTo(BigDecimal.ZERO) < 1){
            result.addErrorMessage("Weekend Rate must be greater than 0");
            return result;
        }

        if (!result.isSuccess()){
            return result;
        }

        boolean success = hostRepository.update(host);

        if (!success) {
            result.addErrorMessage("Host not found.");
            return result;
        }

        result.setPayload(host);
        return result;
    }

    public Result<Host> delete(Host host) throws DataException {

        Result<Host> result = new Result<>();

        if (host == null) {
            result.addErrorMessage("Host is required.");
            return result;
        }

        boolean success = hostRepository.delete(host);

        if (!success) {
            result.addErrorMessage("Host not found.");
            return result;
        }

        result.setPayload(host);
        return result;
    }

    private String removeComma(String value) {
        if (value.contains(",")){
            value = value.replace(",","");
        }
        return value;
    }


}
