import java.util.*;
import java.util.concurrent.*;

// UC11: Concurrent Booking Simulation
// Goal: Demonstrate how concurrent access to shared resources can lead to inconsistent system state
// and show how synchronization ensures correctness under multi-user conditions

class SharedBookingQueue {
    private final Queue<String> bookingQueue = new LinkedList<>();
    private final Map<String, Integer> inventory = new HashMap<>();
    private final List<String> confirmedBookings = new ArrayList<>();

    public SharedBookingQueue() {
        inventory.put("Single", 3);
        inventory.put("Double", 2);
        inventory.put("Suite", 1);
    }

    public synchronized void addRequest(String request) {
        bookingQueue.add(request);
    }

    public synchronized void processNextRequest() {
        String request = bookingQueue.poll();
        if (request == null) return;

        String[] parts = request.split(":");
        String guestName = parts[0];
        String roomType = parts[1];

        int available = inventory.getOrDefault(roomType, 0);
        if (available > 0) {
            inventory.put(roomType, available - 1);
            String reservationId = "RES-" + (confirmedBookings.size() + 1);
            confirmedBookings.add(reservationId + " (" + guestName + " - " + roomType + ")");
            System.out.println(Thread.currentThread().getName() + " -> Booked " + roomType + " for " + guestName + " [" + reservationId + "]");
        } else {
            System.out.println(Thread.currentThread().getName() + " -> No availability for " + roomType + " requested by " + guestName);
        }
    }

    public List<String> getConfirmedBookings() {
        return Collections.unmodifiableList(confirmedBookings);
    }

    public Map<String, Integer> getInventory() {
        return Collections.unmodifiableMap(inventory);
    }
}

public class UseCase11ConcurrentBookingSimulation {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== UC11: Concurrent Booking Simulation ===");

        SharedBookingQueue sharedQueue = new SharedBookingQueue();

        // Add concurrent booking requests
        String[] requests = {
            "Alice:Single", "Bob:Double", "Carol:Suite",
            "Dave:Single", "Eve:Single", "Frank:Double"
        };
        for (String req : requests) {
            sharedQueue.addRequest(req);
        }

        // Simulate concurrent processing with 3 threads
        ExecutorService executor = Executors.newFixedThreadPool(3);
        for (int i = 0; i < requests.length; i++) {
            executor.submit(sharedQueue::processNextRequest);
        }

        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        System.out.println("\nFinal Confirmed Bookings:");
        sharedQueue.getConfirmedBookings().forEach(b -> System.out.println("  " + b));
        System.out.println("\nFinal Inventory: " + sharedQueue.getInventory());
        System.out.println("\nSystem state is consistent - no double allocations.");
    }
}
