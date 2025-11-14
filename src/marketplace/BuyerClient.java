package marketplace;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.UnknownHostException;

/**
 * The main client application for the Food Marketplace.
 * This program connects to the SellerServer and allows a user to interact with the market.
 * It uses a two-threaded approach:
 * 1. The main thread handles user input from the console and sends it to the server.
 * 2. A separate 'ServerListener' thread continuously listens for and displays messages from the server.
 */
public class BuyerClient {

    public static void main(String[] args) {
        System.out.println("Starting Buyer Client...");

        // Use a try-with-resources block to ensure the socket is always closed.
        try (Socket socket = new Socket(Config.SERVER_HOST, Config.SERVER_PORT)) {
            
            System.out.println("Successfully connected to the marketplace server.");

            // Create a writer to send messages to the server.
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            
            // Create a reader for user input from the console.
            BufferedReader consoleReader = new BufferedReader(new InputStreamReader(System.in));

            // Create and start the thread that will listen for server messages.
            ServerListener listener = new ServerListener(socket);
            listener.start();
            
            System.out.println("\nWelcome! Enter commands to interact with the market.");
            System.out.println("Available commands: 'list', 'buy <quantity>', or 'quit' to exit.");
            System.out.print("Enter command: ");

            String userInput;
            // The main thread's loop: read from console, send to server.
            while ((userInput = consoleReader.readLine()) != null) {
                out.println(userInput);
                
                // If the user types 'quit', break the loop and end the program.
                if ("quit".equalsIgnoreCase(userInput)) {
                    break;
                }
                System.out.print("Enter command: ");
            }

            // The loop has ended, so we can stop the listener thread.
            // interrupt() is a clean way to signal a thread to stop.
            listener.interrupt();
            
        } catch (UnknownHostException ex) {
            System.err.println("Server not found at " + Config.SERVER_HOST + ". Is the server running?");
        } catch (IOException ex) {
            System.err.println("I/O error: Could not connect to the server. " + ex.getMessage());
        } finally {
            System.out.println("You have been disconnected from the server.");
        }
    }
}