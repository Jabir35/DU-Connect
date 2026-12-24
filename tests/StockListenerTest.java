import duconnect.service.StockListener;

import java.util.ArrayList;
import java.util.List;
import duconnect.model.item.FoodItem;
import duconnect.model.menu.DailyMenuEntry;
import duconnect.model.outlet.FoodCart;
import duconnect.model.user.Admin;
import duconnect.service.OutletService;
import java.time.LocalDate;
import java.time.LocalTime;

public class StockListenerTest  {
    private static class TestListener implements StockListener{
        private final List <String> messages = new ArrayList<>();

        @Override
        public void onStockUpdate(String message){
            System.out.println("Notification: "+message);
            messages.add(message);
        }
    }
    private static void check(boolean condition ,String message){
        if(!condition){
            throw new AssertionError("FAILED: " +message);
        }
        System.out.println("Passed: "+message);
    }


    public static void main(String[] args) throws Exception {
        OutletService service = new OutletService();
        Admin admin = new Admin("Admin", "admin@example.com", "hash");
        FoodCart cart = new FoodCart("TSC Cart", "TSC",
                LocalTime.of(8, 0), LocalTime.of(20, 0), "TSC", "1");
        FoodItem biriyani = new FoodItem("Biriyani", 120, "Rice");
        DailyMenuEntry entry =
                new DailyMenuEntry(biriyani, LocalDate.now(), "LUNCH", 10);

        service.addOutlet(admin, cart);
        service.addItem(admin, cart, biriyani);

        TestListener listener = new TestListener();
        service.addListener(listener);

        service.postDailyMenu(admin, cart, entry);
        check(listener.messages.size() == 1, "Listener hears about a new item");


        service.markSoldOut(admin,cart,entry);
        check(listener.messages.size()==2,"Listener hears the item has been sold out");

        service.updateStock(admin, cart, entry, 5);
        check(listener.messages.size() == 2, "No message while stock is left");
        service.updateStock(admin,cart,entry,0);
        check(listener.messages.size()==3,"got message by emptying stock with updateStock");




    }

}
