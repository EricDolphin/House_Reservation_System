package learn.reserving.ui;

import learn.reserving.models.Guest;
import learn.reserving.models.Host;
import learn.reserving.models.Reservation;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class View {

    private final ConsoleIO io;

    public View(ConsoleIO io) {
        this.io = io;
    }

    public MenuOption selectMenuOption(MenuOption... options) {
        displayHeader("Menu");

        int min = Integer.MAX_VALUE;
        int max = Integer.MIN_VALUE;

        for (MenuOption option : options) {
            if (!option.isHidden()) {
                io.printf("%s. %s%n", option.getValue(), option.getMessage());
            }
            min = Math.min(min, option.getValue());
            max = Math.max(max, option.getValue());
        }

        String message = String.format("Select [%s-%s]: ", min, max);
        int choice = io.readInt(message, min, max);


        for (MenuOption option : options) {
            if (option.getValue() == choice) {
                return option;
            }
        }

        return null;
    }



    public Guest makeGuest(){
        displayHeader("Make a new Guest");
        Guest guest = new Guest();
        guest.setFirstName(io.readRequiredString("First Name: "));
        guest.setLastName(io.readRequiredString("Last Name: "));
        guest.setEmail(io.readRequiredString("Email [xxx@xxx.xxx]: "));
        guest.setPhone(io.readRequiredString("Phone Number [(XXX) xxxxxx]: "));
        guest.setState(io.readRequiredString("State Abbreviation: "));

        return guest;
    }

    public Host makeHost(){
        displayHeader("Make a new Guest");
        Host host = new Host();
        host.setLastName(io.readRequiredString("Last Name: "));
        host.setEmail(io.readRequiredString("Email [xxx@xxx.xxx]: "));
        host.setPhone(io.readRequiredString("Phone Number [(XXX) xxxxxx]: "));
        host.setAddress(io.readRequiredString("Address: "));
        host.setCity(io.readRequiredString("City: "));
        host.setState(io.readRequiredString("State Abbreviation: "));
        host.setPostal_code(io.readInt("Postal Code: "));
        host.setStandard_rate(io.readBigDecimal("Standard Rate: "));
        host.setWeekend_rate(io.readBigDecimal("Weekend Rate: "));

        return host;
    }

    public Guest updateGuest(Guest guest){
        guest.setFirstName(io.readRequiredString("First Name: "));
        guest.setLastName(io.readRequiredString("Last Name: "));
        guest.setEmail(io.readRequiredString("Email [xxx@xxx.xxx]: "));
        guest.setPhone(io.readRequiredString("Phone Number [(XXX) xxxxxx]: "));
        guest.setState(io.readRequiredString("State Abbreviation: "));

        return guest;
    }

    public Host updateHost(Host host){
        host.setLastName(io.readRequiredString("Last Name: "));
        host.setEmail(io.readRequiredString("Email [xxx@xxx.xxx]: "));
        host.setPhone(io.readRequiredString("Phone Number [(XXX) xxxxxx]: "));
        host.setAddress(io.readRequiredString("Address: "));
        host.setCity(io.readRequiredString("City: "));
        host.setState(io.readRequiredString("State Abbreviation: "));
        host.setPostal_code(io.readInt("Postal Code: "));
        host.setStandard_rate(io.readBigDecimal("Standard Rate: "));
        host.setWeekend_rate(io.readBigDecimal("Weekend Rate: "));

        return host;
    }

    public String getUserEmail(){
        io.println("");
        return io.readRequiredString("Guest Email: ");

    }

    public String getHostEmail(){
        return io.readRequiredString("Host Email: ");
    }

    public Reservation getResInfo(){
        Reservation reservation = new Reservation();
        displayHeader("Make a Reservation");
        reservation.setGuestEmail(io.readRequiredString("Enter your Email: "));
        reservation.setStartDate(io.readLocalDate("Start date [mm/dd/yyyy]: "));
        reservation.setEndDate(io.readLocalDate("End date [mm/dd/yyyy]: "));

        return reservation;
    }

    public int getReservationId() {

        return io.readInt("Enter Reservation ID to update: ");

    }

    public Reservation getUpdatedReservationInfo(Reservation existing) {

        Reservation updated = new Reservation();

        String startInput = io.readString(
                "New start date [mm/dd/yyyy] (leave blank to keep current: "
                        + existing.getStartDate() + "): "
        );

        String endInput = io.readString(
                "New end date [mm/dd/yyyy] (leave blank to keep current: "
                        + existing.getEndDate() + "): "
        );


        updated.setId(existing.getId());
        updated.setGuestID(existing.getGuestID());


        if (startInput == null || startInput.isBlank()) {
            updated.setStartDate(existing.getStartDate());
        } else {
            updated.setStartDate(LocalDate.parse(startInput));
        }


        if (endInput == null || endInput.isBlank()) {
            updated.setEndDate(existing.getEndDate());
        } else {
            updated.setEndDate(LocalDate.parse(endInput));
        }

        return updated;
    }

    public boolean confirmUpdate(Reservation reservation) {

        io.println("Updated Reservation Preview");
        io.println("===========================");

        io.println("Start: " + reservation.getStartDate());
        io.println("End: " + reservation.getEndDate());
        io.println("Total: " + reservation.getPrice());

        return io.readBoolean("Confirm update? [y/n]: ");
    }

    public String getGuestNamePrefix() {
        return io.readRequiredString("Guest last name starts with: ");
    }

    public String getHostNamePrefix() {
        return io.readRequiredString("Host last name starts with: ");
    }

    public Guest chooseGuest(List<Guest> guests) {
        if (guests.size() == 0) {
            io.println("No guests found");
            return null;
        }

        int index = 1;
        for (Guest guest : guests.stream().limit(25).collect(Collectors.toList())) {
            io.printf("%s: %s %s%n", index++, guest.getFirstName(), guest.getLastName());
        }
        index--;

        if (guests.size() > 25) {
            io.println("More than 25 guests found. Showing first 25. Please refine your search.");
        }
        io.println("0: Exit");
        String message = String.format("Select a guest by their index [0-%s]: ", index);

        index = io.readInt(message, 0, index);
        if (index <= 0) {
            return null;
        }
        return guests.get(index - 1);
    }

    public Host chooseHost(List<Host> hosts) {
        if (hosts.size() == 0) {
            io.println("No hosts found");
            return null;
        }

        int index = 1;
        for (Host guest : hosts.stream().limit(25).collect(Collectors.toList())) {
            io.printf("%s: %s%n", index++, guest.getLastName());
        }
        index--;

        if (hosts.size() > 25) {
            io.println("More than 25 hosts found. Showing first 25. Please refine your search.");
        }
        io.println("0: Exit");
        String message = String.format("Select a host by their index [0-%s]: ", index);

        index = io.readInt(message, 0, index);
        if (index <= 0) {
            return null;
        }
        return hosts.get(index - 1);
    }



    public String getGuestEmail() {
        return io.readRequiredString("Guest Email: ");
    }

    public int getReservationIdToDelete() {
        return io.readInt("Enter Reservation ID to delete: ");
    }

    public void displayHeader(String message) {
        io.println("");
        io.println(message);
        io.println("=".repeat(message.length()));
    }

    public void displayException(Exception ex) {
        displayHeader("A critical error occurred:");
        io.println(ex.getMessage());
    }

    public boolean confirmReservation(Reservation reservation){
        String result = io.readString(String.format(
                "Start: %s\n End: %s\n Total: %s\n Is this okay? [y/n]",
                reservation.getStartDate(),
                reservation.getEndDate(),
                reservation.getPrice()
                ));

        if (result.equalsIgnoreCase("y")) {
            return true;
        } else {
            return false;
        }
    }

    public void enterToContinue() {
        io.readString("Press [Enter] to continue.");
    }

    public boolean confirmDelete(Reservation reservation) {

        io.println("Delete this reservation?");
        io.println("=========================");

        io.println("Reservation ID: " + reservation.getId());
        io.println("Start Date: " + reservation.getStartDate());
        io.println("End Date: " + reservation.getEndDate());
        io.println("Guest ID: " + reservation.getGuestID());
        io.println("Price: " + reservation.getPrice());

        io.println("");

        return io.readBoolean("Confirm delete? [y/n]: ");
    }


    public void displayReservations(List<Reservation> reservations) {

        System.out.println("Reservations:");
        System.out.println("================");

        for (Reservation r : reservations) {
            System.out.println(
                    r.getId() + " | " +
                            r.getStartDate() + " to " +
                            r.getEndDate() + " | " +
                            r.getGuestID() + " | " +
                            r.getPrice()
            );
        }

        System.out.println();
    }

    public void displayStatus(boolean success, String message) {
        displayStatus(success, List.of(message));
    }


    public void displayStatus(boolean success, List<String> messages) {
        displayHeader(success ? "Success" : "Error");
        for (String message : messages) {
            io.println(message);
        }
    }

}

