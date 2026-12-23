
package duconnect.service;

import duconnect.model.item.Item;
import duconnect.model.item.Rateable;
import duconnect.model.review.Review;
import duconnect.model.user.Student;
import duconnect.exception.InvalidRatingException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RatingService {

    private final ArrayList<Review> reviews;

    public RatingService() {
        reviews = new ArrayList<>();
    }

    public void addReview(Student student, Item item, int rating)
            throws InvalidRatingException {

        if (student == null || item == null) {
            throw new IllegalArgumentException(
                    "Student and item cannot be null."
            );
        }

        // A student can review a particular item only once.
        for (Review existingReview : reviews) {

            boolean sameStudent =
                    existingReview.getStudent().getId() == student.getId();

            boolean sameItem =
                    existingReview.getItem().getId() == item.getId();

            if (sameStudent && sameItem) {
                throw new IllegalArgumentException(
                        "This student has already reviewed this item."
                );
            }
        }

        // Review constructor validates the rating and item.
        Review review = new Review(student, item, rating);

        // Update the item's rating information.
        ((Rateable) item).addRating(rating);

        reviews.add(review);
    }

    public double averageFor(Item item) {

        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }

        double total = 0;
        int count = 0;

        for (Review review : reviews) {
            if (review.getItem().getId() == item.getId()) {
                total += review.getRating();
                count++;
            }
        }

        if (count == 0) {
            return 0.0;
        }

        return total / count;
    }

    public int getReviewCount() {
        return reviews.size();
    }

    public List<Review> getReviews() {
        return Collections.unmodifiableList(reviews);
    }
}
