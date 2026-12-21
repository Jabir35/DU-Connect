package duconnect.model;

public interface Rateable {

    void addRating(double rating);

    double getAverageRating();

    int getRatingCount();
}
