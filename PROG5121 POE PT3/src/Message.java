import java.io.*;
import java.util.*;

public class Message {
    // Existing static fields from Part 2
    public static int totalMessagesSent = 0;
    public static String senderName = "";

    // 🆕 PART 3: Five static ArrayLists (Step 1)
    public static ArrayList<String> sentMessagesArray   = new ArrayList<>();
    public static ArrayList<String> disregardedMessages = new ArrayList<>();
    public static ArrayList<String> storedMessagesArray = new ArrayList<>();
    public static ArrayList<String> messageHashArray    = new ArrayList<>();
    public static ArrayList<String> messageIDArray      = new ArrayList<>();

    // Instance fields
    private String messageID;
    private int messageNumber;
    private String recipient;
    private String messageText;
    private String messageHash;

    public Message(String messageID, int messageNumber, String recipient, String messageText, String messageHash) {
        this.messageID = messageID;
        this.messageNumber = messageNumber;
        this.recipient = recipient;
        this.messageText = messageText;
        this.messageHash = messageHash;
    }

    // ----- Existing Part 2 methods (unchanged except sentMessage and storeMessage) -----
    public boolean checkMessageID() {
        return messageID != null && messageID.matches("\\d{10}");
    }

    public String checkRecipientCell() {
        Login validator = new Login();
        if (validator.checkCellPhoneNumber(recipient))
            return "Cell phone number successfully captured.";
        else
            return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
    }

    public String createMessageHash() {
        return messageHash;
    }

    // 🔁 UPDATED sentMessage() – now fills the arrays (Step 2)
    public String sentMessage(int choice) {
        // Build the tab-separated entry string
        String entry = messageID + "\t" + messageHash + "\t" + recipient + "\t" + messageText + "\t" + senderName;

        switch (choice) {
            case 1: // Send
                totalMessagesSent++;
                sentMessagesArray.add(entry);
                messageHashArray.add(messageHash);
                messageIDArray.add(messageID);
                return "Message successfully sent.";

            case 2: // Disregard
                disregardedMessages.add(entry);
                return "Press 0 to delete the message.";

            case 3: // Store
                storeMessage();                // writes to JSON as before
                storedMessagesArray.add(entry);
                messageHashArray.add(messageHash);
                messageIDArray.add(messageID);
                return "Message successfully stored.";

            default:
                return "Invalid action.";
        }
    }

    // 🔁 UPDATED storeMessage() – now includes sender name in JSON (Step 2)
    public void storeMessage() {
        String json = "{"
            + "\"messageID\":\"" + messageID + "\","
            + "\"messageNumber\":" + messageNumber + ","
            + "\"sender\":\"" + senderName + "\",\n"          // NEW line
            + "\"recipient\":\"" + escapeJson(recipient) + "\","
            + "\"message\":\"" + escapeJson(messageText) + "\","
            + "\"hash\":\"" + messageHash + "\","
            + "\"timestamp\":\"" + new Date() + "\""
            + "}";
        try (FileWriter fw = new FileWriter("messages.json", true);
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            out.println(json);
        } catch (IOException e) {
            System.out.println("Error storing message: " + e.getMessage());
        }
    }

    // Helper to escape JSON strings
    private String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    // ----- Existing Part 2 static methods (unchanged) -----
    public static String printMessages(List<Message> messages) {
        if (messages.isEmpty()) return "No messages in this session.";
        StringBuilder sb = new StringBuilder();
        for (Message m : messages) {
            sb.append("ID: ").append(m.messageID)
              .append(" | Hash: ").append(m.messageHash)
              .append(" | Recipient: ").append(m.recipient)
              .append(" | Message: ").append(m.messageText)
              .append("\n");
        }
        return sb.toString();
    }

    public static int returnTotalMessages() {
        return totalMessagesSent;
    }

    public void printMessageDetails() {
        System.out.println("\n--- Message Details ---");
        System.out.println("Message ID: " + messageID);
        System.out.println("Message Hash: " + messageHash);
        System.out.println("Recipient: " + recipient);
        System.out.println("Message: " + messageText);
        System.out.println("------------------------");
    }

    // 🆕 PART 3: loadStoredMessagesFromFile() – rebuilds storedMessagesArray from JSON (Step 3)
    public static void loadStoredMessagesFromFile() {
        storedMessagesArray.clear();
        File file = new File("messages.json");
        if (!file.exists()) {
            System.out.println("No stored messages file found.");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            String id = "", hash = "", recip = "", msg = "", sender = "";

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.contains("\"messageID\""))   id     = jsonValue(line);
                else if (line.contains("\"sender\"")) sender = jsonValue(line);
                else if (line.contains("\"recipient\"")) recip  = jsonValue(line);
                else if (line.contains("\"message\""))   msg    = jsonValue(line);
                else if (line.contains("\"hash\""))      hash   = jsonValue(line);
                else if (line.startsWith("}") && !id.isEmpty()) {
                    storedMessagesArray.add(id + "\t" + hash + "\t" + recip + "\t" + msg + "\t" + sender);
                    if (!messageIDArray.contains(id))   messageIDArray.add(id);
                    if (!messageHashArray.contains(hash)) messageHashArray.add(hash);
                    // reset
                    id = ""; hash = ""; recip = ""; msg = ""; sender = "";
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }

    // Helper for JSON parsing – finds the colon after the key's closing quote (Step 3)
    private static String jsonValue(String line) {
        int keyClose = line.indexOf('"', line.indexOf('"') + 1);
        int colon = line.indexOf(':', keyClose);
        if (colon < 0) return "";
        String val = line.substring(colon + 1).trim();
        if (val.endsWith(",")) val = val.substring(0, val.length() - 1).trim();
        if (val.startsWith("\"") && val.endsWith("\"")) return val.substring(1, val.length() - 1);
        return val;
    }

    // 🆕 PART 3: Six operation methods (Step 4)
    // a) Display sender & recipient of all stored messages
    public static String displayStoredSenderRecipient() {
        if (storedMessagesArray.isEmpty()) return "No stored messages found.";
        StringBuilder sb = new StringBuilder("\n--- STORED MESSAGES: SENDER & RECIPIENT ---\n");
        for (String raw : storedMessagesArray) {
            String[] p = raw.split("\t", -1);
            String sender = (p.length > 4 && !p[4].isEmpty()) ? p[4] : senderName;
            sb.append("Sender: ").append(sender)
              .append("  |  Recipient: ").append(p[2]).append("\n");
        }
        return sb.toString();
    }

    // b) Longest message across all three arrays
    public static String getLongestMessage() {
        String longest = "";
        List<ArrayList<String>> all = Arrays.asList(sentMessagesArray, storedMessagesArray, disregardedMessages);
        for (ArrayList<String> arr : all) {
            for (String raw : arr) {
                String[] p = raw.split("\t", -1);
                String text = p.length > 3 ? p[3] : "";
                if (text.length() > longest.length()) longest = text;
            }
        }
        return longest.isEmpty() ? "No messages found." : longest;
    }

    // c) Search by message ID (only sent & stored)
    public static String searchMessageByID(String searchID) {
        List<ArrayList<String>> all = Arrays.asList(sentMessagesArray, storedMessagesArray);
        for (ArrayList<String> arr : all) {
            for (String raw : arr) {
                String[] p = raw.split("\t", -1);
                if (p[0].equals(searchID))
                    return "Recipient: " + p[2] + "\nMessage  : " + p[3];
            }
        }
        return "Message ID not found.";
    }

    // d) Search messages by recipient
    public static String searchMessagesByRecipient(String searchRecipient) {
        StringBuilder sb = new StringBuilder();
        List<ArrayList<String>> all = Arrays.asList(sentMessagesArray, storedMessagesArray);
        for (ArrayList<String> arr : all) {
            for (String raw : arr) {
                String[] p = raw.split("\t", -1);
                if (p[2].equals(searchRecipient))
                    sb.append(p[3]).append("\n");
            }
        }
        return sb.length() > 0 ? sb.toString().trim() : "No messages found for this recipient.";
    }

    // e) Delete a message by its hash (uses Iterator for safe removal)
    public static String deleteMessageByHash(String hash) {
        List<ArrayList<String>> all = Arrays.asList(storedMessagesArray, sentMessagesArray);
        for (ArrayList<String> arr : all) {
            Iterator<String> it = arr.iterator();
            while (it.hasNext()) {
                String[] p = it.next().split("\t", -1);
                if (p[1].equalsIgnoreCase(hash)) {
                    String text = p[3];
                    it.remove();
                    messageHashArray.remove(p[1]);
                    return "Message: \"" + text + "\" successfully deleted.";
                }
            }
        }
        return "Message hash not found.";
    }

    // f) Full message report (sent and stored only)
    public static String displayFullReport() {
        List<ArrayList<String>> all = Arrays.asList(sentMessagesArray, storedMessagesArray);
        boolean hasAny = false;
        for (ArrayList<String> a : all) if (!a.isEmpty()) { hasAny = true; break; }
        if (!hasAny) return "No messages to display.";

        StringBuilder sb = new StringBuilder("\n========== FULL MESSAGE REPORT ==========\n");
        for (ArrayList<String> arr : all) {
            for (String raw : arr) {
                String[] p = raw.split("\t", -1);
                sb.append("Hash      : ").append(p[1]).append("\n")
                  .append("Recipient : ").append(p[2]).append("\n")
                  .append("Message   : ").append(p[3]).append("\n")
                  .append("------------------------------------------\n");
            }
        }
        return sb.toString();
    }

    // Getters for testing
    public String getMessageID() { return messageID; }
    public String getMessageHash() { return messageHash; }
    public String getRecipient() { return recipient; }
    public String getMessageText() { return messageText; }
}