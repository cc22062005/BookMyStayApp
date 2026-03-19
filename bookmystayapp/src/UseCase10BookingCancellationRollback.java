import java.util.*;

// UC10: Booking Cancellation & Inventory Rollback
// Goal: Enable safe cancellation of confirmed bookings by correctly reversing system state changes

class CancellationService {
    private Map<String, String> confirmedBookings; // reservationId -> roomType
    private Map<String, Integer> inventory;        // roomType -> count
    private Stack<String> rollbackStack;           // tracks recently released room IDs
    private List<String> bookingHistory;

    public CancellationService() {
        confirmedBookings = new HashMap<>();
        inventory = new HashMap<>();
        rollbackStack = new Stack<>();
        bookingHistory = new ArrayList<>();

        // Setup initial state
        confirmedBookings.put("RES-001", "Single");
        confirmedBookings.put("RES-002", "Double");
        confirmedBookings.put("RES-003", "Suite");
        inventory.put("Single", 2);
        inventory.put("Double", 1);
        inventory.put("Suite", 0);
        bookingHistory.add("RES-001");
        bookingHistory.add("RES-002");
        bookingHistory.add("RES-003");
    }

    public void cancelBooking(String reservationId) {
        if (!confirmedBookings.containsKey(reservationId)) {
            System.out.println("Cancellation failed: Reservation '" + reservationId + "' not found.");
            return;
        }
        String roomType = confirmedBookings.get(reservationId);
        rollbackStack.push(reservationId);
        inventory.put(roomType, inventory.getOrDefault(roomType, 0) + 1);
        bookingHistory.remove(reservationId);
        confirmedBookings.remove(reservationId);
        System.out.println("Cancelled reservation: " + reservationId + " (Room type: " + roomType + ")");
        System.out.println("Inventory for '" + roomType + "' restored to: " + inventory.get(roomType));
    }

    public void displayState() {
        System.out.println("\nCurrent Inventory: " + inventory);
        System.out.println("Active Bookings: " + confirmedBookings.keySet());
        System.out.println("Booking History: " + bookingHistory);
        System.out.println("Rollback Stack: " + rollbackStack);
    }
}

public class UseCase10BookingCancellationRollback {
    public static void main(String[] args) {
        System.out.println("=== UC10: Booking Cancellation & Inventory Rollback ===");

        CancellationService service = new CancellationService();
        service.displayState();

        System.out.println("\nCancelling RES-001...");
        service.cancelBooking("RES-001");
        service.displayState();

        System.out.println("\nAttempting to cancel non-existent RES-999...");
        service.cancelBooking("RES-999");

        System.out.println("\nCancelling RES-002...");
        service.cancelBooking("RES-002");
        service.displayState();
    }
}
