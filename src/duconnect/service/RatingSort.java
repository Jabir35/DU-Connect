package duconnect.service;

import duconnect.model.item.Rateable;
import duconnect.model.menu.DailyMenuEntry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class RatingSort implements SortStrategy {
    private double ratingOf(DailyMenuEntry entry){
        if (entry.getItem() instanceof Rateable rateable){
            return  rateable.getAverageRating();
        }
        return  0.0;
    }

    @Override
    public List<DailyMenuEntry> sort(List<DailyMenuEntry> entries){
        List<DailyMenuEntry> result=new ArrayList<>(entries);
        result.sort(Comparator.comparingDouble(this::ratingOf).reversed());
        return result;


    }

}
