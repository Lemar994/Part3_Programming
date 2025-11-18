package login.and.registration;

import javax.swing.JOptionPane;

public class ChatApplication {
    private Login currentUser;
    private int messageLimit;
    private int messagesSent = 0;

    public ChatApplication(Login user) {
        this.currentUser = user;
        startChatApplication();
    }

    private void startChatApplication() {
        // Safe welcome message
        String firstName = currentUser != null ? currentUser.getFirstName() : "User";
        JOptionPane.showMessageDialog(null, "Welcome to QuickChat, " + firstName + "!");
        
        // Get message limit from user
        setMessageLimit();
        
        // Main menu loop
        boolean running = true;
        while (running && messagesSent < messageLimit) {
            running = displayMainMenu();
        }
        
        if (messagesSent >= messageLimit) {
            JOptionPane.showMessageDialog(null, 
                "You have reached your message limit of " + messageLimit + " messages. Application closing.");
        }
    }

    private void setMessageLimit() {
        String limitInput = JOptionPane.showInputDialog("How many messages do you wish to enter?");
        try {
            messageLimit = Integer.parseInt(limitInput);
            if (messageLimit <= 0) {
                JOptionPane.showMessageDialog(null, "Please enter a positive number. Setting default limit to 5 messages.");
                messageLimit = 5;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Invalid number. Setting default limit to 5 messages.");
            messageLimit = 5;
        }
    }

    private boolean displayMainMenu() {
        String[] options = {"Send Messages", "Show recently sent messages", "Advanced Messaging Features", "Quit"};
        int choice = JOptionPane.showOptionDialog(null,
            "Please choose an option:\n(Messages sent: " + messagesSent + "/" + messageLimit + ")",
            "QuickChat Menu",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null, options, options[0]);

        switch (choice) {
            case 0: // Send Messages
                if (messagesSent < messageLimit) {
                    sendMessage();
                } else {
                    JOptionPane.showMessageDialog(null, 
                        "You have reached your message limit of " + messageLimit + " messages.");
                }
                return true;
            case 1: // Show recently sent messages
                showRecentMessages();
                return true;
            case 2: // Advanced Messaging Features (Part 3)
                showAdvancedFeatures();
                return true;
            case 3: // Quit
            case -1: // Closed dialog
                JOptionPane.showMessageDialog(null, "Thank you for using QuickChat!");
                return false;
            default:
                return true;
        }
    }

    private void sendMessage() {
        // Get message details
        String recipient = JOptionPane.showInputDialog("Enter recipient cellphone number (+27XXXXXXXXX):");
        if (recipient == null || recipient.trim().isEmpty()) return;
        
        String messageText = JOptionPane.showInputDialog("Enter your message (max 250 characters):");
        if (messageText == null || messageText.trim().isEmpty()) return;

        // Create and validate message
        Message message = new Message(messageText.trim(), recipient.trim());
        
        // Use SentMessage for user choice
        String result = message.SentMessage(currentUser.getFirstName(), currentUser.getLastName());
        
        handleMessageResult(message, result);
    }

    private void handleMessageResult(Message message, String result) {
        if (result.equals("Message successfully sent.")) {
            messagesSent++;
            
            String details = "✅ Message Sent Successfully!\n\n" +
                           "Message Details:\n" +
                           "• MessageID: " + message.getMessageID() + "\n" +
                           "• Message Hash: " + message.getMessageHash() + "\n" +
                           "• Recipient: " + message.getRecipientCellphone() + "\n" +
                           "• Message: " + message.getMessage() + "\n\n" +
                           "Total messages sent: " + message.returnTotalMessages() + "\n" +
                           "Your remaining messages: " + (messageLimit - messagesSent);
            
            JOptionPane.showMessageDialog(null, details);
        } else if (result.equals("Message successfully stored.")) {
            JOptionPane.showMessageDialog(null, "📁 Message stored for later sending.");
        } else if (result.contains("Press 0 to delete message")) {
            JOptionPane.showMessageDialog(null, "🗑️ Message disregarded.");
        } else {
            JOptionPane.showMessageDialog(null, "❌ " + result);
        }
    }

    private void showRecentMessages() {
        String recentMessages = Message.printMessages();
        JOptionPane.showMessageDialog(null, recentMessages);
    }

    // ========== PART 3 ADVANCED FEATURES ==========
    
    private void showAdvancedFeatures() {
        boolean inAdvancedMenu = true;
        
        while (inAdvancedMenu) {
            String[] advancedOptions = {
                "Populate Test Data",           // Load the 5 test messages
                "View All Sent Messages",       // 3a
                "Find Longest Message",         // 3b  
                "Search Message by ID",         // 3c
                "Search Messages by Recipient", // 3d
                "Delete Message by Hash",       // 3e
                "Display Full Report",          // 3f
                "Back to Main Menu"
            };
            
            int choice = JOptionPane.showOptionDialog(null,
                "=== ADVANCED MESSAGING FEATURES ===\n\n" +
                "Manage your messages with powerful search and reporting tools.",
                "Advanced Features",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null, advancedOptions, advancedOptions[0]);

            switch (choice) {
                case 0: populateTestData(); break;
                case 1: displayAllSentMessages(); break;
                case 2: displayLongestMessage(); break;
                case 3: searchMessageByID(); break;
                case 4: searchMessagesByRecipient(); break;
                case 5: deleteMessageByHash(); break;
                case 6: displayFullReport(); break;
                case 7: // Back to Main Menu
                case -1: // Closed dialog
                    inAdvancedMenu = false;
                    break;
            }
        }
    }

    private void populateTestData() {
        Message.populateTestData();
        JOptionPane.showMessageDialog(null, 
            "✅ Test data populated successfully!\n\n" +
            "Loaded 5 test messages:\n" +
            "• 2 Sent messages\n" +
            "• 2 Stored messages\n" +
            "• 1 Disregarded message\n\n" +
            "You can now use all advanced features with the test data.");
    }

    private void displayAllSentMessages() {
        String result = Message.displayAllSentMessages();
        JOptionPane.showMessageDialog(null, result);
    }

    private void displayLongestMessage() {
        String result = Message.displayLongestMessage();
        JOptionPane.showMessageDialog(null, result);
    }

    private void searchMessageByID() {
        String searchID = JOptionPane.showInputDialog("Enter Message ID to search:");
        if (searchID != null && !searchID.trim().isEmpty()) {
            String result = Message.searchMessageByID(searchID.trim());
            JOptionPane.showMessageDialog(null, result);
        } else {
            JOptionPane.showMessageDialog(null, "❌ Please enter a valid Message ID.");
        }
    }

    private void searchMessagesByRecipient() {
        String recipient = JOptionPane.showInputDialog("Enter recipient cellphone number to search:");
        if (recipient != null && !recipient.trim().isEmpty()) {
            String result = Message.searchMessagesByRecipient(recipient.trim());
            JOptionPane.showMessageDialog(null, result);
        } else {
            JOptionPane.showMessageDialog(null, "❌ Please enter a valid recipient number.");
        }
    }

    private void deleteMessageByHash() {
        String hash = JOptionPane.showInputDialog("Enter Message Hash to delete:");
        if (hash != null && !hash.trim().isEmpty()) {
            int confirm = JOptionPane.showConfirmDialog(null, 
                "Are you sure you want to delete the message with hash:\n" + hash + "?",
                "Confirm Deletion",
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                String result = Message.deleteMessageByHash(hash.trim());
                JOptionPane.showMessageDialog(null, result);
            }
        } else {
            JOptionPane.showMessageDialog(null, "❌ Please enter a valid Message Hash.");
        }
    }

    private void displayFullReport() {
        String report = Message.displayFullReport();
        
        // Fixed the HTML display
        JOptionPane.showMessageDialog(null, 
            "<html><body style='width: 400px; font-family: monospace;'>" + 
            report.replace("\n", "<br>") + 
            "</body></html>",
            "Messaging System Report",
            JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        // For testing without login
        Login testUser = new Login("Test", "User", "te_st", "Password1@", "+27831234567");
        new ChatApplication(testUser);
    }
}