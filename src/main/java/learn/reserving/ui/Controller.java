package learn.reserving.ui;

import learn.reserving.data.DataException;
import learn.reserving.data.GuestRepository;
import learn.reserving.domain.GuestService;
import learn.reserving.domain.HostService;
import learn.reserving.domain.ReservationService;
import learn.reserving.domain.Result;
import learn.reserving.models.Guest;
import learn.reserving.models.Host;
import learn.reserving.models.Reservation;
import learn.reserving.ui.MenuOption;

import java.math.BigDecimal;
import java.util.List;

public class Controller {

    private final ReservationService reservationService;
    private final GuestService guestService;
    private final HostService hostService;
    private final View view;

    public Controller(ReservationService reservationService, GuestService guestService, HostService hostService, View view) {
        this.reservationService = reservationService;
        this.guestService = guestService;
        this.hostService = hostService;
        this.view = view;
    }

    public void run() {
        view.displayHeader("Welcome to the Reservation maker!");
        try {
            runAppLoop();
        } catch (DataException ex) {
            view.displayException(ex);
        }
        view.displayHeader("Goodbye.");
    }


    //MAKE APPLOOP


    private void runAppLoop() throws DataException {
        MenuOption option;
        do {
            option = view.selectMenuOption(
                    MenuOption.EXIT,
                    MenuOption.VIEW_BY_HOST,
                    MenuOption.MAKE,
                    MenuOption.UPDATE,
                    MenuOption.DELETE,
                    MenuOption.MANAGE_GUESTS,
                    MenuOption.MANAGE_HOSTS
            );

            switch (option) {
                case VIEW_BY_HOST:
                    viewHost();
                    break;
                case MAKE:
                    makeReservation();
                    break;
                case UPDATE:
                    updateReservation();
                    break;
                case DELETE:
                    deleteReservation();
                    break;
                case MANAGE_GUESTS:
                    manageEntitiesLoop(ManageType.GUEST);
                    break;
                case MANAGE_HOSTS:
                    manageEntitiesLoop(ManageType.HOST);
                    break;
            }

        } while (option != MenuOption.EXIT);
    }

    private void manageEntitiesLoop(ManageType type) throws DataException {
        MenuOption option;
        do {
            option = view.selectMenuOption(
                    MenuOption.ADD,
                    MenuOption.MODIFY,
                    MenuOption.REMOVE,
                    MenuOption.EXIT
            );

            switch (option) {
                case ADD:
                    if (type == ManageType.GUEST) {
                        addGuest();
                    } else {
                        addHost();
                    }
                    break;

                case MODIFY:
                    if (type == ManageType.GUEST) {
                        updateGuest();
                    } else {
                        updateHost();
                    }
                    break;

                case REMOVE:
                    if (type == ManageType.GUEST) {
                        deleteGuest();
                    } else {
                        deleteHost();
                    }
                    break;
            }

        } while (option != MenuOption.EXIT);
    }

    private void addGuest() throws DataException {
        Guest guest = view.makeGuest();
        Result<Guest> result = guestService.add(guest);
        if(!result.isSuccess()){
            view.displayStatus(false, result.getErrorMessages());
        } else {
            String successMessage = String.format("Guest %s created.", result.getPayload().getId());
            view.displayStatus(true, successMessage);
        }

    }

    private Guest getGuest() {
        String lastNamePrefix = view.getGuestNamePrefix();
        List<Guest> guests = guestService.findByLastName(lastNamePrefix);
        return view.chooseGuest(guests);
    }

    private void addHost() throws DataException {
        Host host = view.makeHost();
        Result<Host> result = hostService.add(host);
        if(!result.isSuccess()){
            view.displayStatus(false, result.getErrorMessages());
        } else {
            String successMessage = String.format("Host %s created.", result.getPayload().getId());
            view.displayStatus(true, successMessage);
        }
    }

    private void updateGuest() throws DataException {
        view.displayHeader("Update Guest");
        Guest guest = getGuest();
        guest = view.updateGuest(guest);
        Result<Guest> result = guestService.update(guest);
        if(!result.isSuccess()){
            view.displayStatus(false, result.getErrorMessages());
        } else {
            String successMessage = String.format("Guest %s updated.", result.getPayload().getId());
            view.displayStatus(true, successMessage);
        }
    }

    private void updateHost() throws DataException {
        view.displayHeader("Update Host");
        Host host = getHost();
        host = view.updateHost(host);
        Result<Host> result = hostService.update(host);
        if(!result.isSuccess()){
            view.displayStatus(false, result.getErrorMessages());
        } else {
            String successMessage = String.format("Host %s updated.", result.getPayload().getId());
            view.displayStatus(true, successMessage);
        }
    }

    private Host getHost() {
        String lastNamePrefix = view.getHostNamePrefix();
        List<Host> hosts = hostService.findByLastName(lastNamePrefix);
        return view.chooseHost(hosts);
    }

    private void deleteGuest() throws DataException {
        view.displayHeader("Delete Guest");
        Guest guest = getGuest();
        Result<Guest> result = guestService.delete(guest);
        if(!result.isSuccess()){
            view.displayStatus(false, result.getErrorMessages());
        } else {
            String successMessage = String.format("Guest %s deleted.", result.getPayload().getId());
            view.displayStatus(true, successMessage);
        }
    }

    private void deleteHost() throws DataException {
        view.displayHeader("Delete Host");
        Host host = getHost();
        Result<Host> result = hostService.delete(host);
        if(!result.isSuccess()){
            view.displayStatus(false, result.getErrorMessages());
        } else {
            String successMessage = String.format("Host %s deleted.", result.getPayload().getId());
            view.displayStatus(true, successMessage);
        }
    }


    private void deleteReservation() throws DataException {

        view.displayHeader("Delete Reservation");

        String hostEmail = view.getHostEmail();
        Host host = reservationService.getHost(hostEmail);

        if (host == null) {
            view.displayHeader("Host not found.");
            view.enterToContinue();
            return;
        }

        String guestEmail = view.getGuestEmail();

        List<Reservation> reservations =
                reservationService.findByHostAndGuest(hostEmail, guestEmail);

        if (reservations.isEmpty()) {
            view.displayHeader("No reservations found for that guest.");
            view.enterToContinue();
            return;
        }

        view.displayReservations(reservations);

        int reservationId = view.getReservationIdToDelete();

        Reservation toDelete = reservations.stream()
                .filter(r -> r.getId() == reservationId)
                .findFirst()
                .orElse(null);

        if (toDelete == null) {
            view.displayHeader("Reservation not found.");
            view.enterToContinue();
            return;
        }

        boolean confirm = view.confirmDelete(toDelete);

        if (confirm) {

            Result<Reservation> result =
                    reservationService.delete(toDelete, host);

            if (result.isSuccess()) {
                view.displayHeader("Reservation deleted successfully!");
            } else {
                for (String error : result.getErrorMessages()) {
                    view.displayException(new Exception(error));
                }
            }

        } else {
            view.displayHeader("Delete cancelled.");
        }

        view.enterToContinue();
    }

    private void updateReservation() throws DataException {

        view.displayHeader("Update Reservation");

        String hostEmail = view.getHostEmail();
        Host host = reservationService.getHost(hostEmail);

        if (host == null) {
            view.displayHeader("Sorry, no host with that email exists.");
            view.enterToContinue();
            return;
        }


        String guestEmail = view.getGuestEmail();

        List<Reservation> reservations =
                reservationService.findByHostAndGuest(hostEmail, guestEmail);

        if (reservations.isEmpty()) {
            view.displayHeader("No reservations found for that guest.");
            view.enterToContinue();
            return;
        }

        view.displayReservations(reservations);

        int reservationId = view.getReservationId();

        Reservation existing = reservations.stream()
                .filter(r -> r.getId() == reservationId)
                .findFirst()
                .orElse(null);

        if (existing == null){
            view.displayHeader("Reservation not found.");
            view.enterToContinue();
            return;
        }


        Reservation updatedReservation = view.getUpdatedReservationInfo(existing);
        updatedReservation.setId(reservationId);


        updatedReservation.setGuestID(
                reservations.stream()
                        .filter(r -> r.getId() == reservationId)
                        .findFirst()
                        .map(Reservation::getGuestID)
                        .orElse(0)
        );

        BigDecimal total = reservationService.calculateTotal(
                host,
                updatedReservation.getStartDate(),
                updatedReservation.getEndDate()
        );

        updatedReservation.setPrice(total);

        boolean confirmation = view.confirmUpdate(updatedReservation);

        if (confirmation) {

            Result<Reservation> result =
                    reservationService.update(updatedReservation, host);

            if (result.isSuccess()) {
                view.displayHeader("Reservation successfully updated!");
            } else {
                for (String error : result.getErrorMessages()) {
                    view.displayException(new Exception(error));
                }
            }

        } else {
            view.displayHeader("Update cancelled.");
        }

        view.enterToContinue();
    }

    private void makeReservation() throws DataException {

        view.displayHeader("Make reservation");

        String hostEmail = view.getHostEmail();

        List<Reservation> existing = reservationService.findByHost(hostEmail);
        if (!existing.isEmpty()) {
            view.displayHeader("Existing Reservations");
            view.displayReservations(existing);
        }

        Reservation reservation = view.getResInfo();


        BigDecimal total = reservationService.calculateTotal(
                reservationService.getHost(hostEmail),
                reservation.getStartDate(),
                reservation.getEndDate());

        reservation.setPrice(total);

        boolean confirmation = view.confirmReservation(reservation);

        if (confirmation) {

            Result<Reservation> result = reservationService.add(reservation, hostEmail);

            if (result.isSuccess()) {
                view.displayHeader("Thank you for your confirmation!");
            } else {
                for(String error : result.getErrorMessages())
                    view.displayException(new Exception(error));
            }

        } else {
            view.displayHeader("We hope you choose a different reservation with us.");
        }

        view.enterToContinue();
    }

    private void viewHost() {
        view.displayHeader("View reservations by host");
        String hostEmail = view.getHostEmail();

        List<Reservation> reservations = reservationService.findByHost(hostEmail);
        view.displayReservations(reservations);


    }

}
