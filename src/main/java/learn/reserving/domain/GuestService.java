package learn.reserving.domain;

import learn.reserving.data.DataException;
import learn.reserving.data.GuestRepository;
import learn.reserving.models.Guest;
import learn.reserving.models.Host;
import learn.reserving.models.Reservation;

import java.util.List;
import java.util.stream.Collectors;

public class GuestService {

    private final GuestRepository guestRepository;

    public GuestService(GuestRepository guestRepository){
        this.guestRepository = guestRepository;
    }

    public List<Guest> findByLastName(String prefix) {
        return guestRepository.findAll().stream()
                .filter(i -> i.getLastName().startsWith(prefix))
                .collect(Collectors.toList());
    }

    public Result<Guest> add (Guest guest) throws DataException{

        Result<Guest> result = new Result<>();


        if (guest == null){
            result.addErrorMessage("Guest must not be null.");
            return result;
        }

        guest.setFirstName(removeComma(guest.getFirstName()));
        guest.setLastName(removeComma(guest.getLastName()));
        guest.setPhone(removeComma(guest.getPhone()));
        guest.setEmail(removeComma(guest.getEmail()));
        guest.setState(removeComma(guest.getState()));

        if (guest.getFirstName() == null || guest.getFirstName().isBlank()){
            result.addErrorMessage("Guest needs a First Name.");
            return result;
        }

        if (guest.getLastName() == null || guest.getLastName().isBlank()){
            result.addErrorMessage("Guest needs a Last Name.");
            return result;
        }

        if (guest.getEmail() == null || guest.getEmail().isBlank()){
            result.addErrorMessage("Guest needs an Email.");
            return result;
        }else if (!guest.getEmail().matches(".+@.+\\..+")){
            result.addErrorMessage("Email must be a valid Email. (must include '@' and '.xxx') ");
            return result;
        }

        Guest existing = guestRepository.findByEmail(guest.getEmail());
        if (existing != null) {
            result.addErrorMessage("Email must be unique.");
            return result;
        }

        if (guest.getPhone() == null || guest.getPhone().isBlank()){
            result.addErrorMessage("Guest needs a phone number.");
            return result;
        } else if (!guest.getPhone().matches("\\(\\d{3}\\) \\d{7}")){
            result.addErrorMessage("Please use the format '(XXX) xxxxxxx'.");
            return result;
        }

        if (guest.getState() == null || guest.getState().isBlank()){
            result.addErrorMessage("Guest needs a state.");
            return result;
        } else if (!(guest.getState().length() == 2)) {
            result.addErrorMessage("Please use the abbreviated version of the state name.");
            return result;
        }

        if (!result.isSuccess()){
            return result;
        }

        result.setPayload(guestRepository.add(guest));

        return result;

    }

    public Result<Guest> update (Guest guest) throws DataException{

        Result<Guest> result = new Result<>();


        if (guest == null){
            result.addErrorMessage("Guest must not be null.");
            return result;
        }

        guest.setFirstName(removeComma(guest.getFirstName()));
        guest.setLastName(removeComma(guest.getLastName()));
        guest.setPhone(removeComma(guest.getPhone()));
        guest.setEmail(removeComma(guest.getEmail()));
        guest.setState(removeComma(guest.getState()));

        if (guest.getFirstName() == null || guest.getFirstName().isBlank()){
            result.addErrorMessage("Guest needs a First Name.");
            return result;
        }

        if (guest.getLastName() == null || guest.getLastName().isBlank()){
            result.addErrorMessage("Guest needs a Last Name.");
            return result;
        }

        if (guest.getEmail() == null || guest.getEmail().isBlank()){
            result.addErrorMessage("Guest needs an Email.");
            return result;
        }else if (!guest.getEmail().matches(".+@.+\\..+")){
            result.addErrorMessage("Email must be a valid Email. (must include '@' and '.xxx') ");
            return result;
        }

        Guest existing = guestRepository.findByEmail(guest.getEmail());

        if (existing != null && existing.getId() != guest.getId()) {
            result.addErrorMessage("Email must be unique.");
            return result;
        }

        if (guest.getPhone() == null || guest.getPhone().isBlank()){
            result.addErrorMessage("Guest needs a phone number.");
            return result;
        } else if (!guest.getPhone().matches("\\(\\d{3}\\) \\d{7}")){
            result.addErrorMessage("Please use the format '(XXX) xxxxxxx'.");
            return result;
        }

        if (guest.getState() == null || guest.getState().isBlank()){
            result.addErrorMessage("Guest needs a state.");
            return result;
        } else if (!(guest.getState().length() == 2)) {
            result.addErrorMessage("Please use the abbreviated version of the state name.");
            return result;
        }

        if (!result.isSuccess()){
            return result;
        }

        boolean success = guestRepository.update(guest);

        if (!success) {
            result.addErrorMessage("Guest not found.");
            return result;
        }

        result.setPayload(guest);
        return result;

    }

    public Result<Guest> delete(Guest guest) throws DataException {

        Result<Guest> result = new Result<>();

        if (guest == null) {
            result.addErrorMessage("Guest is required.");
            return result;
        }

        boolean success = guestRepository.delete(guest);

        if (!success) {
            result.addErrorMessage("Guest not found.");
            return result;
        }

        result.setPayload(guest);
        return result;
    }


    private String removeComma(String value) {
        if (value.contains(",")){
            value = value.replace(",","");
        }
        return value;
    }

}
