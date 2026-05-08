import java.util.Scanner;

public class Main {
    static Scanner input = new Scanner(System.in);

    public static void main(String[] args) {

        cutserv customerService = new cutserv();
        roomserv roomService = new roomserv();
        bookserv bookingService = new bookserv();

        while (true) {
            System.out.println("\n=== HOTEL BOOKING SYSTEM ===");
            System.out.println("1. Register Customer");
            System.out.println("2. View Rooms");
            System.out.println("3. Book Room");
            System.out.println("4. Check-in");
            System.out.println("5. Check-out");
            System.out.println("6. Exit");
            System.out.print("Choose: ");

            int choice = input.nextInt();
            input.nextLine();

            switch (choice) {
                case 1:
                    customerService.registerCustomer();
                    break;
                case 2:
                    roomService.viewRooms();
                    break;
                case 3:
                    bookingService.bookRoom();
                    break;
                case 4:
                    bookingService.checkIn();
                    break;
                case 5:
                    bookingService.checkOut();
                    break;
                case 6:
                    System.out.println("Bye!");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}           