package bakery_inentory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class DatabaseManagerTest {
    private DatabaseManager dbManager;

    @BeforeEach
    public void setUp() {
        dbManager = new DatabaseManager();
        dbManager.createTable(); // Ensure the table is created before tests
    }

    @Test
    public void testGetMaxItemId() {
        // Get the current maximum ID
        int currentMaxId = dbManager.getMaxItemId();

        // Add an item with an ID of currentMaxId + 1
        InventoryItem item = new InventoryItem(currentMaxId + 1, "Test Item", 10.0, 5);
        dbManager.addItem(item);

        // Check the max ID again
        int maxId = dbManager.getMaxItemId();
        assertEquals(currentMaxId + 1, maxId, "Max ID should be updated after adding an item.");
    }
} 