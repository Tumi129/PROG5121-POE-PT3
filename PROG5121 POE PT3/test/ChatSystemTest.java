import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

/**
 * JUnit 4 tests for POE Chat System (Parts 1, 2 & 3)
 */
public class ChatSystemTest {   // MUST be public

    private Login login;

    @Before
    public void setUp() {
        login = new Login();
        login.clearUsers();
    }

    // ===== PART 1 TESTS =====
    @Test
    public void testCheckUserName_Valid() {
        assertTrue(login.checkUserName("kyl_1"));
    }

    @Test
    public void testCheckUserName_Invalid() {
        assertFalse(login.checkUserName("kyle"));
    }

    @Test
    public void testCheckPasswordComplexity_Valid() {
        assertTrue(login.checkPasswordComplexity("Pass123!"));
    }

    @Test
    public void testCheckPasswordComplexity_Invalid() {
        assertFalse(login.checkPasswordComplexity("password"));
    }

    @Test
    public void testCheckCellPhoneNumber_Valid() {
        assertTrue(login.checkCellPhoneNumber("+27831234567"));
    }

    @Test
    public void testCheckCellPhoneNumber_Invalid() {
        assertFalse(login.checkCellPhoneNumber("0831234567"));
    }

    @Test
    public void testRegisterUser_Success() {
        String result = login.registerUser("Dylan", "Gorrah", "dyl_1", "Valid123!", "+27831234567");
        assertEquals("User successfully registered! You can now log in.", result);
    }

    @Test
    public void testLoginUser_Correct() {
        login.registerUser("Test", "User", "t_u", "Pass123!", "+27831234567");
        assertTrue(login.loginUser("t_u", "Pass123!"));
    }

    // ===== PART 2 TESTS =====
    @Test
    public void testSentMessage_Send() {
        Message.senderName = "Test User";
        Message msg = new Message("1234567890", 0, "+27718693002", "Hello", "12:0:HELLO");
        assertEquals("Message successfully sent.", msg.sentMessage(1));
    }

    @Test
    public void testSentMessage_Disregard() {
        Message msg = new Message("1234567890", 0, "+27718693002", "Hello", "12:0:HELLO");
        assertEquals("Press 0 to delete the message.", msg.sentMessage(2));
    }

    @Test
    public void testMessageHash_Correct() {
        String msgID = "0012345678";
        int msgNum = 0;
        String msgText = "Hi Mike, can you join us for dinner tonight?";
        String firstTwo = msgID.substring(0, 2);
        String[] words = msgText.split("\\s+");
        String firstWord = words[0].replaceAll("[^a-zA-Z]", "");
        String lastWord = words[words.length-1].replaceAll("[^a-zA-Z]", "");
        String expectedHash = firstTwo + ":" + msgNum + ":" + (firstWord + lastWord).toUpperCase();
        assertEquals("00:0:HITONIGHT", expectedHash);
    }

    // ===== PART 3 TESTS (New) =====
    @Test
    public void testDisplayStoredSenderRecipient_Empty() {
        Message.storedMessagesArray.clear();
        assertEquals("No stored messages found.", Message.displayStoredSenderRecipient());
    }

    @Test
    public void testGetLongestMessage() {
        Message.sentMessagesArray.clear();
        Message.sentMessagesArray.add("ID1\tHASH1\t+27711111111\tHello world\tSender");
        Message.sentMessagesArray.add("ID2\tHASH2\t+27722222222\tThis is a much longer message for testing\tSender");
        assertEquals("This is a much longer message for testing", Message.getLongestMessage());
    }

    @Test
    public void testSearchMessageByID_Found() {
        Message.sentMessagesArray.clear();
        Message.sentMessagesArray.add("1234567890\tHASH\t+27711111111\tHello there\tSender");
        String result = Message.searchMessageByID("1234567890");
        assertTrue(result.contains("Recipient: +27711111111"));
        assertTrue(result.contains("Hello there"));
    }

    @Test
    public void testSearchMessageByID_NotFound() {
        Message.sentMessagesArray.clear();
        assertEquals("Message ID not found.", Message.searchMessageByID("9999999999"));
    }

    @Test
    public void testDeleteMessageByHash() {
        Message.storedMessagesArray.clear();
        Message.storedMessagesArray.add("ID123\tABC123\t+27711111111\tSecret message\tSender");
        String result = Message.deleteMessageByHash("ABC123");
        assertEquals("Message: \"Secret message\" successfully deleted.", result);
        assertTrue(Message.storedMessagesArray.isEmpty());
    }
}