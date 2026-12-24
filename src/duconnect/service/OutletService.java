package duconnect.service;

import duconnect.exception.DuplicateOutletException;
import duconnect.exception.UnauthorizedActionException;
import duconnect.model.user.Admin;
import duconnect.model.menu.DailyMenuEntry;
import duconnect.model.item.Item;
import duconnect.model.outlet.Outlet;
import duconnect.model.user.User;
import duconnect.model.user.Vendor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Manages outlets, their items, and daily menu stock. */
public class OutletService {

    private final Map<Integer, Outlet> outlets = new HashMap<>();
    private final Map<Integer, Integer> vendorOwnerIds = new HashMap<>();
    private final List<StockListener> listeners =new ArrayList<>();

    /** Register an outlet; vendor-created outlets belong to that vendor. */
    public void addOutlet(User actor, Outlet outlet)
            throws UnauthorizedActionException, DuplicateOutletException {
        requireActiveActor(actor);
        if (!(actor instanceof Admin) && !(actor instanceof Vendor)) {
            throw new UnauthorizedActionException(
                    "Only vendors and admins can add outlets."
            );
        }
        if (outlet == null) {
            throw new IllegalArgumentException("Outlet cannot be null.");
        }

        if (outlets.containsKey(outlet.getId())) {
            throw new DuplicateOutletException(
                    "This outlet has already been registered."
            );
        }
        for (Outlet existing : outlets.values()) {
            if (existing.getName().equalsIgnoreCase(outlet.getName())) {
                throw new DuplicateOutletException(
                        "An outlet with this name already exists."
                );
            }
        }

        outlets.put(outlet.getId(), outlet);
        if (actor instanceof Vendor vendor) {
            vendorOwnerIds.put(outlet.getId(), vendor.getId());
        }
    }

    public void addItem(User actor, Outlet outlet, Item item)
            throws UnauthorizedActionException {
        requireOutletAccess(actor, outlet);
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }

        outlet.addItem(item);
    }

    public void postDailyMenu(User actor, Outlet outlet,
                              DailyMenuEntry entry)
            throws UnauthorizedActionException {
        requireOutletAccess(actor, outlet);
        if (entry == null) {
            throw new IllegalArgumentException(
                    "Daily menu entry cannot be null."
            );
        }

        outlet.addDailyMenuEntry(entry);
        notifyListeners(entry.getItem().getName()+" is now available at "+outlet.getName());
    }

    /** Set remaining stock for an entry to a quantity from zero to prepared. */
    public void updateStock(User actor, Outlet outlet,
                            DailyMenuEntry entry, int remainingQuantity)
            throws UnauthorizedActionException {
        requireOutletAccess(actor, outlet);
        requireMenuEntry(outlet, entry);
        entry.updateStock(remainingQuantity);
        if (remainingQuantity == 0) {
            markSoldOut(actor, outlet, entry);
        }
    }

    public void markSoldOut(User actor, Outlet outlet, DailyMenuEntry entry)
            throws UnauthorizedActionException {
        requireOutletAccess(actor, outlet);
        requireMenuEntry(outlet, entry);
        entry.markSoldOut();
        notifyListeners(entry.getItem().getName()+" is sold out at "+outlet.getName());
    }

    /** Return all currently registered outlets as an immutable snapshot. */
    public List<Outlet> getOutlets() {
        return List.copyOf(new ArrayList<>(outlets.values()));
    }

    /** Return outlets an active actor is allowed to manage. */
    public List<Outlet> getManagedOutlets(User actor)
            throws UnauthorizedActionException {
        requireActiveActor(actor);

        if (actor instanceof Admin) {
            return getOutlets();
        }
        if (actor instanceof Vendor vendor) {
            List<Outlet> managed = new ArrayList<>();
            for (Outlet outlet : outlets.values()) {
                Integer ownerId = vendorOwnerIds.get(outlet.getId());
                if (ownerId != null && ownerId == vendor.getId()) {
                    managed.add(outlet);
                }
            }
            return List.copyOf(managed);
        }

        throw new UnauthorizedActionException(
                "Only vendors and admins can manage outlets."
        );
    }
    public void addListener(StockListener listener){
        if(listener==null){
            throw  new IllegalArgumentException("listener cannot be null");
        }
        listeners.add(listener);
    }
    private void notifyListeners(String message){
        for(StockListener listener: listeners){
            listener.onStockUpdate(message);
        }
    }

    private void requireOutletAccess(User actor, Outlet outlet)
            throws UnauthorizedActionException {
        requireActiveActor(actor);
        if (outlet == null) {
            throw new IllegalArgumentException("Outlet cannot be null.");
        }

        Outlet registered = outlets.get(outlet.getId());
        if (registered != outlet) {
            throw new IllegalArgumentException(
                    "Outlet is not registered with this service."
            );
        }

        if (actor instanceof Admin) {
            return;
        }
        if (actor instanceof Vendor vendor
                && vendorOwnerIds.get(outlet.getId()) != null
                && vendorOwnerIds.get(outlet.getId()) == vendor.getId()) {
            return;
        }

        throw new UnauthorizedActionException(
                "You are not authorized to manage this outlet."
        );
    }

    private void requireActiveActor(User actor)
            throws UnauthorizedActionException {
        if (actor == null || !actor.isActive()) {
            throw new UnauthorizedActionException(
                    "An active user is required for this action."
            );
        }
    }

    private void requireMenuEntry(Outlet outlet, DailyMenuEntry entry) {
        if (entry == null) {
            throw new IllegalArgumentException(
                    "Daily menu entry cannot be null."
            );
        }
        if (!outlet.getDailyMenuEntries().contains(entry)) {
            throw new IllegalArgumentException(
                    "Daily menu entry does not belong to this outlet."
            );
        }
    }
}
