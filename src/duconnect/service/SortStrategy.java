package duconnect.service;

import duconnect.model.menu.DailyMenuEntry;
import java.util.List;

public interface SortStrategy {
    List<DailyMenuEntry> sort(List<DailyMenuEntry> entries);

}