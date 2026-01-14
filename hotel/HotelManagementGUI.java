package hotel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;

public class HotelManagementGUI extends JFrame {

    private RoomManager manager;
    private JTextField roomNumberField;
    private JComboBox<String> roomTypeCombo;
    private JTextField guestNameField;
    private JButton addButton;
    private JButton deleteButton;
    private JButton bookButton;
    private JButton freeButton;

    private JComboBox<String> searchCombo;
    private JTextField searchField;
    private JButton searchButton;
    private JButton showAllButton;

    private JComboBox<String> sortCombo;
    private JButton sortButton;


    private JButton saveButton;
    private JButton loadButton;


    private JTable roomTable;
    private DefaultTableModel tableModel;

    private static final String DATA_FILE = "rooms.csv";

    public HotelManagementGUI() {
        super("Hotel Room Management");

        manager = new RoomManager();

        initComponents();
        initLayout();
        initListeners();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null); // center
    }

    private void initComponents() {
        roomNumberField = new JTextField(5);
        roomTypeCombo = new JComboBox<>(new String[]{"Single", "Double", "Queen", "King"});
        guestNameField = new JTextField(10);

        addButton = new JButton("Add Room");
        deleteButton = new JButton("Delete Room");
        bookButton = new JButton("Book Room");
        freeButton = new JButton("Free Room");

        searchCombo = new JComboBox<>(new String[]{"By Type", "By Availability", "By Guest Name"});
        searchField = new JTextField(10);
        searchButton = new JButton("Search");
        showAllButton = new JButton("Show All");

        sortCombo = new JComboBox<>(new String[]{"Room Number", "Type", "Guest Name"});
        sortButton = new JButton("Sort");

        saveButton = new JButton("Save");
        loadButton = new JButton("Load");

        tableModel = new DefaultTableModel(
                new Object[]{"Room #", "Type", "Available", "Guest"},
                0
        );
        roomTable = new JTable(tableModel);
    }

    private void initLayout() {
        JPanel topPanel = new JPanel(new GridLayout(3, 1));

        JPanel row1 = new JPanel();
        row1.add(new JLabel("Room #:"));
        row1.add(roomNumberField);
        row1.add(new JLabel("Type:"));
        row1.add(roomTypeCombo);
        row1.add(new JLabel("Guest:"));
        row1.add(guestNameField);
        row1.add(addButton);
        row1.add(deleteButton);
        row1.add(bookButton);
        row1.add(freeButton);

        JPanel row2 = new JPanel();
        row2.add(new JLabel("Search:"));
        row2.add(searchCombo);
        row2.add(searchField);
        row2.add(searchButton);
        row2.add(showAllButton);

        JPanel row3 = new JPanel();
        row3.add(new JLabel("Sort:"));
        row3.add(sortCombo);
        row3.add(sortButton);
        row3.add(saveButton);
        row3.add(loadButton);

        topPanel.add(row1);
        topPanel.add(row2);
        topPanel.add(row3);

        JScrollPane tableScroll = new JScrollPane(roomTable);

        setLayout(new BorderLayout());
        add(topPanel, BorderLayout.NORTH);
        add(tableScroll, BorderLayout.CENTER);
    }

    private void initListeners() {
        addButton.addActionListener(e -> onAddRoom());
        deleteButton.addActionListener(e -> onDeleteRoom());
        bookButton.addActionListener(e -> onBookRoom());
        freeButton.addActionListener(e -> onFreeRoom());

        searchButton.addActionListener(e -> onSearch());
        showAllButton.addActionListener(e -> refreshTable(manager.getAllRooms()));

        sortButton.addActionListener(e -> onSort());

        saveButton.addActionListener(e -> onSave());
        loadButton.addActionListener(e -> onLoad());
    }

    private void onAddRoom() {
        try {
            int number = Integer.parseInt(roomNumberField.getText().trim());
            String type = (String) roomTypeCombo.getSelectedItem();
            Room room = createRoomByType(number, type);
            manager.addRoom(room);
            refreshTable(manager.getAllRooms());
        } catch (NumberFormatException ex) {
            showError("Invalid room number.");
        }
    }

    private void onDeleteRoom() {
        try {
            int number = Integer.parseInt(roomNumberField.getText().trim());
            if (manager.deleteRoom(number)) {
                refreshTable(manager.getAllRooms());
            } else {
                showError("Room not found.");
            }
        } catch (NumberFormatException ex) {
            showError("Invalid room number.");
        }
    }

    private void onBookRoom() {
        try {
            int number = Integer.parseInt(roomNumberField.getText().trim());
            String guest = guestNameField.getText().trim();
            if (guest.isEmpty()) {
                showError("Enter a guest name.");
                return;
            }
            if (manager.bookRoom(number, guest)) {
                refreshTable(manager.getAllRooms());
            } else {
                showError("Room not available or not found.");
            }
        } catch (NumberFormatException ex) {
            showError("Invalid room number.");
        }
    }

    private void onFreeRoom() {
        try {
            int number = Integer.parseInt(roomNumberField.getText().trim());
            if (manager.freeRoom(number)) {
                refreshTable(manager.getAllRooms());
            } else {
                showError("Room is already free or not found.");
            }
        } catch (NumberFormatException ex) {
            showError("Invalid room number.");
        }
    }

    private void onSearch() {
        String mode = (String) searchCombo.getSelectedItem();
        String text = searchField.getText().trim();

        if (mode.equals("By Type")) {
            ArrayList<Room> result = manager.searchByType(text);
            refreshTable(result);
        } else if (mode.equals("By Availability")) {
            boolean available;
            if (text.equalsIgnoreCase("available")) {
                available = true;
            } else if (text.equalsIgnoreCase("booked") ||
                       text.equalsIgnoreCase("not available")) {
                available = false;
            } else {
                showError("Type 'available' or 'booked' for availability search.");
                return;
            }
            ArrayList<Room> result = manager.searchByAvailability(available);
            refreshTable(result);
        } else if (mode.equals("By Guest Name")) {
            ArrayList<Room> result = manager.searchByGuestName(text);
            refreshTable(result);
        }
    }

    private void onSort() {
        String mode = (String) sortCombo.getSelectedItem();
        if (mode.equals("Room Number")) {
            manager.sortByRoomNumber();
        } else if (mode.equals("Type")) {
            manager.sortByType();
        } else if (mode.equals("Guest Name")) {
            manager.sortByGuestName();
        }
        refreshTable(manager.getAllRooms());
    }

    private void onSave() {
        try {
            manager.saveToFile(DATA_FILE);
            showInfo("Saved to " + DATA_FILE);
        } catch (IOException e) {
            showError("Error saving file: " + e.getMessage());
        }
    }

    private void onLoad() {
        try {
            manager.loadFromFile(DATA_FILE);
            refreshTable(manager.getAllRooms());
            showInfo("Loaded from " + DATA_FILE);
        } catch (IOException e) {
            showError("Error loading file: " + e.getMessage());
        }
    }


    private Room createRoomByType(int number, String type) {
        switch (type.toLowerCase()) {
            case "single": return new SingleRoom(number);
            case "double": return new DoubleRoom(number);
            case "queen":  return new QueenRoom(number);
            case "king":   return new KingRoom(number);
            default:       return new SingleRoom(number);
        }
    }

    private void refreshTable(java.util.List<Room> rooms) {
        tableModel.setRowCount(0);
        for (Room r : rooms) {
            tableModel.addRow(new Object[]{
                    r.getRoomNumber(),
                    r.getType(),
                    r.isAvailable() ? "Available" : "Booked",
                    r.getGuestName()
            });
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info",
                JOptionPane.INFORMATION_MESSAGE);
    }


    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new HotelManagementGUI().setVisible(true);
        });
    }
}