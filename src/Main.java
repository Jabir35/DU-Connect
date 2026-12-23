import duconnect.exception.*;
import duconnect.model.user.*;
import duconnect.model.outlet.*;
import duconnect.model.item.*;
import duconnect.model.menu.*;
import duconnect.model.review.*;
import duconnect.service.*;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        FileManager fileManager = new FileManager();
        AuthService authService = new AuthService();
        OutletService outletService = new OutletService();

        try {
            for (User user : fileManager.loadUsers()) {
                authService.register(user);
            }
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Could not load users: " + e.getMessage());
        }

        System.out.println("DU-Connect console");
        System.out.println("Seed admin: admin@du.ac.bd");
        System.out.println("Seed password value: duconnect-demo-admin-hash");

        boolean running = true;
        while (running) {
            System.out.println("\n1. Log in");
            System.out.println("2. Register as vendor");
            System.out.println("0. Exit");
            String choice = prompt(scanner, "Choose: ");
            if (choice == null) {
                break;
            }

            try {
                switch (choice.trim()) {
                    case "1" -> {
                        User user = login(scanner, authService);
                        if (user instanceof Vendor vendor) {
                            runVendorMenu(scanner, vendor, outletService);
                        } else if (user instanceof Admin admin) {
                            runAdminMenu(scanner, admin, outletService);
                        } else if (user != null) {
                            System.out.println(
                                    "This console is for vendors and admins."
                            );
                        }
                    }
                    case "2" -> registerVendor(scanner, authService,
                            fileManager);
                    case "0" -> running = false;
                    default -> System.out.println("Choose 0, 1, or 2.");
                }
            } catch (Exception e) {
                System.out.println("Action failed: " + e.getMessage());
            }
        }

        System.out.println("Goodbye.");
    }

    private static User login(Scanner scanner, AuthService authService) {
        try {
            String email = promptRequired(scanner, "Email: ");
            String password = promptRequired(scanner, "Password: ");
            User user = authService.login(email, password);
            System.out.println("Welcome, " + user.getName() + ".");
            return user;
        } catch (InvalidLoginException | IllegalArgumentException e) {
            System.out.println("Login failed: " + e.getMessage());
            return null;
        }
    }

    private static void registerVendor(Scanner scanner,
                                       AuthService authService,
                                       FileManager fileManager) {
        try {
            String name = promptRequired(scanner, "Name: ");
            String email = promptRequired(scanner, "Email: ");
            String password = promptRequired(scanner, "Password: ");
            String shopName = promptRequired(scanner, "Shop name: ");
            String contact = promptRequired(scanner, "Contact number: ");

            authService.register(new Vendor(
                    name, email, password, shopName, contact
            ));
            fileManager.saveUsers(authService.getUsers());
            System.out.println("Vendor account created and saved.");
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Vendor registration failed: "
                    + e.getMessage());
        }
    }

    private static void runVendorMenu(Scanner scanner, Vendor vendor,
                                      OutletService outlets) {
        boolean active = true;
        while (active) {
            System.out.println("\n--- Vendor menu ---");
            printManagementOptions();
            String choice = prompt(scanner, "Choose: ");
            if (choice == null) {
                return;
            }
            if (choice.trim().equals("0")) {
                active = false;
                continue;
            }

            try {
                runManagementAction(scanner, vendor, outlets, choice.trim());
            } catch (Exception e) {
                System.out.println("Action failed: " + e.getMessage());
            }
        }
    }

    private static void runAdminMenu(Scanner scanner, Admin admin,
                                     OutletService outlets) {
        boolean active = true;
        while (active) {
            System.out.println("\n--- Admin menu ---");
            printManagementOptions();
            String choice = prompt(scanner, "Choose: ");
            if (choice == null) {
                return;
            }
            if (choice.trim().equals("0")) {
                active = false;
                continue;
            }

            try {
                runManagementAction(scanner, admin, outlets, choice.trim());
            } catch (Exception e) {
                System.out.println("Action failed: " + e.getMessage());
            }
        }
    }

    private static void printManagementOptions() {
        System.out.println("1. List manageable outlets");
        System.out.println("2. Add outlet");
        System.out.println("3. Add item");
        System.out.println("4. Post daily menu entry");
        System.out.println("5. Update stock");
        System.out.println("6. Mark item sold out");
        System.out.println("0. Log out");
    }

    private static void runManagementAction(Scanner scanner, User actor,
                                            OutletService service,
                                            String choice)
            throws UnauthorizedActionException,
            DuplicateOutletException {
        switch (choice) {
            case "1" -> listOutlets(actor, service);
            case "2" -> addOutlet(scanner, actor, service);
            case "3" -> addItem(scanner, actor, service);
            case "4" -> postDailyMenu(scanner, actor, service);
            case "5" -> updateStock(scanner, actor, service, false);
            case "6" -> updateStock(scanner, actor, service, true);
            default -> System.out.println("Choose a number from 0 to 6.");
        }
    }

    private static void listOutlets(User actor, OutletService service)
            throws UnauthorizedActionException {
        List<Outlet> outlets = service.getManagedOutlets(actor);
        if (outlets.isEmpty()) {
            System.out.println("No manageable outlets yet.");
            return;
        }
        for (int i = 0; i < outlets.size(); i++) {
            System.out.println((i + 1) + ". " + outlets.get(i).getDetails());
        }
    }

    private static void addOutlet(Scanner scanner, User actor,
                                  OutletService service)
            throws UnauthorizedActionException,
            DuplicateOutletException {
        System.out.println("1. Hall canteen  2. Food cart  3. Campus cafe");
        String type = promptRequired(scanner, "Outlet type: ");
        String name = promptRequired(scanner, "Outlet name: ");
        String location = promptRequired(scanner, "Location: ");
        LocalTime opening = LocalTime.parse(
                promptRequired(scanner, "Opening time (HH:mm): ")
        );
        LocalTime closing = LocalTime.parse(
                promptRequired(scanner, "Closing time (HH:mm): ")
        );

        Outlet outlet;
        switch (type) {
            case "1" -> outlet = new HallCanteen(
                    name, location, opening, closing,
                    promptRequired(scanner, "Hall name: "),
                    promptRequired(scanner, "Floor: ")
            );
            case "2" -> outlet = new FoodCart(
                    name, location, opening, closing,
                    promptRequired(scanner, "Area: "),
                    promptRequired(scanner, "Cart number: ")
            );
            case "3" -> outlet = new CampusCafe(
                    name, location, opening, closing,
                    promptRequired(scanner, "Building name: "),
                    promptRequired(scanner, "Floor: ")
            );
            default -> throw new IllegalArgumentException(
                    "Unknown outlet type."
            );
        }

        service.addOutlet(actor, outlet);
        System.out.println("Outlet added.");
    }

    private static void addItem(Scanner scanner, User actor,
                                OutletService service)
            throws UnauthorizedActionException {
        Outlet outlet = chooseOutlet(scanner, actor, service);
        if (outlet == null) {
            return;
        }
        String name = promptRequired(scanner, "Item name: ");
        double price = Double.parseDouble(
                promptRequired(scanner, "Price: ")
        );
        String category = promptRequired(scanner, "Category: ");
        service.addItem(actor, outlet, new FoodItem(name, price, category));
        System.out.println("Item added.");
    }

    private static void postDailyMenu(Scanner scanner, User actor,
                                      OutletService service)
            throws UnauthorizedActionException {
        Outlet outlet = chooseOutlet(scanner, actor, service);
        if (outlet == null) {
            return;
        }
        Item item = chooseItem(scanner, outlet);
        if (item == null) {
            return;
        }
        LocalDate date = LocalDate.parse(
                promptRequired(scanner, "Date (YYYY-MM-DD): ")
        );
        String slot = promptRequired(scanner, "Menu slot: ");
        int quantity = Integer.parseInt(
                promptRequired(scanner, "Prepared quantity: ")
        );
        service.postDailyMenu(actor, outlet,
                new DailyMenuEntry(item, date, slot, quantity));
        System.out.println("Daily menu entry posted.");
    }

    private static void updateStock(Scanner scanner, User actor,
                                    OutletService service, boolean soldOut)
            throws UnauthorizedActionException {
        Outlet outlet = chooseOutlet(scanner, actor, service);
        if (outlet == null) {
            return;
        }
        DailyMenuEntry entry = chooseEntry(scanner, outlet);
        if (entry == null) {
            return;
        }
        if (soldOut) {
            service.markSoldOut(actor, outlet, entry);
            System.out.println("Item marked sold out.");
        } else {
            int quantity = Integer.parseInt(
                    promptRequired(scanner, "Remaining quantity: ")
            );
            service.updateStock(actor, outlet, entry, quantity);
            System.out.println("Stock updated.");
        }
    }

    private static Outlet chooseOutlet(Scanner scanner, User actor,
                                       OutletService service)
            throws UnauthorizedActionException {
        List<Outlet> available = service.getManagedOutlets(actor);
        if (available.isEmpty()) {
            System.out.println("No manageable outlets. Add an outlet first.");
            return null;
        }
        for (int i = 0; i < available.size(); i++) {
            System.out.println((i + 1) + ". " + available.get(i).getName());
        }
        int index = Integer.parseInt(
                promptRequired(scanner, "Outlet number: ")
        ) - 1;
        if (index < 0 || index >= available.size()) {
            throw new IllegalArgumentException("Invalid outlet number.");
        }
        return available.get(index);
    }

    private static Item chooseItem(Scanner scanner, Outlet outlet) {
        List<Item> items = outlet.getItems();
        if (items.isEmpty()) {
            System.out.println("Add an item to this outlet first.");
            return null;
        }
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ". " + items.get(i).getDetails());
        }
        int index = Integer.parseInt(
                promptRequired(scanner, "Item number: ")
        ) - 1;
        if (index < 0 || index >= items.size()) {
            throw new IllegalArgumentException("Invalid item number.");
        }
        return items.get(index);
    }

    private static DailyMenuEntry chooseEntry(Scanner scanner,
                                              Outlet outlet) {
        List<DailyMenuEntry> entries = outlet.getDailyMenuEntries();
        if (entries.isEmpty()) {
            System.out.println("This outlet has no menu entries.");
            return null;
        }
        for (int i = 0; i < entries.size(); i++) {
            System.out.println((i + 1) + ". " + entries.get(i));
        }
        int index = Integer.parseInt(
                promptRequired(scanner, "Menu entry number: ")
        ) - 1;
        if (index < 0 || index >= entries.size()) {
            throw new IllegalArgumentException("Invalid menu entry number.");
        }
        return entries.get(index);
    }

    private static String promptRequired(Scanner scanner, String message) {
        String value = prompt(scanner, message);
        if (value == null) {
            throw new IllegalStateException("Input ended.");
        }
        if (value.trim().isEmpty()) {
            throw new IllegalArgumentException("Input cannot be empty.");
        }
        return value.trim();
    }

    private static String prompt(Scanner scanner, String message) {
        System.out.print(message);
        return scanner.hasNextLine() ? scanner.nextLine() : null;
    }
}
