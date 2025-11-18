package login.and.registration;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import javax.swing.JOptionPane;

public class Message {
    private String messageID;
    private String messageHash;
    private String message;
    private String recipientCellphone;
    private String status; // "Sent", "Stored", "Disregarded"
    private static int totalMessages = 0;
    private static int messageNumber = 0;
    
    // ========== PART 3 ARRAYS ==========
    private static List<Message> sentMessages = new ArrayList<>();
    private static List<Message> disregardedMessages = new ArrayList<>();
    private static List<Message> storedMessages = new ArrayList<>();
    private static List<String> messageHashes = new ArrayList<>();
    private static List<String> messageIDs = new ArrayList<>();
    
    private static final String MESSAGES_FILE = "messages.json";
    private static final Random random = new Random();
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public Message() {
        initializeMessagesFile();
    }

    public Message(String message, String recipientCellphone) {
        this.message = message;
        this.recipientCellphone = recipientCellphone;
        initializeMessagesFile();
    }

    // ========== PART 3 ARRAY MANAGEMENT ==========
    
    /**
     * Load test data into arrays as required by Part 3
     */
    public static void populateTestData() {
        // Clear existing data
        sentMessages.clear();
        disregardedMessages.clear();
        storedMessages.clear();
        messageHashes.clear();
        messageIDs.clear();
        
        // Test Data Message 1: Sent
        Message msg1 = new Message("Did you get the cake?", "+27834557896");
        msg1.setStatus("Sent");
        msg1.createMessageID();
        msg1.createMessageHash();
        sentMessages.add(msg1);
        messageHashes.add(msg1.getMessageHash());
        messageIDs.add(msg1.getMessageID());
        
        // Test Data Message 2: Stored
        Message msg2 = new Message("Where are you? You are late! I have asked you to be on time.", "+27838884567");
        msg2.setStatus("Stored");
        msg2.createMessageID();
        msg2.createMessageHash();
        storedMessages.add(msg2);
        messageHashes.add(msg2.getMessageHash());
        messageIDs.add(msg2.getMessageID());
        
        // Test Data Message 3: Disregarded
        Message msg3 = new Message("Yohoooo, I am at your gate.", "+27834484567");
        msg3.setStatus("Disregarded");
        msg3.createMessageID();
        msg3.createMessageHash();
        disregardedMessages.add(msg3);
        messageHashes.add(msg3.getMessageHash());
        messageIDs.add(msg3.getMessageID());
        
        // Test Data Message 4: Sent
        Message msg4 = new Message("It is dinner time!", "0838884567");
        msg4.setStatus("Sent");
        msg4.createMessageID();
        msg4.createMessageHash();
        sentMessages.add(msg4);
        messageHashes.add(msg4.getMessageHash());
        messageIDs.add(msg4.getMessageID());
        
        // Test Data Message 5: Stored
        Message msg5 = new Message("Ok, I am leaving without you.", "+27838884567");
        msg5.setStatus("Stored");
        msg5.createMessageID();
        msg5.createMessageHash();
        storedMessages.add(msg5);
        messageHashes.add(msg5.getMessageHash());
        messageIDs.add(msg5.getMessageID());
    }
    
    /**
     * 3a. Display sender and recipient of all sent messages
     */
    public static String displayAllSentMessages() {
        StringBuilder result = new StringBuilder("=== ALL SENT MESSAGES ===\n");
        for (Message msg : sentMessages) {
            result.append("To: ").append(msg.getRecipientCellphone())
                  .append(" | Message: ").append(msg.getMessage()).append("\n");
        }
        return result.toString();
    }
    
    /**
     * 3b. Display the longest sent message
     */
    public static String displayLongestMessage() {
        if (sentMessages.isEmpty()) return "No sent messages found.";
        
        Message longest = sentMessages.get(0);
        for (Message msg : sentMessages) {
            if (msg.getMessage().length() > longest.getMessage().length()) {
                longest = msg;
            }
        }
        return "Longest Message: " + longest.getMessage() + 
               " (" + longest.getMessage().length() + " characters)";
    }
    
    /**
     * 3c. Search for message ID and display recipient and message
     */
    public static String searchMessageByID(String searchID) {
        // Search in sent messages
        for (Message msg : sentMessages) {
            if (msg.getMessageID() != null && msg.getMessageID().equals(searchID)) {
                return "Message Found:\nID: " + msg.getMessageID() + 
                       "\nRecipient: " + msg.getRecipientCellphone() + 
                       "\nMessage: " + msg.getMessage();
            }
        }
        // Search in stored messages
        for (Message msg : storedMessages) {
            if (msg.getMessageID() != null && msg.getMessageID().equals(searchID)) {
                return "Message Found (Stored):\nID: " + msg.getMessageID() + 
                       "\nRecipient: " + msg.getRecipientCellphone() + 
                       "\nMessage: " + msg.getMessage();
            }
        }
        return "Message ID not found: " + searchID;
    }
    
    /**
     * 3d. Search all messages for a particular recipient
     */
    public static String searchMessagesByRecipient(String recipient) {
        StringBuilder result = new StringBuilder("Messages for " + recipient + ":\n");
        boolean found = false;
        
        // Check sent messages
        for (Message msg : sentMessages) {
            if (msg.getRecipientCellphone().equals(recipient)) {
                result.append("✓ SENT: ").append(msg.getMessage()).append("\n");
                found = true;
            }
        }
        
        // Check stored messages
        for (Message msg : storedMessages) {
            if (msg.getRecipientCellphone().equals(recipient)) {
                result.append("📁 STORED: ").append(msg.getMessage()).append("\n");
                found = true;
            }
        }
        
        // Check disregarded messages
        for (Message msg : disregardedMessages) {
            if (msg.getRecipientCellphone().equals(recipient)) {
                result.append("❌ DISREGARDED: ").append(msg.getMessage()).append("\n");
                found = true;
            }
        }
        
        if (!found) {
            return "No messages found for recipient: " + recipient;
        }
        return result.toString();
    }
    
    /**
     * 3e. Delete a message using message hash
     */
    public static String deleteMessageByHash(String hashToDelete) {
        // Search in sent messages
        for (Iterator<Message> iterator = sentMessages.iterator(); iterator.hasNext();) {
            Message msg = iterator.next();
            if (msg.getMessageHash() != null && msg.getMessageHash().equals(hashToDelete)) {
                String deletedMessage = msg.getMessage();
                iterator.remove();
                messageHashes.remove(msg.getMessageHash());
                messageIDs.remove(msg.getMessageID());
                return "Message successfully deleted: " + deletedMessage;
            }
        }
        
        // Search in stored messages
        for (Iterator<Message> iterator = storedMessages.iterator(); iterator.hasNext();) {
            Message msg = iterator.next();
            if (msg.getMessageHash() != null && msg.getMessageHash().equals(hashToDelete)) {
                String deletedMessage = msg.getMessage();
                iterator.remove();
                messageHashes.remove(msg.getMessageHash());
                messageIDs.remove(msg.getMessageID());
                return "Stored message successfully deleted: " + deletedMessage;
            }
        }
        
        // Search in disregarded messages
        for (Iterator<Message> iterator = disregardedMessages.iterator(); iterator.hasNext();) {
            Message msg = iterator.next();
            if (msg.getMessageHash() != null && msg.getMessageHash().equals(hashToDelete)) {
                String deletedMessage = msg.getMessage();
                iterator.remove();
                messageHashes.remove(msg.getMessageHash());
                messageIDs.remove(msg.getMessageID());
                return "Disregarded message successfully deleted: " + deletedMessage;
            }
        }
        
        return "Message hash not found: " + hashToDelete;
    }
    
    /**
     * 3f. Display report of all sent messages
     */
    public static String displayFullReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== MESSAGING SYSTEM REPORT ===\n\n");
        
        report.append("SENT MESSAGES:\n");
        report.append("──────────────\n");
        for (Message msg : sentMessages) {
            report.append("Message Hash: ").append(msg.getMessageHash()).append("\n")
                  .append("Recipient: ").append(msg.getRecipientCellphone()).append("\n")
                  .append("Message: ").append(msg.getMessage()).append("\n")
                  .append("─".repeat(40)).append("\n");
        }
        
        report.append("\nSTORED MESSAGES:\n");
        report.append("───────────────\n");
        for (Message msg : storedMessages) {
            report.append("Message Hash: ").append(msg.getMessageHash()).append("\n")
                  .append("Recipient: ").append(msg.getRecipientCellphone()).append("\n")
                  .append("Message: ").append(msg.getMessage()).append("\n")
                  .append("─".repeat(40)).append("\n");
        }
        
        report.append("\nDISREGARDED MESSAGES:\n");
        report.append("──────────────────\n");
        for (Message msg : disregardedMessages) {
            report.append("Message Hash: ").append(msg.getMessageHash()).append("\n")
                  .append("Recipient: ").append(msg.getRecipientCellphone()).append("\n")
                  .append("Message: ").append(msg.getMessage()).append("\n")
                  .append("─".repeat(40)).append("\n");
        }
        
        report.append("\nSTATISTICS:\n");
        report.append("───────────\n");
        report.append("Total Sent: ").append(sentMessages.size()).append("\n");
        report.append("Total Stored: ").append(storedMessages.size()).append("\n");
        report.append("Total Disregarded: ").append(disregardedMessages.size()).append("\n");
        report.append("Total Message Hashes: ").append(messageHashes.size()).append("\n");
        report.append("Total Message IDs: ").append(messageIDs.size()).append("\n");
        
        return report.toString();
    }

    // ========== EXISTING METHODS (Updated for Part 3) ==========
    
    private void initializeMessagesFile() {
        try {
            File file = new File(MESSAGES_FILE);
            if (!file.exists()) {
                Files.write(Paths.get(MESSAGES_FILE), "{\"messages\":[]}".getBytes());
            }
        } catch (IOException e) {
            System.out.println("Error initializing messages file: " + e.getMessage());
        }
    }

    public boolean checkMessageID() {
        return messageID != null && messageID.length() == 10;
    }

    public int checkRecipientCell() {
        if (recipientCellphone == null) return 0;
        if (recipientCellphone.startsWith("+27") && recipientCellphone.length() == 12) {
            return 1; // Valid
        } else {
            return 0; // Invalid
        }
    }

    public String createMessageHash() {
        if (messageID == null) {
            createMessageID();
        }
        
        String firstTwo = messageID.substring(0, 2);
        messageNumber++;
        
        String[] words = message.split(" ");
        String firstWord = words.length > 0 ? words[0].toUpperCase() : "";
        String lastWord = words.length > 1 ? words[words.length - 1].toUpperCase() : firstWord;
        
        this.messageHash = firstTwo + ":" + messageNumber + ":" + firstWord + lastWord;
        return this.messageHash;
    }

    public String SentMessage(String firstName, String lastName) {
        String[] options = {"Send Message", "Disregard Message", "Store Message to send later"};
        int choice = JOptionPane.showOptionDialog(null, 
            "Choose action for message:\n" + message, 
            "Message Action", 
            JOptionPane.DEFAULT_OPTION, 
            JOptionPane.QUESTION_MESSAGE, 
            null, options, options[0]);
        
        switch (choice) {
            case 0: // Send Message
                this.status = "Sent";
                sentMessages.add(this);
                messageIDs.add(this.messageID);
                messageHashes.add(this.messageHash);
                return sendMessage(firstName, lastName);
            case 1: // Disregard Message
                this.status = "Disregarded";
                disregardedMessages.add(this);
                return "Press 0 to delete message.";
            case 2: // Store Message
                this.status = "Stored";
                storedMessages.add(this);
                messageIDs.add(this.messageID);
                messageHashes.add(this.messageHash);
                storeMessage();
                return "Message successfully stored.";
            default:
                return "No action taken.";
        }
    }

    /**
     * This method returns a list of all the messages sent while the program is running.
     */
    public static String printMessages() {
        StringBuilder result = new StringBuilder("=== ALL SENT MESSAGES ===\n");
        for (int i = 0; i < sentMessages.size(); i++) {
            Message msg = sentMessages.get(i);
            result.append("Message ").append(i + 1).append(":\n")
                  .append("MessageID: ").append(msg.getMessageID()).append("\n")
                  .append("Message Hash: ").append(msg.getMessageHash()).append("\n")
                  .append("Recipient: ").append(msg.getRecipientCellphone()).append("\n")
                  .append("Message: ").append(msg.getMessage()).append("\n")
                  .append("---\n");
        }
        return result.toString();
    }

    public int returnTotalMessages() {
        return totalMessages;
    }

    // ========== SUPPORTING METHODS ==========

    public String createMessageID() {
        long id = 1000000000L + random.nextInt(900000000);
        this.messageID = String.valueOf(id);
        return this.messageID;
    }

    public String checkMessageLength() {
        if (message == null || message.length() <= 250) {
            return "Message ready to send.";
        } else {
            int excess = message.length() - 250;
            return "Message exceeds 250 characters by " + excess + ", please reduce size.";
        }
    }

    public String checkRecipientCellWithMessage() {
        int result = checkRecipientCell();
        if (result == 1) {
            return "Cell phone number successfully captured.";
        } else {
            return "Cell phone number is incorrectly formatted or does not contain an international code. Please correct the number and try again.";
        }
    }

    public String sendMessage(String firstName, String lastName) {
        String lengthCheck = checkMessageLength();
        if (!lengthCheck.equals("Message ready to send.")) {
            return lengthCheck;
        }
        
        String recipientCheck = checkRecipientCellWithMessage();
        if (!recipientCheck.equals("Cell phone number successfully captured.")) {
            return recipientCheck;
        }
        
        createMessageID();
        createMessageHash();
        
        if (saveMessageToJSON(firstName, lastName)) {
            totalMessages++;
            return "Message successfully sent.";
        } else {
            return "Failed to save message.";
        }
    }

    public void storeMessage() {
        saveMessageToJSON("Stored", "User");
        JOptionPane.showMessageDialog(null, "Message stored: " + message);
    }

    private boolean saveMessageToJSON(String firstName, String lastName) {
        try {
            String content = new String(Files.readAllBytes(Paths.get(MESSAGES_FILE)));
            String jsonContent = content.trim().isEmpty() ? "{\"messages\":[]}" : content;
            StringBuilder jsonBuilder = new StringBuilder(jsonContent);
            
            if (jsonBuilder.toString().contains("]")) {
                jsonBuilder.deleteCharAt(jsonBuilder.lastIndexOf("]"));
            }
            
            if (!jsonBuilder.toString().endsWith("[")) {
                jsonBuilder.append(",");
            }
            
            String messageJson = String.format(
                "{\"messageID\":\"%s\",\"messageHash\":\"%s\",\"recipient\":\"%s\",\"sender\":\"%s %s\",\"timestamp\":\"%s\",\"message\":\"%s\",\"status\":\"%s\"}",
                messageID, messageHash, recipientCellphone, firstName, lastName, 
                LocalDateTime.now().format(formatter), message.replace("\"", "\\\""), status
            );
            
            jsonBuilder.append(messageJson).append("]}");
            Files.write(Paths.get(MESSAGES_FILE), jsonBuilder.toString().getBytes());
            return true;
            
        } catch (IOException e) {
            System.out.println("Error saving message to JSON: " + e.getMessage());
            return false;
        }
    }

    public static String viewAllMessages() {
        try {
            String content = new String(Files.readAllBytes(Paths.get(MESSAGES_FILE)));
            return content;
        } catch (IOException e) {
            return "Error reading messages: " + e.getMessage();
        }
    }

    // ========== GETTERS & SETTERS ==========
    public String getMessageID() { return messageID; }
    public String getMessageHash() { return messageHash; }
    public String getMessage() { return message; }
    public String getRecipientCellphone() { return recipientCellphone; }
    public String getStatus() { return status; }
    public void setMessage(String message) { this.message = message; }
    public void setRecipientCellphone(String recipientCellphone) { this.recipientCellphone = recipientCellphone; }
    public void setStatus(String status) { this.status = status; }
    
    // ========== PART 3 ARRAY GETTERS ==========
    public static List<Message> getSentMessages() { return sentMessages; }
    public static List<Message> getDisregardedMessages() { return disregardedMessages; }
    public static List<Message> getStoredMessages() { return storedMessages; }
    public static List<String> getMessageHashes() { return messageHashes; }
    public static List<String> getMessageIDs() { return messageIDs; }
}