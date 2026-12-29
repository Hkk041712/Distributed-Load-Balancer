
package com.distributed.loadbalancer.client;

import com.distributed.loadbalancer.servers.rmi.RemoteTextService;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class TextClient {

    private static final String[] OPERATIONS = {
            "UPPERCASE",
            "LOWERCASE",
            "REVERSE",
            "WORD_COUNT",
            "CHAR_COUNT",
            "TOTAL_CHAR_COUNT",
            "VOWEL_COUNT",
            "CONSONANT_COUNT",
            "PALINDROME",
            "TRIM",
            "REPLACE_SPACES",
            "SENTENCE_COUNT",
            "LONGEST_WORD",
            "TITLE_CASE",
            "CHAR_FREQUENCY"
    };

    public static void main(String[] args) {

        if (args.length > 2) {
            System.out.println("Usage: java TextClient [host] [registryPort]");
            return;
        }

        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port;

        try {
            port = args.length > 1 ? Integer.parseInt(args[1]) : 1099;
        } catch (NumberFormatException e) {
            System.out.println("Invalid registry port.");
            return;
        }

        if (port < 1 || port > 65535) {
            System.out.println("Registry port must be between 1 and 65535.");
            return;
        }

        try {
            Registry registry = LocateRegistry.getRegistry(host, port);

            RemoteTextService service =
                    (RemoteTextService) registry.lookup("TextService");

            System.out.println("Connected to RMI Text Server.");

            try (Scanner scanner = new Scanner(System.in)) {

                boolean running = true;

                while (running) {

                    displayOperations();

                    System.out.print("\nChoose an operation (1-15): ");
                    String choice = scanner.nextLine().trim();

                    if (isExitCommand(choice)) {
                        break;
                    }

                    int operationNumber;

                    try {
                        operationNumber = Integer.parseInt(choice);
                    } catch (NumberFormatException e) {
                        System.out.println(
                                "Invalid choice. Enter a number from 1 to 15."
                        );
                        continue;
                    }

                    if (operationNumber < 1 || operationNumber > 15) {
                        System.out.println(
                                "Please choose a number from 1 to 15."
                        );
                        continue;
                    }

                    String operation = OPERATIONS[operationNumber - 1];

                    System.out.print("Enter your text: ");
                    String input = scanner.nextLine();

                    if (isExitCommand(input.trim())) {
                        break;
                    }

                    try {
                        String result = service.processText(operation, input);

                        System.out.println("\nOperation: " + operation);
                        System.out.println("Input: " + input);
                        System.out.println("Result: " + result);

                    } catch (RemoteException e) {
                        System.out.println(
                                "Request failed: " + e.getMessage()
                        );
                        System.out.println("RMI Server connection lost.");
                        break;
                    }

                    System.out.println();
                    running = askToContinue(scanner);
                }
            }

            System.out.println("Text Client terminated.");

        } catch (NotBoundException e) {
            System.out.println(
                    "TextService was not found. Start the RMI Server."
            );

        } catch (RemoteException e) {
            System.out.println(
                    "Cannot connect to RMI Server: " + e.getMessage()
            );
        }
    }

    private static void displayOperations() {

        System.out.println("==================================");
        System.out.println("       TEXT PROCESSING MENU");
        System.out.println("==================================");

        for (int i = 0; i < OPERATIONS.length; i++) {
            System.out.println((i + 1) + ") " + OPERATIONS[i]);
        }

        System.out.println("----------------------------------");
        System.out.println("Type exit, end, or done to quit.");
    }

    private static boolean askToContinue(Scanner scanner) {

        while (true) {
            System.out.print("Do you want to continue? (yes/no): ");

            String answer = scanner.nextLine().trim();

            if (answer.equalsIgnoreCase("yes")
                    || answer.equalsIgnoreCase("y")) {
                return true;
            }

            if (answer.equalsIgnoreCase("no")
                    || answer.equalsIgnoreCase("n")
                    || isExitCommand(answer)) {
                return false;
            }

            System.out.println(
                    "Invalid answer. Please enter yes or no."
            );
        }
    }

    private static boolean isExitCommand(String input) {

        return input.equalsIgnoreCase("exit")
                || input.equalsIgnoreCase("end")
                || input.equalsIgnoreCase("done");
    }
}
