package duconnect.service;

import duconnect.model.menu.DailyMenuEntry;

import java.util.List;

public class RankingService {
    private SortStrategy strategy;
    public RankingService(SortStrategy strategy){

        setStrategy(strategy);

    }
    public void setStrategy(SortStrategy strategy){
        if(strategy==null){
            throw new IllegalArgumentException("Strategy cannot be null");
        }

        this.strategy=strategy;
    }
    public List<DailyMenuEntry> rank(List<DailyMenuEntry> entries){
       return strategy.sort(entries);
    }
}
