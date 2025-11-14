package marketplace;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/**
 * A dedicated thread to handle all communication with a single buyer.
 * Each instance of this class is responsible for one client socket.
 */
public class BuyerHandler extends Thread {
    private final Socket clientSocket;
    private final Marketplace marketplace;
    private PrintWriter out;
    private BufferedReader in;

    /**
     * Constructor for the BuyerHandler.
     * @param socket The client socket for this specific buyer.
     * @param marketplace A reference to the single, shared marketplace object.
     */
    public BuyerHandler(Socket socket, Marketplace marketplace) {
        this.clientSocket = socket;
        this.marketplace = marketplace;
    }

    /**
     * The main execution method for the thread. This is where the interaction
     * with the buyer happens.
     */
    public void run() {
        try {
            // Set up communication streams for this client.
            out = new PrintWriter(clientSocket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

            // Register this new buyer so they can receive broadcast messages.
            marketplace.addBuyer(out);
            
            // Greet the buyer and provide the initial market status.
            out.println("Welcome to the Food Marketplace! Your unique ID is " + this.getId());
            out.println(marketplace.getCurrentItemStatus());

            String inputLine;
            // Loop, waiting for commands from the buyer.
            while ((inputLine = in.readLine()) != null) {
                System.out.println("SERVER LOG: Received from Buyer " + this.getId() + ": " + inputLine);
                
                // Process the received command.
                if ("list".equalsIgnoreCase(inputLine)) {
                    out.println(marketplace.getCurrentItemStatus());
                } else if (inputLine.toLowerCase().startsWith("buy ")) {
                    handleBuyCommand(inputLine);
                } else if ("quit".equalsIgnoreCase(inputLine)) {
                    break; // Exit the loop to close the connection.
                } else {
                    out.println("ERROR: Unknown command. Use 'list', 'buy <quantity>', or 'quit'.");
                }
            }
        } catch (IOException e) {
            // This often happens if a client disconnects unexpectedly.
            System.err.println("Error with buyer " + this.getId() + ": " + e.getMessage());
        } finally {
            // --- CRITICAL CLEANUP ---
            // This block ensures resources are released, no matter how the thread exits.
            if (out != null) {
                marketplace.removeBuyer(out); // Unregister from broadcasts.
            }
            try {
                clientSocket.close(); // Close the network connection.
            } catch (IOException e) {
                // Log the error, but we can't do much more.
                System.err.println("Error closing socket for buyer " + this.getId());
            }
            System.out.println("SERVER LOG: Buyer " + this.getId() + " disconnected.");
        }
    }
    
    /**
     * Parses a 'buy' command and interacts with the synchronized Marketplace.
     */
    private void handleBuyCommand(String command) {
        try {
            // Extract the quantity from the command string "buy <quantity>".
            int quantity = Integer.parseInt(command.split(" ")[1]);
            
            // Attempt the purchase using the thread-safe method in Marketplace.
            if (marketplace.purchaseItem(quantity)) {
                // Purchase was successful.
                String itemName = marketplace.getCurrentItemName();
                String confirmationMsg = "SUCCESS: You bought " + quantity + "kg of " + itemName;
                out.println(confirmationMsg); // Send confirmation to this buyer.
                
                // Broadcast the successful purchase and new stock level to ALL buyers.
                String broadcastMsg = "--- MARKET ACTIVITY ---\nBuyer " + this.getId() + " just bought " + quantity + "kg of " + itemName + ".";
                marketplace.broadcast(broadcastMsg);
                marketplace.broadcast(marketplace.getCurrentItemStatus());
            } else {
                // Purchase failed due to insufficient stock.
                out.println("FAILURE: Not enough stock to buy " + quantity + "kg.");
            }
        } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
            // Handle malformed commands like "buy" or "buy apple".
            out.println("ERROR: Invalid buy command. Please use the format: buy <number>");
        }
    }
}