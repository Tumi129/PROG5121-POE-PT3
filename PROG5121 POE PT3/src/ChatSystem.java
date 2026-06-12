import java.util.*;

public class ChatSystem {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Login loginSystem = new Login();
        boolean loggedIn = false;
        boolean exitProgram = false;

        // ===== PART 1: REGISTRATION / LOGIN =====
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║     WELCOME TO THE CHAT SYSTEM       ║");
        System.out.println("╚══════════════════════════════════════╝");

        while (!loggedIn && !exitProgram) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Register new account");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose option: ");

            int choice = getIntInput(scanner);
            scanner.nextLine();

            switch (choice) {
                case 1:
                    System.out.println("\n--- REGISTER ---");
                    System.out.print("First name: ");
                    String firstName = scanner.nextLine().trim();
                    System.out.print("Last name: ");
                    String lastName = scanner.nextLine().trim();
                    System.out.print("Username (must contain '_' and max 5 chars): ");
                    String username = scanner.nextLine().trim();
                    System.out.print("Password (min 8 chars, 1 capital, 1 number, 1 special): ");
                    String password = scanner.nextLine();
                    System.out.print("Cell number (SA format: +27 followed by 9 digits): ");
                    String cellNumber = scanner.nextLine().trim();

                    String regResult = loginSystem.registerUser(firstName, lastName, username, password, cellNumber);
                    System.out.println(regResult);
                    break;

                case 2:
                    System.out.println("\n--- LOGIN ---");
                    System.out.print("Username: ");
                    String loginUser = scanner.nextLine().trim();
                    System.out.print("Password: ");
                    String loginPass = scanner.nextLine();

                    if (loginSystem.loginUser(loginUser, loginPass)) {
                        String welcome = loginSystem.returnLoginStatus(loginUser, loginPass);
                        System.out.println(welcome);
                        loggedIn = true;
                        // 🔁 PART 3: set the static sender name in Message class
                        Message.senderName = loginSystem.getFullName();
                    } else {
                        System.out.println("Login failed. Please check your credentials.");
                    }
                    break;

                case 3:
                    System.out.println("Goodbye!");
                    exitProgram = true;
                    break;

                default:
                    System.out.println("Invalid choice. Please enter 1, 2 or 3.");
            }
        }

        // ===== PART 2 & PART 3: MESSAGING (only if logged in) =====
        if (loggedIn) {
            boolean chatRunning = true;
            while (chatRunning) {
                System.out.println("\n--- QUICKCHAT ---");
                System.out.println("1) Send Messages");
                System.out.println("2) Show recently sent messages (Coming Soon)");
                System.out.println("3) Stored Messages");   // 🆕 PART 3
                System.out.println("4) Quit");               // was option 3
                System.out.print("Your choice: ");
                String chatChoice = scanner.nextLine();

                switch (chatChoice) {
                    case "1":
                        // Original send-messages loop from Part 2 (unchanged)
                        System.out.print("How many messages do you want to send? ");
                        int totalMessagesToSend = getIntInput(scanner);
                        scanner.nextLine();

                        int totalSentCount = 0;
                        for (int i = 0; i < totalMessagesToSend; i++) {
                            System.out.println("\n--- New Message #" + (i + 1) + " ---");

                            String recipient = getValidRecipient(scanner, loginSystem);
                            String messageText = getValidMessageText(scanner);
                            String messageID = generateRandomMessageID();
                            String messageHash = createMessageHash(messageID, i, messageText);

                            Message msg = new Message(messageID, i, recipient, messageText, messageHash);
                            int action = askForAction(scanner);
                            System.out.println(msg.sentMessage(action));

                            if (action == 1) totalSentCount++;
                            msg.printMessageDetails();
                        }
                        System.out.println("\nTotal messages sent this session: " + totalSentCount);
                        break;

                    case "2":
                        System.out.println("Coming Soon.");
                        break;

                    case "3":   // 🆕 PART 3 – open Stored Messages sub‑menu
                        StoredMessagesMenu.show(scanner);
                        break;

                    case "4":
                        System.out.println(Message.printMessages(new ArrayList<>())); // optional
                        System.out.println("Total messages sent (all time): " + Message.returnTotalMessages());
                        chatRunning = false;
                        break;

                    default:
                        System.out.println("Please enter 1, 2, 3, or 4.");
                }
            }
        }
        scanner.close();
    }

    // ----- Helper methods (same as Part 2, unchanged) -----
    private static String getValidRecipient(Scanner scanner, Login login) {
        String recipient;
        while (true) {
            System.out.print("Recipient cell number (+27 followed by 9 digits): ");
            recipient = scanner.nextLine();
            if (login.checkCellPhoneNumber(recipient)) {
                System.out.println("Cell phone number successfully captured.");
                break;
            } else {
                System.out.println("Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.");
            }
        }
        return recipient;
    }

    private static String getValidMessageText(Scanner scanner) {
        String msg;
        while (true) {
            System.out.print("Enter your message (max 250 characters): ");
            msg = scanner.nextLine();
            if (msg.length() <= 250) {
                System.out.println("Message ready to send.");
                break;
            } else {
                int excess = msg.length() - 250;
                System.out.println("Message exceeds 250 characters by " + excess + "; please reduce the size.");
            }
        }
        return msg;
    }

    private static String generateRandomMessageID() {
        Random rand = new Random();
        long id = 1_000_000_000L + (long)(rand.nextDouble() * 9_000_000_000L);
        return String.valueOf(id);
    }

    private static String createMessageHash(String messageID, int messageNumber, String messageText) {
        String firstTwo = messageID.substring(0, 2);
        String num = String.valueOf(messageNumber);
        String[] words = messageText.split("\\s+");
        String firstWord = words[0].replaceAll("[^a-zA-Z]", "");
        String lastWord = words[words.length - 1].replaceAll("[^a-zA-Z]", "");
        String hashWord = (firstWord + lastWord).toUpperCase();
        return firstTwo + ":" + num + ":" + hashWord;
    }

    private static int askForAction(Scanner scanner) {
        int choice = 0;
        while (choice < 1 || choice > 3) {
            System.out.println("\nOptions:");
            System.out.println("1) Send Message");
            System.out.println("2) Disregard Message");
            System.out.println("3) Store Message (save to JSON file)");
            System.out.print("Choose option: ");
            choice = scanner.nextInt();
            scanner.nextLine();
            if (choice < 1 || choice > 3) {
                System.out.println("Invalid choice. Please enter 1, 2 or 3.");
            }
        }
        return choice;
    }

    private static int getIntInput(Scanner scanner) {
        while (!scanner.hasNextInt()) {
            System.out.print("Please enter a number: ");
            scanner.next();
        }
        return scanner.nextInt();
    }
}