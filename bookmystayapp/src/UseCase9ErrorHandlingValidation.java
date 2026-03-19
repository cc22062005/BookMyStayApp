// UC9: Error Handling & Validation
// Goal: Strengthen system reliability by introducing structured validation and error handling

class InvalidRoomTypeException extends RuntimeException {
    public InvalidRoomTypeException(String message) {
        super(message);
    }
}

class InvalidInventoryException extends RuntimeException {
    public InvalidInventoryException(String message) {
        super(message);
    }
}

class BookingValidator {
    private static final java.util.Set<String> VALID_ROOM_TYPES =
        new java.util.HashSet<>(java.util.Arrays.asList("Single", "Double", "Suite"));

    public void validateRoomType(String roomType) {
        if (roomType == null || !VALID_ROOM_TYPES.contains(roomType)) {
            throw new InvalidRoomTypeException("Invalid room type: '" + roomType + "'. Valid types: " + VALID_ROOM_TYPES);
        }
    }

    public void validateInventory(String roomType, int availableCount) {
        if (availableCount <= 0) {
            throw new InvalidInventoryException("No rooms available for type: " + roomType);
        }
    }

    public void validateGuestName(String guestName) {
        if (guestName == null || guestName.trim().isEmpty()) {
            throw new IllegalArgumentException("Guest name cannot be null or empty.");
        }
    }
}

public class UseCase9ErrorHandlingValidation {
    public static void main(String[] args) {
        System.out.println("=== UC9: Error Handling & Validation ===");

        BookingValidator validator = new BookingValidator();

        // Test 1: Valid room type
        try {
            validator.validateRoomType("Single");
            System.out.println("Valid room type 'Single': PASSED");
        } catch (InvalidRoomTypeException e) {
            System.out.println("ERROR: " + e.getMessage());
        }

        // Test 2: Invalid room type
        try {
            validator.validateRoomType("Penthouse");
            System.out.println("Should not reach here.");
        } catch (InvalidRoomTypeException e) {
            System.out.println("Caught expected error: " + e.getMessage());
        }

        // Test 3: Inventory validation
        try {
            validator.validateInventory("Double", 0);
        } catch (InvalidInventoryException e) {
            System.out.println("Caught expected error: " + e.getMessage());
        }

        // Test 4: Empty guest name
        try {
            validator.validateGuestName("");
        } catch (IllegalArgumentException e) {
            System.out.println("Caught expected error: " + e.getMessage());
        }

        System.out.println("\nSystem remains stable after all validation errors.");
    }
}
