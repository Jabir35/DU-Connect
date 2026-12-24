package duconnect.service;

import duconnect.model.menu.DailyMenuEntry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AvailabilitySort implements SortStrategy {
    @Override
    public List <DailyMenuEntry> sort(List <DailyMenuEntry> entries){
        List <DailyMenuEntry> result=new ArrayList<>(entries);
//        result.sort(Comparator.comparingInt(entry -> entry.getLeft()));
//        result=result.reversed();
        result.sort(Comparator.comparingInt(DailyMenuEntry::getLeft).reversed());
        return result;

    }
}
