package learn.reserving.models;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public class Reservation {

    private int id;
    private int guestID;
    private String HostID;
    private String guestName;
    private String guestEmail;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal price;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getGuestID() {
        return guestID;
    }

    public void setGuestID(int guestID) {
        this.guestID = guestID;
    }

    public String getHostID() {
        return HostID;
    }

    public void setHostID(String hostID) {
        HostID = hostID;
    }

    public String getGuestName() {
        return guestName;
    }

    public void setGuestName(String guestName) {
        this.guestName = guestName;
    }

    public String getGuestEmail() {
        return guestEmail;
    }

    public void setGuestEmail(String guestEmail) {
        this.guestEmail = guestEmail;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Reservation that = (Reservation) o;

        return id == that.id &&
                guestID == that.guestID &&
                Objects.equals(startDate, that.startDate) &&
                Objects.equals(endDate, that.endDate) &&
                price.compareTo(that.price) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, guestID, startDate, endDate, price);
    }

    @Override
    public String toString() {
        return String.format("Reservation %d: %s to %s | Guest ID: %d | Total: $%.2f",
                id,
                startDate,
                endDate,
                guestID,
                price);
    }
}
