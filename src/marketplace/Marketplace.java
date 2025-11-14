package marketplace;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * Manages the shared state of the marketplace: the current item, its stock, and connected buyers.
 * This class uses synchronized methods to ensure thread-safe access to its data.
 */
public class Marketplace {

    private String currentItem;
    private int currentStock;

    // This list holds the output streams for all connected buyers.
    // It must be managed carefully to ensure thread safety.
    private final List<PrintWriter> connectedBuyers = new ArrayList<>();

    /**
     * Constructor for the Marketplace. Initializes the market in an empty state.
     */
    public Marketplace() {
        this.currentItem = "None";
        this.currentStock = 0;
    }

    /**
     * Adds a buyer's output stream to the list for notifications.
     * Synchronized to prevent conflicts if multiple buyers join simultaneously.
     */
    public synchronized void addBuyer(PrintWriter buyerOut) {
        connectedBuyers.add(buyerOut);
    }

    /**
     * Removes a buyer's output stream when they disconnect.
     * Synchronized to prevent conflicts when broadcasting and removing simultaneously.
     */
    public synchronized void removeBuyer(PrintWriter buyerOut) {
        connectedBuyers.remove(buyerOut);
    }

    /**
     * The core synchronized method for handling a purchase.
     * 'synchronized' ensures that the check for stock and the update of stock
     * happens as a single, atomic operation, preventing race conditions.
     * @param quantity The amount the buyer wishes to purchase.
     * @return true if the purchase was successful, false otherwise.
     */
    public synchronized boolean purchaseItem(int quantity) {
        if (currentStock >= quantity) {
            currentStock -= quantity;
            return true; // Purchase successful
        }
        return false; // Not enough stock
    }

    /**
     * Sets a new item for sale and notifies all buyers.
     * Synchronized to ensure the item name and stock are updated together consistently.
     */
    public synchronized void setNewItemForSale(String item, int stock) {
        this.currentItem = item;
        this.currentStock = stock;
        broadcast("--- MARKET UPDATE ---\nNew item for sale: " + item + " (" + stock + "kg available)");
    }

    /**
     * Sends a message to all connected buyers.
     * This method is called from within synchronized methods to ensure the data being
     * broadcast is up-to-date.
     */
    public void broadcast(String message) {
        // We must synchronize here when iterating over a non-thread-safe collection
        // that can be modified by other threads (addBuyer/removeBuyer).
        synchronized (this) {
            for (PrintWriter writer : connectedBuyers) {
                writer.println(message);
            }
        }
    }

    /**
     * Gets a snapshot of the current item's status.
     * Synchronized to ensure a consistent read of both item name and stock.
     */
    public synchronized String getCurrentItemStatus() {
        if ("None".equals(currentItem) || currentStock <= 0) {
            return "No items currently for sale. Please wait for the next item.";
        }
        return "For Sale: " + currentItem + ", Amount left: " + currentStock + "kg";
    }
    
    /**
     * A synchronized getter for the current stock.
     */
    public synchronized int getCurrentStock() {
        return currentStock;
    }

    /**
     * A synchronized getter for the current item name. This is the new method.
     * @return The name of the item currently for sale.
     */
    public synchronized String getCurrentItemName() {
        return currentItem;
    }
}