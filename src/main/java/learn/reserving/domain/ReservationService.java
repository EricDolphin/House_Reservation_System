package learn.reserving.domain;

import learn.reserving.data.DataException;
import learn.reserving.data.GuestRepository;
import learn.reserving.data.HostRepository;
import learn.reserving.data.ReservationRepository;
import learn.reserving.models.Guest;
import learn.reserving.models.Host;
import learn.reserving.models.Reservation;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final GuestRepository guestRepository;
    private final HostRepository hostRepository;


    public ReservationService(ReservationRepository reservationRepository, GuestRepository guestRepository, HostRepository hostRepository) {
        this.reservationRepository = reservationRepository;
        this.guestRepository = guestRepository;
        this.hostRepository = hostRepository;
    }

    public Reservation findById(int reservationId, String hostId) {

        return reservationRepository.findByHost(hostId)
                .stream()
                .filter(r -> r.getId() == reservationId)
                .findFirst()
                .orElse(null);
    }


    public List<Reservation> findByHost(String email){

        Host host = hostRepository.findByHostEmail(email);

        if (host == null) {
            return new ArrayList<>();
        }

        List<Reservation> reservations =
                reservationRepository.findByHost(host.getId());

        for (Reservation r : reservations) {

            Guest guest = guestRepository.findByUserID(r.getGuestID());

            if (guest != null) {
                r.setGuestName(guest.getFirstName() + " " + guest.getLastName());
                r.setGuestEmail(guest.getEmail());
            }
        }

        return reservations;

    }


    public Result<Reservation> add(Reservation reservation, String email)throws DataException {

        Result<Reservation> result = validate(reservation, email);
        if (!result.isSuccess()) {
            return result;
        }

        Host host = hostRepository.findByHostEmail(email);

        if (host == null) {
            result.addErrorMessage("Sorry, no host with that email exists.");
            return result;
        }

        Guest guest = guestRepository.findByEmail(reservation.getGuestEmail());
        if (guest == null) {
            result.addErrorMessage("Sorry, no guest with that email exists.");
            return result;
        }

        reservation.setGuestID(guest.getId());

        result.setPayload(reservationRepository.add(reservation, host));



        return result;
    }

    public Result<Reservation> update(Reservation reservation, Host host) throws DataException {

        Result<Reservation> result = validate(reservation, host.getEmail());
        if (!result.isSuccess()) {
            return result;
        }

        boolean success = reservationRepository.update(reservation, host.getId());

        if (!success) {
            result.addErrorMessage("Reservation not found.");
            return result;
        }

        result.setPayload(reservation);
        return result;
    }

    public List<Reservation> findByHostAndGuest(String hostEmail, String guestEmail) {

        Host host = hostRepository.findByHostEmail(hostEmail);

        if (host == null) {
            return new ArrayList<>();
        }

        Guest guest = guestRepository.findByEmail(guestEmail);

        if (guest == null) {
            return new ArrayList<>();
        }

        List<Reservation> reservations =
                reservationRepository.findByHost(host.getId());

        int guestId = guest.getId();

        return reservations.stream()
                .filter(r -> r.getGuestID() == guestId)
                .collect(Collectors.toList());
    }

    public Result<Reservation> delete(Reservation reservation, Host host) throws DataException {

        Result<Reservation> result = new Result<>();

        if (reservation == null) {
            result.addErrorMessage("Reservation is required.");
            return result;
        }

        boolean success = reservationRepository.delete(reservation, host.getId());

        if (!success) {
            result.addErrorMessage("Reservation not found.");
            return result;
        }

        result.setPayload(reservation);
        return result;
    }

    public Host getHost(String email){
        return hostRepository.findByHostEmail(email);
    }

    public BigDecimal calculateTotal(Host host, LocalDate startDate, LocalDate endDate) {

        BigDecimal total = BigDecimal.ZERO;

        LocalDate current = startDate;

        while (current.isBefore(endDate)) {
            DayOfWeek day = current.getDayOfWeek();

            if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
                total = total.add(host.getWeekend_rate());
            } else {
                total = total.add(host.getStandard_rate());
            }

            current = current.plusDays(1);
        }

        return total;
    }



    private Result<Reservation> validate(Reservation reservation, String email){
        Result<Reservation> result = validateNulls(reservation);
        if(!result.isSuccess()) {
            return result;
        }

        validateFields(reservation, result);
        if(!result.isSuccess()) {
            return result;
        }

        validateOverlap(reservation, email, result);
        if(!result.isSuccess()){
            return result;
        }


        return result;
    }

    private Result<Reservation> validateNulls(Reservation reservation) {
        Result<Reservation> result = new Result<>();

        if (reservation == null) {
            result.addErrorMessage("Nothing to save.");
            return result;
        }

        if (reservation.getStartDate() == null) {
            result.addErrorMessage("Reservation start date is required.");
            return result;
        }

        if (reservation.getEndDate() == null) {
            result.addErrorMessage("Reservation end date is required");
            return result;
        }

        if (reservation.getPrice() == null) {
            result.addErrorMessage("Reservation price is required");
            return result;
        }

        return result;
    }

    private void  validateFields(Reservation reservation, Result<Reservation> result){

        if (reservation.getStartDate().isBefore(LocalDate.now())) {
            result.addErrorMessage("The start date of a reservation can not be in the past");
        }

       if (reservation.getEndDate().isBefore(LocalDate.now())) {
           result.addErrorMessage("The end date of a reservation can not be in the past");
       }

       if (reservation.getEndDate().isBefore(reservation.getStartDate())) {
           result.addErrorMessage("The end date of a reservation can not be before the start date.");
       }

    }

    private void validateOverlap(Reservation reservation, String hostEmail, Result<Reservation> result) {

        Host host = hostRepository.findByHostEmail(hostEmail);
        if (host == null) {
            return;
        }

        List<Reservation> existing = reservationRepository.findByHost(host.getId());

        for (Reservation r : existing) {

            boolean overlaps =
                    reservation.getStartDate().isBefore(r.getEndDate())
                            && reservation.getEndDate().isAfter(r.getStartDate());

            if (overlaps) {
                result.addErrorMessage(
                        "Reservation dates overlap with an existing reservation."
                );
                break;
            }
        }
    }


}
