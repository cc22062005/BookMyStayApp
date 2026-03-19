import java.io.*;
import java.util.*;

// UC12: Data Persistence & System Recovery
// Goal: Introduce persistence and recovery concepts by ensuring that critical system state survives restarts

class PersistenceService {
    private static final String FILE_PATH = "booking_state.dat";

    public void saveState(Map<String, Integer> inventory, List<String> bookingHistory) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_PATH))) {
            oos.writeObject(inventory);
            oos.writeObject(bookingHistory);
            System.out.println("System state saved to '" + FILE_PATH + "'");
        } catch (IOException e) {
            System.out.println("Error saving state: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public Object[] restoreState() {
        File file = new File(FILE_PATH);
        if (!file.exists()) {
            System.out.println("No persisted state found. Starting fresh.");
            return null;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_PATH))) {
            Map<String, Integer> inventory = (Map<String, Integer>) ois.readObject();
            List<String> bookingHistory = (List<String>) ois.readObject();
            System.out.println("System state restored from '" + FILE_PATH + "'");
            return new Object[]{inventory, bookingHistory};
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error restoring state: " + e.getMessage() + ". Starting fresh.");
            return null;
        }
    }
}

class BookingSystem {
    private Map<String, Integer> inventory;
    private List<String> bookingHistory;
    private PersistenceService persistenceService;

    public BookingSystem() {
        persistenceService = new PersistenceService();
        Object[] restoredState = persistenceService.restoreState();
        if (restoredState != null) {
            this.inventory = (Map<String, Integer>) restoredState[0];
            this.bookingHistory = (List<String>) restoredState[1];
            System.out.println("Recovered inventory: " + inventory);
            System.out.println("Recovered bookings: " + bookingHistory);
        } else {
            this.inventory = new HashMap<>();
            this.inventory.put("Single", 5);
            this.inventory.put("Double", 3);
            this.inventory.put("Suite", 2);
            this.bookingHistory = new ArrayList<>();
            System.out.println("Initialized with default inventory: " + inventory);
        }
    }

    public void addBooking(String reservationId, String roomType) {
        int count = inventory.getOrDefault(roomType, 0);
        if (count > 0) {
            inventory.put(roomType, count - 1);
            bookingHistory.add(reservationId + ":" + roomType);
            System.out.println("Booked: " + reservationId + " (" + roomType + ")");
        } else {
            System.out.println("No availability for: " + roomType);
        }
    }

    public void shutdown() {
        persistenceService.saveState(inventory, bookingHistory);
        System.out.println("System shutdown complete.");
    }

    public void displayState() {
        System.out.println("Inventory: " + inventory);
        System.out.println("Booking History: " + bookingHistory);
    }
}

public class UseCase12DataPersistenceSystemRecovery {
    public static void main(String[] args) {
        System.out.println("=== UC12: Data Persistence & System Recovery ===");
        System.out.println("\n--- Session 1: Normal operation ---");
        BookingSystem system = new BookingSystem();
        system.addBooking("RES-001", "Single");
        system.addBooking("RES-002", "Suite");
        system.addBooking("RES-003", "Double");
        system.displayState();
        system.shutdown();

        System.out.println("\n--- Session 2: System restart and recovery ---");
        BookingSystem recoveredSystem = new BookingSystem();
        recoveredSystem.displayState();
        recoveredSystem.addBooking("RES-004", "Single");
        recoveredSystem.displayState();
        recoveredSystem.shutdown();

        System.out.println("\nSystem successfully resumed operation with recovered state.");
    }
}
