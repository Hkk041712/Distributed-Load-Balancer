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
import java.net.Socket;

public class RPCClient implements AutoCloseable {

    private final Socket socket;
    private final BufferedReader input;
    private final BufferedWriter output;

    public RPCClient(String host, int port) throws IOException {

        socket = new Socket(host, port);
        input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        output = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream()));
        System.out.println("Connected to RPC server: " + host + ":" + port);
    }

    // Remote procedure call
    public String call(String method, String... params) throws IOException {
        // Build request
        StringBuilder request = new StringBuilder(method);
        for (String param : params) {
            request.append("|").append(param);
        }

        // Send request
        output.write(request.toString());
        output.newLine();
        output.flush();
        // Receive response
        String response = input.readLine();
        if (response == null) {
            throw new IOException("Server disconnected");
        }

        // Process response
        if (response.startsWith("SUCCESS|")) {
            return response.substring(8);
        } else if (response.startsWith("ERROR|")) {
            throw new RuntimeException(response.substring(6));
        } else {
            throw new IOException("Invalid server response: " + response);
        }
    }

    @Override
    public void close() throws IOException {
        input.close();
        output.close();
        socket.close();
    }
}
