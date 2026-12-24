package duconnect.service;

import duconnect.model.menu.DailyMenuEntry;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;


public class PriceSort implements SortStrategy {
    @Override
    public List <DailyMenuEntry> sort(List <DailyMenuEntry> entries){
        List<DailyMenuEntry> result=new ArrayList<>(entries);
        result.sort(Comparator.comparingDouble(entry->entry.getItem().getPrice()));
        return result;
    }
}
