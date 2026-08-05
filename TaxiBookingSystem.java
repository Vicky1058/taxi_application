import java.util.*;

public class TaxiBookingSystem {

    static List<Taxi> taxis = new ArrayList<>();
    static Scanner sc = new Scanner(System.in);

    static int customerCounter = 1;
    static int bookingCounter = 1;

    public static void main(String[] args) {

        System.out.print("Enter number of taxis: ");
        int n = sc.nextInt();

        initializeTaxis(n);

        while (true) {

            System.out.println("\n1. Book Taxi");
            System.out.println("2. Display Taxi Details");
            System.out.println("3. Exit");
            System.out.print("Enter your choice: ");

            int choice = sc.nextInt();

            switch (choice) {

                case 1:
                    bookTaxi();
                    break;

                case 2:
                    displayTaxiDetails();
                    break;

                case 3:
                    System.out.println("Thank You!");
                    return;

                default:
                    System.out.println("Invalid Choice!");
            }
        }
    }

    public static void initializeTaxis(int n) {

        for (int i = 1; i <= n; i++) {
            taxis.add(new Taxi(i));
        }
    }

    public static void bookTaxi() {

        int customerId = customerCounter++;

        System.out.print("Enter Pickup Point (A-F): ");
        char pickup = sc.next().toUpperCase().charAt(0);

        System.out.print("Enter Drop Point (A-F): ");
        char drop = sc.next().toUpperCase().charAt(0);

        if (pickup < 'A' || pickup > 'F' || drop < 'A' || drop > 'F') {
            System.out.println("Invalid Pickup/Drop Point.");
            return;
        }

        System.out.print("Enter Pickup Time: ");
        int pickupTime = sc.nextInt();

        Taxi selectedTaxi = null;
        int minDistance = Integer.MAX_VALUE;

        for (Taxi t : taxis) {

            if (t.isAvailable(pickupTime)) {

                int distance = Math.abs(t.getCurrentPoint() - pickup);

                if (selectedTaxi == null ||
                        distance < minDistance ||
                        (distance == minDistance &&
                                t.getTotalEarnings() < selectedTaxi.getTotalEarnings())) {

                    selectedTaxi = t;
                    minDistance = distance;
                }
            }
        }

        if (selectedTaxi == null) {
            System.out.println("Booking Rejected. No Taxi Available.");
            return;
        }

        int dropTime = pickupTime + Math.abs(drop - pickup);

        int amount = selectedTaxi.calculateEarning(pickup, drop);

        Booking booking = new Booking(
                bookingCounter++,
                customerId,
                pickup,
                drop,
                pickupTime,
                dropTime,
                amount
        );

        selectedTaxi.addBooking(booking);

        System.out.println("\nTaxi " + selectedTaxi.getId() + " Allocated Successfully.");
        System.out.println("Booking ID : " + booking.getBookingId());
        System.out.println("Customer ID : " + booking.getCustomerId());
        System.out.println("Fare : Rs." + booking.getAmount());
    }

    public static void displayTaxiDetails() {

        for (Taxi t : taxis) {

            System.out.println("\n-------------------------------------------");
            System.out.println("Taxi " + t.getId());
            System.out.println("Total Earnings : Rs." + t.getTotalEarnings());

            if (t.getBookings().isEmpty()) {
                System.out.println("No Bookings");
                continue;
            }

            System.out.printf("%-10s %-12s %-5s %-5s %-12s %-10s %-8s%n",
                    "BookID",
                    "CustID",
                    "From",
                    "To",
                    "Pickup",
                    "Drop",
                    "Amount");

            for (Booking b : t.getBookings()) {

                System.out.printf("%-10d %-12d %-5c %-5c %-12d %-10d %-8d%n",
                        b.getBookingId(),
                        b.getCustomerId(),
                        b.getFrom(),
                        b.getTo(),
                        b.getPickupTime(),
                        b.getDropTime(),
                        b.getAmount());
            }
        }
    }
}