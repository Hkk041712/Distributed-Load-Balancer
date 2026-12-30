/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package rpcproject;

/**
 *
 * @author user
 */

import java.util.Scanner;

public class ClientMain {

    public static void main(String[] args){

        String host = "127.0.0.1";
        int port = 5050;
        Scanner scanner = new Scanner(System.in);

        try (RPCClient client = new RPCClient(host, port)){
            boolean running = true;
            
            while (running) {
                displayMenu();
                System.out.print("Select an operation (0-12): ");
                String choice = scanner.nextLine().trim();
                String method = "";
                String[] params = new String[0];
                
                try {
                    switch (choice) {
                        case "1":
                            method = "fibonacci";
                            params = readParameters(scanner, "Enter N: ");
                            break;

                        case "2":
                            method = "isPrime";
                            params = readParameters(scanner, "Enter a number: ");
                            break;

                        case "3":
                            method = "primesUpTo";
                            params = readParameters(scanner, "Find prime numbers up to: ");
                            break;

                        case "4":
                            method = "factorial";
                            params = readParameters(scanner, "Enter N: ");
                            break;

                        case "5":
                            method = "gcd";
                            params = readParameters(scanner, "Enter two numbers separated by a space: ", 2);
                            break;

                        case "6":
                            method = "lcm";
                            params = readParameters(scanner, "Enter two numbers separated by a space: ", 2);
                            break;

                        case "7":
                            method = "power";
                            params = readParameters(scanner, "Enter base and exponent separated by a space: ", 2);
                            break;

                        case "8":
                            method = "squareRoot";
                            params = readParameters(scanner, "Enter a number: ");
                            break;

                        case "9":
                            method = "sum";
                            params = readParameters(scanner, "Enter numbers separated by spaces: ");
                            break;

                        case "10":
                            method = "average";
                            params = readParameters(scanner, "Enter numbers separated by spaces: ");
                            break;

                        case "11":
                            method = "isEven";
                            params = readParameters(scanner, "Enter a number: ");
                            break;

                        case "12":
                            method = "isOdd";
                            params = readParameters(scanner, "Enter a number: ");
                            break;

                        case "0":
                            running = false;
                            System.out.println("\nDisconnecting from RPC server...");
                            continue;

                        default:
                            System.out.println("\nInvalid choice! Select 0-12.\n");
                            continue;
                    }

                    // Send the request to the RPC server
                    System.out.println("\nSending request to server...");
                    String result = client.call(method, params);

                    System.out.println("\n========== RESULT ==========");
                    System.out.println("Operation: " + method);
                    System.out.println("Result: " + result);
                    System.out.println("============================\n");

                } catch (NumberFormatException e){
                    System.out.println("\nInvalid input! Please enter valid numbers.\n");
                } catch (IllegalArgumentException e){
                    System.out.println("\nInvalid parameters: " + e.getMessage() + "\n");
                } catch (Exception e){
                    System.out.println("\nRPC Error: " + e.getMessage() + "\n");
                }
            }
            
        } catch (Exception e){
            System.out.println("Could not connect to RPC server: " + e.getMessage());
        }
        System.out.println("Client terminated.");
    }

    // Display available mathematical operations
    private static void displayMenu(){
        System.out.println("\n==================================");
        System.out.println("       MATH RPC CLIENT");
        System.out.println("==================================");
        System.out.println("1.  Fibonacci");
        System.out.println("2.  Check Prime Number");
        System.out.println("3.  Find Prime Numbers Up To N");
        System.out.println("4.  Factorial");
        System.out.println("5.  Greatest Common Divisor (GCD)");
        System.out.println("6.  Least Common Multiple (LCM)");
        System.out.println("7.  Power");
        System.out.println("8.  Square Root");
        System.out.println("9.  Sum");
        System.out.println("10. Average");
        System.out.println("11. Check Even");
        System.out.println("12. Check Odd");
        System.out.println("----------------------------------");
        System.out.println("0.  Exit");
        System.out.println("==================================");
    }

    // Read a single parameter
    private static String[] readParameters(Scanner scanner,String message){
        System.out.print(message);
        String input = scanner.nextLine().trim();
        if (input.isEmpty()) {
            throw new IllegalArgumentException("Parameter cannot be empty.");
        }
        return input.split("\\s+");
    }

    // Read an exact number of parameters
    private static String[] readParameters(Scanner scanner,String message,int expectedCount) {
        String[] params = readParameters(scanner, message);
        if (params.length != expectedCount) {
            throw new IllegalArgumentException("You must enter exactly " + expectedCount + " parameters.");
        }
        return params;
    }
}

