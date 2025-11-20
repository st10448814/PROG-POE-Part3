package chatapp;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.regex.Pattern;

public final class Message {
    private String messageID;
    private int messageNumber; // starts at 0 for the first created message
    private String recipient;
    private String messageText;
    private String messageHash;
    private String status; // "CREATED", "SENT", "DISREGARDED", "STORED"

    // Static counters / lists for program run
    private static int messageCounter = 0; // used to assign messageNumber (starts at 0)
    private static int totalMessagesSent = 0;
    private static List<Message> sentMessages = new ArrayList<>();

    // Constructors
    // Default (no-arg) constructor - useful for tests that set fields manually
    public Message() {}

    // Normal constructor used by application
    public Message(String recipient, String messageText) {
        this.messageID = generateMessageID();
        this.messageNumber = messageCounter; // record current counter (0-based)
        this.recipient = recipient != null ? recipient.trim() : null;
        this.messageText = messageText != null ? messageText.trim() : "";
        this.messageHash = createMessageHash();
        this.status = "CREATED";
    }

    // Test-friendly constructor (allows explicit ID & number)
    public Message(String messageID, int messageNumber, String recipient, String messageText) {
        this.messageID = messageID;
        this.messageNumber = messageNumber;
        this.recipient = recipient != null ? recipient.trim() : null;
        this.messageText = messageText != null ? messageText.trim() : "";
        this.messageHash = createMessageHash();
        this.status = "CREATED";
    }

    // Generate random 10-digit message ID (string)
    public String generateMessageID() {
        Random rnd = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append(rnd.nextInt(10)); // 0-9
        }
        this.messageID = sb.toString();
        return this.messageID;
    }

    // Per spec: Boolean checkMessageID() - ensures not more than 10 characters
    public boolean checkMessageID() {
        return this.messageID != null && this.messageID.length() <= 10;
    }

    // Per spec: Int checkRecipientCell() but we will return boolean and also provide message getter
    // This ensures the recipient starts with + and has 9-12 digits after + (covers +2771.. example)
    public boolean checkRecipientCell() {
        if (this.recipient == null) return false;
        String r = this.recipient.trim();
        String regex = "^\\+\\d{9,12}$"; // + followed by 9-12 digits (flexible international)
        return Pattern.matches(regex, r);
    }

    // Message version that returns the string required by unit-test spec
    public String checkRecipientCellMessage() {
        if (checkRecipientCell()) {
            return "Cell phone number successfully captured.";
        } else {
            return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
        }
    }

    // Per spec: createMessageHash()
    // Format: first two digits of messageID + ":" + messageNumber + ":" + FIRSTANDLASTWORD (caps, no spaces)
    public String createMessageHash() {
        String idPart = "00";
        if (this.messageID != null && this.messageID.length() >= 2) {
            idPart = this.messageID.substring(0, 2);
        } else if (this.messageID != null && this.messageID.length() == 1) {
            idPart = this.messageID.charAt(0) + "0";
        }

        // Extract first and last words (ignore punctuation)
        String cleaned = (this.messageText == null) ? "" : this.messageText.trim().replaceAll("[^a-zA-Z0-9\\s]", "");
        if (cleaned.isEmpty()) {
            this.messageHash = String.format("%s:%d:", idPart, this.messageNumber).toUpperCase();
            return this.messageHash;
        }

        String[] words = cleaned.split("\\s+");
        String first = words.length > 0 ? words[0] : "";
        String last = words.length > 0 ? words[words.length - 1] : "";
        String combined = (first + last).toUpperCase();

        this.messageHash = String.format("%s:%d:%s", idPart, this.messageNumber, combined);
        return this.messageHash;
    }

    // Validate message length per Part 2 unit tests
    // returns exact strings required by brief/test
    public String validateMessageLength() {
        int max = 250; // per unit test spec
        int length = this.messageText != null ? this.messageText.length() : 0;
        if (length <= max) {
            return "Message ready to send.";
        } else {
            int diff = length - max;
            return "Message exceeds 250 characters by " + diff + ", please reduce size.";
        }
    }

    // Per spec: SentMessage() - allow the user to send, disregard, or store message
    // We implement SentMessage(int choice) so it is testable without interactive input.
    // choice: 1 = Send, 2 = Disregard, 3 = Store
    public String SentMessage(int choice) {
        switch (choice) {
            case 1 -> {
                this.status = "SENT";
                sentMessages.add(this);
                totalMessagesSent++;
                // increment global messageCounter because a message has been processed/sent
                messageCounter++;
                return "Message successfully sent.";
            }
            case 2 -> {
                this.status = "DISREGARDED";
                return "Press 0 to delete message.";
            }
            case 3 -> {
                this.status = "STORED";
                // save to JSON file
                try {
                    storeMessage();
                } catch (IOException e) {
                    // do not throw during execution flow; return informative message
                    return "Failed to store message: " + e.getMessage();
                }
                return "Message successfully stored.";
            }
            default -> {
                return "Invalid option.";
            }
        }
    }

    // Save this message to a JSON file (append as single-line JSON object)
    // Simple append method — valid JSON-lines (one JSON object per line)
    public void storeMessage() throws IOException {
        String fileName = "messages.json";
        String json = String.format(
            "{\"messageID\":\"%s\",\"messageHash\":\"%s\",\"recipient\":\"%s\",\"message\":\"%s\",\"status\":\"%s\"}%n",
            escapeJson(this.messageID),
            escapeJson(this.messageHash != null ? this.messageHash : createMessageHash()),
            escapeJson(this.recipient),
            escapeJson(this.messageText),
            escapeJson(this.status)
        );

        try (FileWriter fw = new FileWriter(fileName, true)) { // append
            fw.write(json);
        }
    }

    // Helper to escape quotes/backslashes minimally
    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    // Per spec: printMessages() - returns a list (string) of messages sent this run
    public String printMessages() {
        if (sentMessages.isEmpty()) {
            return "No messages have been sent.";
        }
        StringBuilder sb = new StringBuilder();
        for (Message m : sentMessages) {
            sb.append("MessageID: ").append(m.messageID).append(System.lineSeparator());
            sb.append("Message Hash: ").append(m.messageHash != null ? m.messageHash : m.createMessageHash()).append(System.lineSeparator());
            sb.append("Recipient: ").append(m.recipient).append(System.lineSeparator());
            sb.append("Message: ").append(m.messageText).append(System.lineSeparator());
            sb.append("--------------------").append(System.lineSeparator());
        }
        return sb.toString();
    }

    // Per spec (note exact name): returnTotalMessagess()
    public static int returnTotalMessagess() {
        return totalMessagesSent;
    }

    // Build display string to use with JOptionPane or console
    public String getDisplayString() {
        StringBuilder sb = new StringBuilder();
        sb.append("MessageID: ").append(this.messageID).append("\n");
        sb.append("Message Hash: ").append(this.messageHash != null ? this.messageHash : createMessageHash()).append("\n");
        sb.append("Recipient: ").append(this.recipient).append("\n");
        sb.append("Message: ").append(this.messageText).append("\n");
        return sb.toString();
    }

    // Accessors - useful in tests
    public String getMessageID() { return messageID; }
    public int getMessageNumber() { return messageNumber; }
    public String getRecipient() { return recipient; }
    public String getMessageText() { return messageText; }
    public String getMessageHashValue() { return messageHash; }
    public String getStatus() { return status; }
    public static void resetStaticStateForTests() {
        messageCounter = 0;
        totalMessagesSent = 0;
        sentMessages.clear();
    }
}
