package duconnect.model.item;

/** Shared rating state and validation for items that accept ratings. */
public abstract class AbstractRateableItem extends Item implements Rateable {

    private double totalRating;
    private int ratingCount;

    protected AbstractRateableItem(String name, double price) {
        super(name, price);
    }

    protected AbstractRateableItem(int id, String name, double price) {
        super(id, name, price);
    }

    @Override
    public void addRating(double rating) {
        if (rating < 1 || rating > 5 || !Double.isFinite(rating)) {
            throw new IllegalArgumentException("Rating must be between 1 and 5.");
        }
        totalRating += rating;
        ratingCount++;
    }

    @Override
    public double getAverageRating() {
        return ratingCount == 0 ? 0 : totalRating / ratingCount;
    }

    @Override
    public int getRatingCount() {
        return ratingCount;
    }
}
