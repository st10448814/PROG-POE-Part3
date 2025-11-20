package chatapp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MessageTest {

    @BeforeEach
    public void setup() {
        // reset static counters between tests to make tests deterministic
        Message.resetStaticStateForTests();
    }

    @Test
    public void testValidateMessageLength_Success() {
        String shortMsg = "This is a short message.";
        Message m = new Message("+27718693002", shortMsg);
        assertEquals("Message ready to send.", m.validateMessageLength());
    }

    @Test
    public void testValidateMessageLength_Failure() {
        // create a string longer than 250 characters
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 260; i++) sb.append("a");
        Message m = new Message("+27718693002", sb.toString());
        String res = m.validateMessageLength();
        int expectedDiff = sb.length() - 250;
        assertEquals("Message exceeds 250 characters by " + expectedDiff + ", please reduce size.", res);
    }

    @Test
    public void testRecipientNumberCorrectlyFormatted_Success() {
        Message m = new Message("+27718693002", "Hi Mike");
        assertTrue(m.checkRecipientCell());
        assertEquals("Cell phone number successfully captured.", m.checkRecipientCellMessage());
    }

    @Test
    public void testRecipientNumberIncorrect_Failure() {
        Message m = new Message("08575975889", "Hi Keegan");
        assertFalse(m.checkRecipientCell());
        assertEquals("Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.", m.checkRecipientCellMessage());
    }

    @Test
    public void testCreateMessageHash_TestData1() {
        // Use deterministic ID and number to match expected hash "00:0:HITONIGHT"
        String testMessage = "Hi Mike, can you join us for dinner tonight";
        Message m = new Message("00xxxxxxxx", 0, "+27718693002", testMessage);
        String hash = m.createMessageHash();
        assertEquals("00:0:HITONIGHT", hash);
    }

    @Test
    public void testMessageIDGenerated() {
        Message m = new Message("+27718693002", "Hi");
        String id = m.getMessageID();
        assertNotNull(id);
        assertEquals(10, id.length());
        // test the helper directly
        String gen = m.generateMessageID();
        assertEquals(10, gen.length());
    }

    @Test
    public void testSentMessageOptions() {
        Message.resetStaticStateForTests();
        Message m1 = new Message("+27718693002", "Hello");
        assertEquals("Message successfully sent.", m1.SentMessage(1));
        assertEquals(1, Message.returnTotalMessagess());

        Message m2 = new Message("+27718693002", "Hi");
        assertEquals("Press 0 to delete message.", m2.SentMessage(2));
        assertEquals(1, Message.returnTotalMessagess()); // still 1

        Message m3 = new Message("+27718693002", "Save me");
        assertEquals("Message successfully stored.", m3.SentMessage(3));
        // store does not increase sent count (only Sent increments)
        assertEquals(1, Message.returnTotalMessagess());
    }
}

