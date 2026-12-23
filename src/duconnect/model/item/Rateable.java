package duconnect.model.item;

public interface Rateable {

    void addRating(double rating);

    double getAverageRating();

    int getRatingCount();
}
