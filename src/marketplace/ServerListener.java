package marketplace;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

/**
 * A simple, dedicated thread for the client.
 * Its sole purpose is to continuously listen for messages sent from the server
 * and print them to the user's console.
 */
public class ServerListener extends Thread {

    private final BufferedReader in;

    /**
     * Constructor for the ServerListener.
     * @param socket The client's socket connection to the server.
     * @throws IOException If the input stream cannot be retrieved from the socket.
     */
    public ServerListener(Socket socket) throws IOException {
        // Create a single reader that will be used for the lifetime of this thread.
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    /**
     * The main execution loop for the listener thread.
     */
    public void run() {
        try {
            String serverMessage;
            // Loop indefinitely, waiting for messages from the server.
            // The isInterrupted() check allows for a clean shutdown.
            while (!Thread.currentThread().isInterrupted()) {
                // The readLine() method is a blocking call. The thread will wait here
                // until the server sends a complete line of text.
                serverMessage = in.readLine();

                if (serverMessage == null) {
                    // The server has closed the connection. Break the loop.
                    break;
                }

                // Print the received message for the user to see.
                System.out.println("\n<-- MESSAGE FROM SERVER: " + serverMessage);
                System.out.print("Enter command: "); // Re-display the user prompt for a better UX.
            }
        } catch (IOException e) {
            // This exception is expected when the main BuyerClient thread closes the socket.
            // We can treat it as a signal to terminate this thread.
            System.out.println("You have been disconnected from the server. Listener thread stopping.");
        }
    }
}