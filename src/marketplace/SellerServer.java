package marketplace;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * The main server application for the food marketplace.
 * This class listens for incoming buyer connections and starts a new thread
 * for each client. It also manages the market's inventory cycle.
 */
public class SellerServer {

    public static void main(String[] args) {
        System.out.println("Starting Seller Server...");

        // Create a single, shared instance of the Marketplace.
        Marketplace marketplace = new Marketplace();

        // Create and start a background thread to manage the items being sold.
        Thread marketManager = new Thread(() -> {
            List<String> itemsToSell = Arrays.asList("flower", "sugar", "potato", "oil");
            Random random = new Random();

            // This loop runs forever, cycling through items to sell.
            while (true) {
                try {
                    // 1. Pick a new item and set its initial stock.
                    String itemToSell = itemsToSell.get(random.nextInt(itemsToSell.size()));
                    int initialStock = 5 + random.nextInt(6); // Random stock between 5 and 10.
                    
                    System.out.println("SERVER LOG: Now selling '" + itemToSell + "' with stock " + initialStock);
                    marketplace.setNewItemForSale(itemToSell, initialStock);

                    // 2. Wait for the selling period to end or for the item to sell out.
                    long startTime = System.currentTimeMillis();
                    while (System.currentTimeMillis() - startTime < Config.ITEM_SELL_DURATION_SECONDS * 1000) {
                        if (marketplace.getCurrentStock() <= 0) {
                            marketplace.broadcast("--- MARKET UPDATE ---\nItem '" + itemToSell + "' is now SOLD OUT.");
                            break; // Stock is zero, so move to the next item early.
                        }
                        Thread.sleep(1000); // Check stock every second without using too much CPU.
                    }
                    
                    System.out.println("SERVER LOG: Sale period ended for '" + itemToSell + "'.");
                    
                    // 3. Briefly pause before listing the next item.
                    marketplace.setNewItemForSale("None", 0); // Clear the market
                    Thread.sleep(5000); // 5-second pause between items.

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt(); // A good practice for handling interruptions.
                    System.err.println("Market manager thread was interrupted.");
                }
            }
        });
        marketManager.start();

        // 4. Start the main server networking loop.
        try (ServerSocket serverSocket = new ServerSocket(Config.SERVER_PORT)) {
            System.out.println("Server is listening on port " + Config.SERVER_PORT);
            
            // This loop runs forever, waiting for new client connections.
            while (true) {
                // The accept() call is a blocking operation; it waits here.
                Socket clientSocket = serverSocket.accept();
                System.out.println("New buyer connected from: " + clientSocket.getInetAddress().getHostAddress());
                
                // Create a new thread to handle this client and start it.
                // Pass the socket and the single shared marketplace object.
                new BuyerHandler(clientSocket, marketplace).start();
            }
        } catch (IOException ex) {
            System.err.println("Server exception: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
}