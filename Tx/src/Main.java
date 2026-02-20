
//Package
import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;


public class Main {
    //The main method independent of the main in the project (Rx)
    public static void main(String[] args) {
        try {
            // 1. Create Server Socket
            ServerSocket welcomeSocket = new ServerSocket(6789); // Listen on port 6789
            System.out.println("Server started on port 6789");
            System.out.println("Waiting for client connection...");

            while (true) { // Run indefinitely
                try {
                    // 2. Accept client connection
                    Socket connectionSocket = welcomeSocket.accept();
                    System.out.println("Client connected from " + connectionSocket.getInetAddress());

                    // 3. Set up input and output streams
                    BufferedReader inFromClient = new BufferedReader(new InputStreamReader(connectionSocket.getInputStream()));
                    DataOutputStream outToClient = new DataOutputStream(connectionSocket.getOutputStream());

                    // Read the count of numbers first
                    int count = Integer.parseInt(inFromClient.readLine());
                    System.out.println("Expecting " + count + " numbers from client");

                    // Read all numbers
                    List<Double> numbers = new ArrayList<>();
                    for (int i = 0; i < count; i++) {
                        double num = Double.parseDouble(inFromClient.readLine());
                        numbers.add(num);
                    }
                    System.out.println("Received numbers: " + numbers);

                    // Compute statistics
                    double sum = 0;
                    // Initialize max and min with first number if list is not empty
                    double max = numbers.isEmpty() ? 0 : numbers.get(0); // Handle empty list case
                    double min = numbers.isEmpty() ? 0 : numbers.get(0);

                    // Calculate sum, max, and min
                    for (Double num : numbers) { // Unboxing Double to double
                        sum += num; // Accumulate sum
                        // Update max and min
                        if (num > max) max = num;
                        if (num < min) min = num;
                    }

                    double average = numbers.isEmpty() ? 0 : sum / numbers.size(); // Handle empty list case

                    // Send results back to client
                    outToClient.writeBytes(String.format("%.2f\n", sum)); // Send sum
                    outToClient.writeBytes(String.format("%.2f\n", average)); // Send average
                    outToClient.writeBytes(String.format("%.2f\n", max)); // Send max
                    outToClient.writeBytes(String.format("%.2f\n", min)); // Send min

                    System.out.println("Sent results to client:");
                    System.out.println("Sum: " + sum);
                    System.out.println("Average: " + average);
                    System.out.println("Maximum: " + max);
                    System.out.println("Minimum: " + min);

                    // 5. Close the connection socket
                    connectionSocket.close();
                    System.out.println("Client disconnected\n");
                } catch (IOException | NumberFormatException e) {
                    System.err.println("Error handling client: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("Could not listen on port 6789");
            e.printStackTrace();
        }
    }
}