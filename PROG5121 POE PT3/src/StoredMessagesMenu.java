import java.util.Scanner;

class StoredMessagesMenu {

    static void show(Scanner scanner) {
        Message.loadStoredMessagesFromFile(); // refresh from JSON on every entry
        boolean running = true;

        while (running) {
            System.out.println("\n--- STORED MESSAGES ---");
            System.out.println("a) Sender & recipient of all stored messages");
            System.out.println("b) Longest message");
            System.out.println("c) Search by message ID");
            System.out.println("d) Search by recipient");
            System.out.println("e) Delete message by hash");
            System.out.println("f) Full message report");
            System.out.println("q) Back to QuickChat menu");
            System.out.print("Choice: ");
            String choice = scanner.nextLine().toLowerCase().trim();

            switch (choice) {
                case "a":
                    System.out.println(Message.displayStoredSenderRecipient());
                    break;
                case "b":
                    System.out.println("Longest message: " + Message.getLongestMessage());
                    break;
                case "c":
                    System.out.print("Enter message ID: ");
                    System.out.println(Message.searchMessageByID(scanner.nextLine().trim()));
                    break;
                case "d":
                    System.out.print("Enter recipient number: ");
                    System.out.println(Message.searchMessagesByRecipient(scanner.nextLine().trim()));
                    break;
                case "e":
                    System.out.print("Enter message hash: ");
                    System.out.println(Message.deleteMessageByHash(scanner.nextLine().trim()));
                    break;
                case "f":
                    System.out.println(Message.displayFullReport());
                    break;
                case "q":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid. Enter a-f or q.");
            }
        }
    }
}