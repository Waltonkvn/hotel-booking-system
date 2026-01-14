package hotel;

import java.io.*;
import java.util.ArrayList;

public class RoomManager {

    private ArrayList<Room> rooms = new ArrayList<>();

    public void addRoom(Room room) {
      
        for (Room r : rooms) {
            if (r.getRoomNumber() == room.getRoomNumber()) {
                System.out.println("Room already exists: " + room.getRoomNumber());
                return;
            }
        }
        rooms.add(room);
    }

    public boolean deleteRoom(int roomNumber) {
        for (int i = 0; i < rooms.size(); i++) {
            if (rooms.get(i).getRoomNumber() == roomNumber) {
                rooms.remove(i);
                return true;
            }
        }
        return false;
    }



    public boolean bookRoom(int roomNumber, String guestName) {
        Room r = findRoomByNumber(roomNumber);
        if (r != null && r.isAvailable()) {
            r.setAvailable(false);
            r.setGuestName(guestName);
            return true;
        }
        return false;
    }

    public boolean freeRoom(int roomNumber) {
        Room r = findRoomByNumber(roomNumber);
        if (r != null && !r.isAvailable()) {
            r.setAvailable(true);
            r.setGuestName("");
            return true;
        }
        return false;
    }

    public Room findRoomByNumber(int roomNumber) {
        for (Room r : rooms) {
            if (r.getRoomNumber() == roomNumber) {
                return r;
            }
        }
        return null;
    }

    public ArrayList<Room> getAllRooms() {
        return rooms;
    }



    public ArrayList<Room> searchByType(String type) {
        ArrayList<Room> result = new ArrayList<>();
        for (Room r : rooms) {
            if (r.getType().equalsIgnoreCase(type)) {
                result.add(r);
            }
        }
        return result;
    }

    public ArrayList<Room> searchByAvailability(boolean available) {
        ArrayList<Room> result = new ArrayList<>();
        for (Room r : rooms) {
            if (r.isAvailable() == available) {
                result.add(r);
            }
        }
        return result;
    }

    public ArrayList<Room> searchByGuestName(String name) {
        ArrayList<Room> result = new ArrayList<>();
        for (Room r : rooms) {
            if (!r.isAvailable() && r.getGuestName() != null &&
                    r.getGuestName().toLowerCase().contains(name.toLowerCase())) {
                result.add(r);
            }
        }
        return result;
    }


    public void sortByRoomNumber() {

        for (int i = 0; i < rooms.size() - 1; i++) {
            for (int j = 0; j < rooms.size() - 1 - i; j++) {
                if (rooms.get(j).getRoomNumber() > rooms.get(j + 1).getRoomNumber()) {
                    swap(j, j + 1);
                }
            }
        }
    }

    public void sortByType() {
        for (int i = 0; i < rooms.size() - 1; i++) {
            for (int j = 0; j < rooms.size() - 1 - i; j++) {
                String t1 = rooms.get(j).getType();
                String t2 = rooms.get(j + 1).getType();
                if (t1.compareToIgnoreCase(t2) > 0) {
                    swap(j, j + 1);
                }
            }
        }
    }

    public void sortByGuestName() {
        for (int i = 0; i < rooms.size() - 1; i++) {
            for (int j = 0; j < rooms.size() - 1 - i; j++) {
                String n1 = rooms.get(j).getGuestName();
                String n2 = rooms.get(j + 1).getGuestName();
                if (n1 == null) n1 = "";
                if (n2 == null) n2 = "";
                if (n1.compareToIgnoreCase(n2) > 0) {
                    swap(j, j + 1);
                }
            }
        }
    }

    private void swap(int i, int j) {
        Room temp = rooms.get(i);
        rooms.set(i, rooms.get(j));
        rooms.set(j, temp);
    }



    public void saveToFile(String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            for (Room r : rooms) {
                writer.println(r.getRoomNumber() + "," +
                        r.getType() + "," +
                        r.isAvailable() + "," +
                        escapeCsv(r.getGuestName()));
            }
        }
    }

    public void loadFromFile(String filename) throws IOException {
        rooms.clear();
        File file = new File(filename);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = parseCsvLine(line);
                if (parts.length < 4) continue;

                int roomNumber = Integer.parseInt(parts[0]);
                String type = parts[1];
                boolean available = Boolean.parseBoolean(parts[2]);
                String guestName = parts[3];

                Room room = createRoomByType(roomNumber, type);
                room.setAvailable(available);
                room.setGuestName(guestName);
                rooms.add(room);
            }
        }
    }

    private Room createRoomByType(int roomNumber, String type) {
        switch (type.toLowerCase()) {
            case "single": return new SingleRoom(roomNumber);
            case "double": return new DoubleRoom(roomNumber);

            case "queen":  return new QueenRoom(roomNumber);

            case "king":   return new KingRoom(roomNumber);
            default:       return new SingleRoom(roomNumber); 
        }
    }

    private String escapeCsv(String s) {
        if (s == null) return "";
        return s.replace(",", ";");
    }

    private String[] parseCsvLine(String line) {
        return line.split(",", -1);
    }
}