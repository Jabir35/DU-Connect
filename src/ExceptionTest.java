
import duconnect.exception.*;

public class ExceptionTest {

    public static void main(String[] args) {

        try {
            throw new ItemSoldOutException("This item is currently sold out.");
        } catch (ItemSoldOutException e) {
            System.out.println(e.getMessage());
        }

        try {
            throw new InvalidRatingException("Rating must be between 1 and 5.");
        } catch (InvalidRatingException e) {
            System.out.println(e.getMessage());
        }

        try {
            throw new DuplicateOutletException("This outlet already exists.");
        } catch (DuplicateOutletException e) {
            System.out.println(e.getMessage());
        }

        try {
            throw new UnauthorizedActionException(
                    "You are not authorized to perform this action."
            );
        } catch (UnauthorizedActionException e) {
            System.out.println(e.getMessage());
        }
    }
}
