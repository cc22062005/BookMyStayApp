import java.util.*;

// UC8: Booking History & Reporting
// Goal: Introduce historical tracking of confirmed bookings

class Reservation {
    private String reservationId;
    private String guestName;
    private String roomType;

    public Reservation(String reservationId, String guestName, String roomType) {
        this.reservationId = reservationId;
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public String getReservationId() { return reservationId; }
    public String getGuestName() { return guestName; }
    public String getRoomType() { return roomType; }

    @Override
    public String toString() {
        return "[" + reservationId + "] " + guestName + " - " + roomType;
    }
}

class BookingHistory {
    private List<Reservation> history = new ArrayList<>();

    public void addReservation(Reservation reservation) {
        history.add(reservation);
        System.out.println("Booking confirmed and added to history: " + reservation);
    }

    public List<Reservation> getAllReservations() {
        return Collections.unmodifiableList(history);
    }

    public void displayHistory() {
        if (history.isEmpty()) {
            System.out.println("No booking history available.");
        } else {
            System.out.println("\n=== Booking History ===");
            for (int i = 0; i < history.size(); i++) {
                System.out.println((i + 1) + ". " + history.get(i));
            }
        }
    }
}

class BookingReportService {
    private BookingHistory bookingHistory;

    public BookingReportService(BookingHistory bookingHistory) {
        this.bookingHistory = bookingHistory;
    }

    public void generateSummaryReport() {
        List<Reservation> reservations = bookingHistory.getAllReservations();
        System.out.println("\n=== Booking Summary Report ===");
        System.out.println("Total bookings: " + reservations.size());
        Map<String, Integer> roomTypeCount = new HashMap<>();
        for (Reservation r : reservations) {
            roomTypeCount.merge(r.getRoomType(), 1, Integer::sum);
        }
        System.out.println("Bookings by room type:");
        roomTypeCount.forEach((type, count) -> System.out.println("  " + type + ": " + count));
    }
}

public class UseCase8BookingHistoryReporting {
    public static void main(String[] args) {
        System.out.println("=== UC8: Booking History & Reporting ===");

        BookingHistory history = new BookingHistory();
        BookingReportService reportService = new BookingReportService(history);

        history.addReservation(new Reservation("RES-001", "Alice", "Single"));
        history.addReservation(new Reservation("RES-002", "Bob", "Double"));
        history.addReservation(new Reservation("RES-003", "Carol", "Suite"));
        history.addReservation(new Reservation("RES-004", "Dave", "Single"));

        history.displayHistory();
        reportService.generateSummaryReport();
    }
}
