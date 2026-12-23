package duconnect.model.review;

import duconnect.exception.InvalidRatingException;
import duconnect.model.item.Item;
import duconnect.model.item.Rateable;
import duconnect.model.user.Student;

import java.util.Map;

public class Review {

    private final Student student;
    private final Item item;
    private final int rating;

    public Review(Student student, Item item, int rating)
            throws InvalidRatingException {

        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }

        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }

        if (!(item instanceof Rateable)) {
            throw new IllegalArgumentException(
                    "This item does not support ratings."
            );
        }

        if (rating < 1 || rating > 5) {
            throw new InvalidRatingException(
                    "Rating must be between 1 and 5."
            );
        }

        this.student = student;
        this.item = item;
        this.rating = rating;
    }

    public Student getStudent() {
        return student;
    }

    public Item getItem() {
        return item;
    }

    public int getRating() {
        return rating;
    }

    public String toFileLine() {
        return student.getId() + "|" + item.getId() + "|" + rating;
    }

    public static Review fromFileLine(String line,
                                      Map<Integer, Student> studentsById,
                                      Map<Integer, Item> itemsById)
            throws InvalidRatingException {
        if (studentsById == null || itemsById == null) {
            throw new IllegalArgumentException(
                    "Student and item maps cannot be null."
            );
        }
        String[] parts = line.split("\\|", -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid review data.");
        }

        Student student = studentsById.get(Integer.parseInt(parts[0]));
        Item item = itemsById.get(Integer.parseInt(parts[1]));
        if (student == null || item == null) {
            throw new IllegalArgumentException(
                    "Review references an unknown student or item."
            );
        }
        return new Review(student, item, Integer.parseInt(parts[2]));
    }

    @Override
    public String toString() {
        return "Student: " + student.getName()
                + ", Item: " + item.getName()
                + ", Rating: " + rating + "/5";
    }
}
