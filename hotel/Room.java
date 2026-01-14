package hotel;

public abstract class Room {
    private int roomNumber;
    private String type;      
    private boolean available;
    private String guestName;

    public Room(int roomNumber, String type) {
        this.roomNumber = roomNumber;
        this.type = type;
        this.available = true;   
        this.guestName = "";
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public String getType() {
        return type;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getGuestName() {
        return guestName;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void setGuestName(String guestName) {
        if (guestName == null) guestName = "";
        this.guestName = guestName;
    }

    @Override
    public String toString() {
        return "Room " + roomNumber +
                " (" + type + "), available=" + available +
                ", guest='" + guestName + "'";
    }
}