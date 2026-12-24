


import duconnect.model.item.FoodItem;
import duconnect.model.menu.DailyMenuEntry;
import duconnect.service.AvailabilitySort;
import duconnect.service.PriceSort;
import duconnect.service.RankingService;
import duconnect.service.RatingSort;

import java.util.List;


import java.time.LocalDate;

public class RankingServiceTest{
    private static void check(boolean condition ,String message){
        if(!condition){
            throw new AssertionError("FAILED: " +message);
        }
        System.out.println("Passed: "+message);
    }

    public static void main(String[] args)
    {
        FoodItem biriyani=new FoodItem("biriyani",120,"Rice");
        FoodItem singara=new FoodItem("singara",10,"fastfood");
        FoodItem burger=new FoodItem("burger",100,"fastfood");

        biriyani.addRating(4);
        singara.addRating(3);
        burger.addRating(5);

        LocalDate today= LocalDate.now();

        List <DailyMenuEntry> entries =List.of(
                new DailyMenuEntry(biriyani,today,"LUNCH",20),
                new DailyMenuEntry(singara,today,"LUNCH",30),
                new DailyMenuEntry(burger,today,"LUNCH",10)

        );
        RankingService service=new RankingService(new PriceSort());
        check(service.rank(entries).get(0).getItem()==singara,"Price Sort puts the cheapest first");


        service.setStrategy(new RatingSort());
        check(service.rank(entries).get(0).getItem()==burger,"RatingSort puts the highest rating first");

        service.setStrategy(new AvailabilitySort());
        check(service.rank(entries).get(0).getItem()==singara,"Availability Sort puts the maximum plate left first");




    }
}


