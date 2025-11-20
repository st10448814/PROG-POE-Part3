package chatapp;

import java.util.Scanner;
import javax.swing.JOptionPane;

public class chatapp {
    public static void main(String[] args) {
        // NOTE: This Main handles a simple register -> login -> messaging flow
        // It is interactive. Unit tests do NOT execute Main; tests call Message methods directly.
        try (Scanner scanner = new Scanner(System.in)) {
            // For continuity from Part 1, we ask the user to register first (only if needed)
            System.out.println("=== Registration ===");
            System.out.print("Enter username: ");
            String username = scanner.nextLine();
            System.out.print("Enter password: ");
            String password = scanner.nextLine();
            System.out.print("Enter first name: ");
            String firstName = scanner.nextLine();
            System.out.print("Enter last name: ");
            String lastName = scanner.nextLine();
            System.out.print("Enter cell number (+countrycode...): ");
            String cell = scanner.nextLine();

            // Build Login object and register
            Login login = new Login(username, password, firstName, lastName, cell);
            String regMsg = login.registerUser();
            System.out.println(regMsg);

            // Login prompt
            System.out.println("\n=== Login ===");
            System.out.print("Enter username: ");
            String lUser = scanner.nextLine();
            System.out.print("Enter password: ");
            String lPass = scanner.nextLine();

            boolean isLoggedIn = login.loginUser(lUser, lPass);
            System.out.println(login.returnLoginStatus(lUser, lPass));

            if (!isLoggedIn) {
                System.out.println("You must login successfully to use QuickChat. Exiting.");
                return;
            }

            // Part 2 begins here
            System.out.println("\nWelcome to QuickChat."); // EXACT string required by brief

            // Number of messages user wants to enter
            System.out.print("How many messages would you like to enter?: ");
            int maxMessages = 0;
            try {
                maxMessages = Integer.parseInt(scanner.nextLine());
                if (maxMessages < 1) maxMessages = 1;
            } catch (NumberFormatException e) {
                maxMessages = 1;
            }

            int enteredMessages = 0;

            mainLoop:
            while (true) {
                System.out.println("\nChoose an option:");
                System.out.println("1) Send Messages");
                System.out.println("2) Show recently sent messages");
                System.out.println("3) Quit");
                System.out.print("Enter choice: ");
                String choiceStr = scanner.nextLine();
                int choice = 0;
                try {
                    choice = Integer.parseInt(choiceStr);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid choice. Try again.");
                    continue;
                }

                switch (choice) {
                    case 1 -> {
                        if (enteredMessages >= maxMessages) {
                            System.out.println("You have reached the number of messages you set at the start.");
                            break;
                        }
                        // allow the user to enter messages until limit reached
                        while (enteredMessages < maxMessages) {
                            System.out.print("\nEnter recipient number (include international code e.g. +2771...): ");
                            String recipient = scanner.nextLine();

                            System.out.print("Enter message text: ");
                            String text = scanner.nextLine();

                            Message msg = new Message(recipient, text);
                            // Validate message length
                            String lengthValidation = msg.validateMessageLength();
                            System.out.println(lengthValidation);
                            if (!lengthValidation.equals("Message ready to send.")) {
                                // do not increment enteredMessages, allow user to re-enter if they want
                                System.out.println("Please re-enter the message.");
                                continue;
                            }

                            // Ask user what to do with the message
                            System.out.println("Choose an option for the message:");
                            System.out.println("1) Send Message");
                            System.out.println("2) Disregard Message");
                            System.out.println("3) Store Message to send later");
                            System.out.print("Enter choice: ");
                            int actionChoice = 0;
                            try {
                                actionChoice = Integer.parseInt(scanner.nextLine());
                            } catch (NumberFormatException e) {
                                System.out.println("Invalid option, message disregarded.");
                                actionChoice = 2;
                            }

                            String actionResult = msg.SentMessage(actionChoice);
                            System.out.println(actionResult);

                            if (actionChoice == 1) {
                                // Display full details using JOptionPane (spec)
                                JOptionPane.showMessageDialog(null, msg.getDisplayString());
                            } else if (actionChoice == 3) {
                                System.out.println("Message stored to messages.json.");
                            } // for disregard, actionResult already printed

                            enteredMessages++;
                            if (enteredMessages >= maxMessages) {
                                System.out.println("You have entered the maximum number of messages.");
                                break;
                            }

                            // ask whether to send more messages now or return to menu
                            System.out.print("Do you want to enter another message now? (y/n): ");
                            String cont = scanner.nextLine();
                            if (!cont.equalsIgnoreCase("y")) break;
                        }
                        // show total sent messages so far
                        System.out.println("Total messages sent this session: " + Message.returnTotalMessagess());
                    }

                    case 2 -> // feature still in development
                        System.out.println("Coming Soon.");

                    case 3 -> {
                        System.out.println("Exiting QuickChat.");
                        break mainLoop;
                    }

                    default -> System.out.println("Invalid option.");
                }
            } // end main loop

            // Final totals
            System.out.println("Total messages sent during program: " + Message.returnTotalMessagess());
        }
    }
}


