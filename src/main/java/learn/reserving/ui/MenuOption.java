package learn.reserving.ui;

public enum MenuOption {

    EXIT(0, "Exit", false),
    VIEW_BY_HOST(1, "View Reservations by Host", false),
    MAKE(2, "Make a Reservation", false),
    UPDATE(3, "Update an existing Reservation", false),
    DELETE(4, "Cancel an existing Reservation", false),
    MANAGE_GUESTS(5, "Manage Guests", false),
    MANAGE_HOSTS(6,"Manage Hosts", false),
    ADD(1,"Create a new one", false),
    MODIFY(2,"Modify information", false),
    REMOVE(3,"Remove from system", false);



    private int value;
    private String message;
    private boolean hidden;

    private MenuOption(int value, String message, boolean hidden) {
        this.value = value;
        this.message = message;
        this.hidden = hidden;
    }

    public static MenuOption fromValue(int value) {
        for (MenuOption option : MenuOption.values()) {
            if (option.getValue() == value) {
                return option;
            }
        }
        return EXIT;
    }

    public int getValue() {
        return value;
    }

    public String getMessage() {
        return message;
    }

    public boolean isHidden() {
        return hidden;
    }
}
