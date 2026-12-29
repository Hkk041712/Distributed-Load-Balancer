
package com.distributed.loadbalancer.client;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.UUID;

public class FileClient {

    private static final int TOTAL_FILES = 10;

    public static void main(String[] args) {

        if (args.length > 2) {
            System.out.println("Usage: java FileClient [host] [port]");
            return;
        }

        String host = args.length > 0 ? args[0] : "127.0.0.1";
        int port;

        try {
            port = args.length > 1 ? Integer.parseInt(args[1]) : 8080;
        } catch (NumberFormatException e) {
            System.out.println("Invalid server port.");
            return;
        }

        if (port < 1 || port > 65535) {
            System.out.println("Server port must be between 1 and 65535.");
            return;
        }

        URI endpoint = URI.create(
                "http://" + host + ":" + port + "/api/files/analyze"
        );

        HttpClient client = HttpClient.newHttpClient();

        try (Scanner scanner = new Scanner(System.in)) {

            System.out.println("Connected to REST File Server.");

            boolean running = true;

            while (running) {

                displayFiles();

                System.out.print("\nChoose a file (1-10): ");
                String choice = scanner.nextLine().trim();

                if (isExitCommand(choice)) {
                    break;
                }

                int fileNumber;

                try {
                    fileNumber = Integer.parseInt(choice);
                } catch (NumberFormatException e) {
                    System.out.println(
                            "Invalid choice. Enter a number from 1 to 10."
                    );
                    continue;
                }

                if (fileNumber < 1 || fileNumber > TOTAL_FILES) {
                    System.out.println(
                            "Please choose a number from 1 to 10."
                    );
                    continue;
                }

                Path file = Path.of("file" + fileNumber + ".txt");

                if (!Files.exists(file) || !Files.isRegularFile(file)) {
                    System.out.println(
                            "File not found: " + file.getFileName()
                    );
                    System.out.println(
                            "Create the file in the project root folder."
                    );
                    continue;
                }

                try {
                    System.out.println(
                            "\nAnalyzing " + file.getFileName() + "..."
                    );

                    sendFile(client, endpoint, file);

                    System.out.println(
                            "\nFile processed successfully."
                    );

                    System.out.println();
                    running = askToContinue(scanner);

                } catch (ConnectException e) {
                    System.out.println("Cannot connect to REST Server.");
                    System.out.println(
                            "Make sure the REST Server is running on port "
                                    + port + "."
                    );

                } catch (IOException e) {
                    System.out.println(
                            "File processing failed: " + e.getMessage()
                    );

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Request interrupted.");
                    running = false;
                }
            }

            System.out.println("File Client terminated.");
        }
    }

    private static void displayFiles() {

        System.out.println("==================================");
        System.out.println("          FILE OPTIONS");
        System.out.println("==================================");

        for (int i = 1; i <= TOTAL_FILES; i++) {
            System.out.println(i + ") file" + i + ".txt");
        }

        System.out.println("----------------------------------");
        System.out.println("Type exit, end, or done to quit.");
    }

    private static void sendFile(
            HttpClient client,
            URI endpoint,
            Path file
    ) throws IOException, InterruptedException {

        String boundary = UUID.randomUUID().toString();

        byte[] fileContent = Files.readAllBytes(file);

        String fileName = file.getFileName().toString()
                .replace("\"", "_");

        String header =
                "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"file\"; filename=\""
                + fileName + "\"\r\n"
                + "Content-Type: application/octet-stream\r\n\r\n";

        String footer = "\r\n--" + boundary + "--\r\n";

        byte[] headerBytes = header.getBytes(StandardCharsets.UTF_8);
        byte[] footerBytes = footer.getBytes(StandardCharsets.UTF_8);

        byte[] body = new byte[
                headerBytes.length + fileContent.length + footerBytes.length
        ];

        System.arraycopy(
                headerBytes, 0, body, 0, headerBytes.length
        );

        System.arraycopy(
                fileContent, 0, body,
                headerBytes.length, fileContent.length
        );

        System.arraycopy(
                footerBytes, 0, body,
                headerBytes.length + fileContent.length,
                footerBytes.length
        );

        HttpRequest request = HttpRequest.newBuilder(endpoint)
                .header(
                        "Content-Type",
                        "multipart/form-data; boundary=" + boundary
                )
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofByteArray(body))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        System.out.println(
                "POST " + endpoint.getPath()
                        + " -> " + response.statusCode()
        );

if (!response.body().isEmpty()) {
    System.out.println("\n========== FILE ANALYSIS RESULT ==========");
    System.out.println(prettyPrintJson(response.body()));
    System.out.println("==========================================");
}

        if (response.statusCode() == 503) {
            throw new IOException(
                    "REST Server is full. Try again later."
            );
        }

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Expected HTTP 200, received "
                            + response.statusCode()
            );
        }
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

    private static String prettyPrintJson(String json) {

    StringBuilder result = new StringBuilder();
    int indent = 0;
    boolean inQuotes = false;
    boolean escaped = false;

    for (int i = 0; i < json.length(); i++) {

        char current = json.charAt(i);

        if (escaped) {
            result.append(current);
            escaped = false;
            continue;
        }

        if (current == '\\' && inQuotes) {
            result.append(current);
            escaped = true;
            continue;
        }

        if (current == '"') {
            inQuotes = !inQuotes;
            result.append(current);
            continue;
        }

        if (inQuotes) {
            result.append(current);
            continue;
        }

        switch (current) {

            case '{':
            case '[':
                result.append(current);
                indent++;
                result.append("\n");
                appendIndent(result, indent);
                break;

            case '}':
            case ']':
                indent--;
                result.append("\n");
                appendIndent(result, indent);
                result.append(current);
                break;

            case ',':
                result.append(current);
                result.append("\n");
                appendIndent(result, indent);
                break;

            case ':':
                result.append(": ");
                break;

            default:
                if (!Character.isWhitespace(current)) {
                    result.append(current);
                }
        }
    }

    return result.toString();
}

private static void appendIndent(StringBuilder result, int indent) {

    for (int i = 0; i < indent; i++) {
        result.append("    ");
    }
}
}
