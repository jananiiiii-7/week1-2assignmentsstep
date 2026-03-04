import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class FlashSaleInventoryManager {

    // productId -> stock
    private ConcurrentHashMap<String, AtomicInteger> inventory;

    // productId -> waiting list (userId -> position)
    private ConcurrentHashMap<String, LinkedHashMap<Integer, Integer>> waitingList;

    public FlashSaleInventoryManager() {
        inventory = new ConcurrentHashMap<>();
        waitingList = new ConcurrentHashMap<>();
    }

    // Add product with initial stock
    public void addProduct(String productId, int stock) {
        inventory.put(productId, new AtomicInteger(stock));
        waitingList.put(productId, new LinkedHashMap<>());
    }

    // O(1) Stock Check
    public String checkStock(String productId) {
        AtomicInteger stock = inventory.get(productId);
        if (stock == null) {
            return "Product not found";
        }
        return stock.get() + " units available";
    }

    // Thread-safe purchase
    public String purchaseItem(String productId, int userId) {

        AtomicInteger stock = inventory.get(productId);

        if (stock == null) {
            return "Product not found";
        }

        while (true) {
            int currentStock = stock.get();

            if (currentStock > 0) {
                if (stock.compareAndSet(currentStock, currentStock - 1)) {
                    return "Success, " + (currentStock - 1) + " units remaining";
                }
            } else {
                // Add to waiting list
                LinkedHashMap<Integer, Integer> queue = waitingList.get(productId);
                synchronized (queue) {
                    int position = queue.size() + 1;
                    queue.put(userId, position);
                    return "Added to waiting list, position #" + position;
                }
            }
        }
    }

    // For testing
    public static void main(String[] args) {

        FlashSaleInventoryManager manager = new FlashSaleInventoryManager();

        manager.addProduct("IPHONE15_256GB", 100);

        System.out.println(manager.checkStock("IPHONE15_256GB"));

        System.out.println(manager.purchaseItem("IPHONE15_256GB", 12345));
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 67890));

        // Simulate 100+ purchases
        for (int i = 0; i < 105; i++) {
            System.out.println(manager.purchaseItem("IPHONE15_256GB", 10000 + i));
        }
    }
}