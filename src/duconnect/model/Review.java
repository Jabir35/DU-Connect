package duconnect.model;

import duconnect.exception.InvalidRatingException;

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

    @Override
    public String toString() {
        return "Student: " + student.getName()
                + ", Item: " + item.getName()
                + ", Rating: " + rating + "/5";
    }
}
