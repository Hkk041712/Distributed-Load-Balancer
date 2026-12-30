/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package rpcproject;

/**
 *
 * @author user
 */

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class RPCServer {

    private static final int PORT = 5050;

    private final MathService mathService = new MathService();

    public void startServer(){

        System.out.println("================================");
        System.out.println("       MATH RPC SERVER");
        System.out.println("================================");

        try (ServerSocket serverSocket = new ServerSocket(PORT)){

            System.out.println("Server started on port " + PORT);
            System.out.println("Waiting for clients...");

            while (true){
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected: " + clientSocket.getInetAddress());

                // Create a new thread for each client
                Thread clientThread = new Thread(() -> handleClient(clientSocket));
                clientThread.start();
            }
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    private void handleClient(Socket socket) {
        try (
            Socket client = socket;
            BufferedReader input = new BufferedReader(new InputStreamReader(client.getInputStream()));
            BufferedWriter output = new BufferedWriter(new OutputStreamWriter(client.getOutputStream()))
        ) {
            String request;
            
            while ((request = input.readLine()) != null) {
                System.out.println("Request received: " + request);
                try {
                    String[] parts = request.split("\\|", -1);
                    if (parts.length < 1 || parts[0].isEmpty()) {
                        throw new IllegalArgumentException("Invalid request format");
                    }

                    String method = parts[0];
                    String[] params = new String[parts.length - 1];
                    System.arraycopy(parts, 1, params, 0, params.length);

                    String result = mathService.execute(method, params);

                    output.write("SUCCESS|" + result);
                    output.newLine();
                    output.flush();
                    System.out.println("Result sent: " + result);

                } catch (Exception e) {

                    output.write("ERROR|" + e.getMessage());
                    output.newLine();
                    output.flush();
                    System.out.println("Request error: " + e.getMessage());
                }
            }

        } catch (IOException e) {
            System.out.println("Client disconnected: " + e.getMessage());
        } finally {
            System.out.println("Client connection closed.");
        }
    }

    public static void main(String[] args) {
        new RPCServer().startServer();
    }
}
