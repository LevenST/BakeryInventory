package bakery_inentory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:h2:./bakery";
    private static final String USER = "sa";
    private static final String PASS = "";

    public void createTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            // Create inventory table with unit of measure and category
            try (PreparedStatement pstmt = conn.prepareStatement(
                    "CREATE TABLE IF NOT EXISTS INVENTORY" +
                            "(ID INT PRIMARY KEY, NAME VARCHAR(255), PRICE DOUBLE, QUANTITY INT, UNIT_OF_MEASURE VARCHAR(50), CATEGORY VARCHAR(100))")) {
                pstmt.execute();
            }
            
            // Add UNIT_OF_MEASURE column to existing INVENTORY table if it doesn't exist
            try (Connection connCheck = DriverManager.getConnection(DB_URL, USER, PASS)) {
                try (ResultSet rs = connCheck.getMetaData().getColumns(null, null, "INVENTORY", "UNIT_OF_MEASURE")) {
                    if (!rs.next()) {
                        try (PreparedStatement pstmt = connCheck.prepareStatement(
                                "ALTER TABLE INVENTORY ADD COLUMN UNIT_OF_MEASURE VARCHAR(50) DEFAULT 'UNITS'")) {
                            pstmt.execute();
                        }
                        // Update existing records to have default unit
                        try (PreparedStatement pstmt = connCheck.prepareStatement(
                                "UPDATE INVENTORY SET UNIT_OF_MEASURE = 'UNITS' WHERE UNIT_OF_MEASURE IS NULL")) {
                            pstmt.execute();
                        }
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            
            // Add CATEGORY column to existing INVENTORY table if it doesn't exist
            try (Connection connCheck = DriverManager.getConnection(DB_URL, USER, PASS)) {
                try (ResultSet rs = connCheck.getMetaData().getColumns(null, null, "INVENTORY", "CATEGORY")) {
                    if (!rs.next()) {
                        try (PreparedStatement pstmt = connCheck.prepareStatement(
                                "ALTER TABLE INVENTORY ADD COLUMN CATEGORY VARCHAR(100) DEFAULT 'General'")) {
                            pstmt.execute();
                        }
                        // Update existing records to have default category
                        try (PreparedStatement pstmt = connCheck.prepareStatement(
                                "UPDATE INVENTORY SET CATEGORY = 'General' WHERE CATEGORY IS NULL")) {
                            pstmt.execute();
                        }
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            
            // Create menu items table
            try (PreparedStatement pstmt = conn.prepareStatement(
                    "CREATE TABLE IF NOT EXISTS MENU_ITEMS" +
                            "(ID INT PRIMARY KEY, NAME VARCHAR(255), PRICE DOUBLE, DESCRIPTION VARCHAR(500))")) {
                pstmt.execute();
            }
            
            // Create relationship table between menu items and inventory items
            try (PreparedStatement pstmt = conn.prepareStatement(
                    "CREATE TABLE IF NOT EXISTS MENU_ITEM_INGREDIENTS" +
                            "(MENU_ITEM_ID INT, INVENTORY_ITEM_ID INT, QUANTITY INT, UNIT_OF_MEASURE VARCHAR(50), " +
                            "PRIMARY KEY (MENU_ITEM_ID, INVENTORY_ITEM_ID), " +
                            "FOREIGN KEY (MENU_ITEM_ID) REFERENCES MENU_ITEMS(ID), " +
                            "FOREIGN KEY (INVENTORY_ITEM_ID) REFERENCES INVENTORY(ID))")) {
                pstmt.execute();
            }

            // Alter MENU_ITEM_INGREDIENTS table to add UNIT_OF_MEASURE column if it doesn't exist
            try (Connection connCheck = DriverManager.getConnection(DB_URL, USER, PASS)) {
                try (ResultSet rs = connCheck.getMetaData().getColumns(null, null, "MENU_ITEM_INGREDIENTS", "UNIT_OF_MEASURE")) {
                    if (!rs.next()) {
                        try (PreparedStatement pstmt = connCheck.prepareStatement(
                                "ALTER TABLE MENU_ITEM_INGREDIENTS ADD COLUMN UNIT_OF_MEASURE VARCHAR(50)")) {
                            pstmt.execute();
                        }
                    }
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<InventoryItem> getAllItems() {
        List<InventoryItem> items = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                PreparedStatement pstmt = conn.prepareStatement("SELECT ID, NAME, PRICE, QUANTITY, UNIT_OF_MEASURE, CATEGORY FROM INVENTORY");
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                String unitString = rs.getString(5);
                String category = rs.getString(6);
                UnitOfMeasure unit = UnitOfMeasure.fromString(unitString);
                items.add(new InventoryItem(rs.getInt(1), rs.getString(2), rs.getDouble(3), rs.getInt(4), unit, category));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }

    public void addItem(InventoryItem item) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                PreparedStatement pstmt = conn.prepareStatement("INSERT INTO INVENTORY VALUES(?, ?, ?, ?, ?, ?)")) {
            pstmt.setInt(1, item.getId());
            pstmt.setString(2, item.getName());
            pstmt.setDouble(3, item.getPrice());
            pstmt.setInt(4, item.getQuantity());
            pstmt.setString(5, item.getUnitOfMeasure().name());
            pstmt.setString(6, item.getCategory());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void updateItem(InventoryItem item) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                PreparedStatement pstmt = conn
                        .prepareStatement("UPDATE INVENTORY SET NAME=?, PRICE=?, QUANTITY=?, UNIT_OF_MEASURE=?, CATEGORY=? WHERE ID=?")) {
            pstmt.setString(1, item.getName());
            pstmt.setDouble(2, item.getPrice());
            pstmt.setInt(3, item.getQuantity());
            pstmt.setString(4, item.getUnitOfMeasure().name());
            pstmt.setString(5, item.getCategory());
            pstmt.setInt(6, item.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void deleteItem(int id) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                PreparedStatement pstmt = conn.prepareStatement("DELETE FROM INVENTORY WHERE ID=?")) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int getMaxItemId() {
        int maxId = 0;
        String query = "SELECT MAX(ID) FROM INVENTORY"; // Adjust table name as necessary
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                maxId = rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return maxId;
    }

    // Menu Item methods
    public List<MenuItem> getAllMenuItems() {
        List<MenuItem> items = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                PreparedStatement pstmt = conn.prepareStatement("SELECT * FROM MENU_ITEMS");
                ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                items.add(new MenuItem(rs.getInt(1), rs.getString(2), rs.getDouble(3), rs.getString(4)));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }
    
    public void addMenuItem(MenuItem item) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                PreparedStatement pstmt = conn.prepareStatement("INSERT INTO MENU_ITEMS VALUES(?, ?, ?, ?)")) {
            pstmt.setInt(1, item.getId());
            pstmt.setString(2, item.getName());
            pstmt.setDouble(3, item.getPrice());
            pstmt.setString(4, item.getDescription());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void updateMenuItem(MenuItem item) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                PreparedStatement pstmt = conn
                        .prepareStatement("UPDATE MENU_ITEMS SET NAME=?, PRICE=?, DESCRIPTION=? WHERE ID=?")) {
            pstmt.setString(1, item.getName());
            pstmt.setDouble(2, item.getPrice());
            pstmt.setString(3, item.getDescription());
            pstmt.setInt(4, item.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void deleteMenuItem(int id) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            // First delete from relationship table
            try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM MENU_ITEM_INGREDIENTS WHERE MENU_ITEM_ID=?")) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            }
            
            // Then delete the menu item
            try (PreparedStatement pstmt = conn.prepareStatement("DELETE FROM MENU_ITEMS WHERE ID=?")) {
                pstmt.setInt(1, id);
                pstmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public int getMaxMenuItemId() {
        int maxId = 0;
        String query = "SELECT MAX(ID) FROM MENU_ITEMS";
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(query);
             ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                maxId = rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return maxId;
    }
    
    // Menu Item Ingredients methods
    public void addMenuItemIngredient(int menuItemId, int inventoryItemId, int quantity, UnitOfMeasure unitOfMeasure) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                PreparedStatement pstmt = conn.prepareStatement(
                        "INSERT INTO MENU_ITEM_INGREDIENTS VALUES(?, ?, ?, ?)")) {
            pstmt.setInt(1, menuItemId);
            pstmt.setInt(2, inventoryItemId);
            pstmt.setInt(3, quantity);
            pstmt.setString(4, unitOfMeasure.name());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // Backward compatibility method
    public void addMenuItemIngredient(int menuItemId, int inventoryItemId, int quantity, String unitOfMeasure) {
        addMenuItemIngredient(menuItemId, inventoryItemId, quantity, UnitOfMeasure.fromString(unitOfMeasure));
    }
    
    public void removeMenuItemIngredient(int menuItemId, int inventoryItemId) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                PreparedStatement pstmt = conn.prepareStatement(
                        "DELETE FROM MENU_ITEM_INGREDIENTS WHERE MENU_ITEM_ID=? AND INVENTORY_ITEM_ID=?")) {
            pstmt.setInt(1, menuItemId);
            pstmt.setInt(2, inventoryItemId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public List<MenuItemIngredient> getMenuItemIngredients(int menuItemId) {
        List<MenuItemIngredient> ingredients = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                PreparedStatement pstmt = conn.prepareStatement(
                        "SELECT mi.INVENTORY_ITEM_ID, i.NAME, mi.QUANTITY, mi.UNIT_OF_MEASURE " +
                        "FROM MENU_ITEM_INGREDIENTS mi " +
                        "JOIN INVENTORY i ON mi.INVENTORY_ITEM_ID = i.ID " +
                        "WHERE mi.MENU_ITEM_ID = ?")) {
            pstmt.setInt(1, menuItemId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String unitString = rs.getString(4);
                    UnitOfMeasure unit = UnitOfMeasure.fromString(unitString);
                    ingredients.add(new MenuItemIngredient(
                            menuItemId,
                            rs.getInt(1),
                            rs.getString(2),
                            rs.getInt(3),
                            unit
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ingredients;
    }

    public void updateMenuItemIngredient(int menuItemId, int inventoryItemId, int quantity, UnitOfMeasure unitOfMeasure) {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                PreparedStatement pstmt = conn.prepareStatement(
                        "UPDATE MENU_ITEM_INGREDIENTS SET QUANTITY = ?, UNIT_OF_MEASURE = ? WHERE MENU_ITEM_ID = ? AND INVENTORY_ITEM_ID = ?")) {
            pstmt.setInt(1, quantity);
            pstmt.setString(2, unitOfMeasure.name());
            pstmt.setInt(3, menuItemId);
            pstmt.setInt(4, inventoryItemId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    // Backward compatibility method
    public void updateMenuItemIngredient(int menuItemId, int inventoryItemId, int quantity, String unitOfMeasure) {
        updateMenuItemIngredient(menuItemId, inventoryItemId, quantity, UnitOfMeasure.fromString(unitOfMeasure));
    }
    
    /**
     * Calculate and update ingredient costs for all menu items.
     * This method should be called whenever inventory prices or ingredient quantities change
     * to ensure cost calculations are up-to-date.
     * 
     * @return List of MenuItem objects with updated ingredient costs
     */
    public List<MenuItem> calculateAllMenuItemCosts() {
        List<MenuItem> menuItems = getAllMenuItems();
        List<InventoryItem> inventoryItems = getAllItems();
        
        for (MenuItem menuItem : menuItems) {
            List<MenuItemIngredient> ingredients = getMenuItemIngredients(menuItem.getId());
            // Calculate and update the ingredient cost for this menu item
            menuItem.calculateIngredientCost(ingredients, inventoryItems);
        }
        
        return menuItems;
    }
    
    /**
     * Calculate ingredient cost for a specific menu item.
     * 
     * @param menuItemId The ID of the menu item to calculate cost for
     * @return The calculated ingredient cost (0.0 if calculation fails or menu item not found)
     */
    public double calculateMenuItemCost(int menuItemId) {
        try {
            List<MenuItem> menuItems = getAllMenuItems();
            MenuItem targetMenuItem = null;
            
            // Find the specific menu item
            for (MenuItem item : menuItems) {
                if (item.getId() == menuItemId) {
                    targetMenuItem = item;
                    break;
                }
            }
            
            if (targetMenuItem != null) {
                List<MenuItemIngredient> ingredients = getMenuItemIngredients(menuItemId);
                List<InventoryItem> inventoryItems = getAllItems();
                return targetMenuItem.calculateIngredientCost(ingredients, inventoryItems);
            }
        } catch (Exception e) {
            System.err.println("Error calculating cost for menu item " + menuItemId + ": " + e.getMessage());
        }
        
        return 0.0; // Default to 0 if calculation fails
    }
    
    // CSV Export/Import methods
    public void exportInventoryToCSV(String filePath) throws SQLException, IOException {
        List<InventoryItem> items = getAllItems();
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            // Write header
            writer.println("ID,Name,Price,Quantity,Unit_Of_Measure,Category");
            
            // Write data
            for (InventoryItem item : items) {
                writer.printf("%d,\"%s\",%.2f,%d,\"%s\",\"%s\"%n",
                    item.getId(),
                    item.getName().replace("\"", "\"\""), // Escape quotes
                    item.getPrice(),
                    item.getQuantity(),
                    item.getUnitOfMeasure().name(),
                    item.getCategory()
                );
            }
        }
    }
    
    public int importInventoryFromCSV(String filePath, boolean replaceAll) throws SQLException, IOException {
        if (replaceAll) {
            // Clear existing inventory
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement("DELETE FROM INVENTORY")) {
                pstmt.executeUpdate();
            }
        }
        
        int importedCount = 0;
        int nextId = getMaxItemId() + 1;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // Skip header
            
            while ((line = reader.readLine()) != null) {
                String[] parts = parseCSVLine(line);
                if (parts.length >= 6) {
                    try {
                        int id = replaceAll ? Integer.parseInt(parts[0]) : nextId++;
                        String name = parts[1];
                        double price = Double.parseDouble(parts[2]);
                        int quantity = Integer.parseInt(parts[3]);
                        UnitOfMeasure unit = UnitOfMeasure.fromString(parts[4]);
                        String category = parts[5];
                        
                        InventoryItem item = new InventoryItem(id, name, price, quantity, unit, category);
                        
                        if (replaceAll) {
                            // Use original ID for replace
                            addItem(item);
                        } else {
                            // Check if item with same name already exists
                            if (!itemExistsByName(name)) {
                                addItem(item);
                                importedCount++;
                            }
                        }
                        
                        if (replaceAll) {
                            importedCount++;
                        }
                    } catch (NumberFormatException e) {
                        // Skip invalid lines
                        System.err.println("Skipping invalid line: " + line);
                    }
                }
            }
        }
        
        return importedCount;
    }
    
    public void exportMenuItemsToCSV(String filePath) throws SQLException, IOException {
        List<MenuItem> items = getAllMenuItems();
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            // Write header
            writer.println("ID,Name,Price,Description");
            
            // Write data
            for (MenuItem item : items) {
                writer.printf("%d,\"%s\",%.2f,\"%s\"%n",
                    item.getId(),
                    item.getName().replace("\"", "\"\""), // Escape quotes
                    item.getPrice(),
                    item.getDescription().replace("\"", "\"\"") // Escape quotes
                );
            }
        }
    }
    
    public int importMenuItemsFromCSV(String filePath, boolean replaceAll) throws SQLException, IOException {
        if (replaceAll) {
            // Clear existing menu items (this will cascade to ingredients due to foreign key)
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement("DELETE FROM MENU_ITEMS")) {
                pstmt.executeUpdate();
            }
        }
        
        int importedCount = 0;
        int nextId = getMaxMenuItemId() + 1;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // Skip header
            
            while ((line = reader.readLine()) != null) {
                String[] parts = parseCSVLine(line);
                if (parts.length >= 4) {
                    try {
                        int id = replaceAll ? Integer.parseInt(parts[0]) : nextId++;
                        String name = parts[1];
                        double price = Double.parseDouble(parts[2]);
                        String description = parts[3];
                        
                        MenuItem item = new MenuItem(id, name, price, description);
                        
                        if (replaceAll) {
                            // Use original ID for replace
                            addMenuItem(item);
                        } else {
                            // Check if item with same name already exists
                            if (!menuItemExistsByName(name)) {
                                addMenuItem(item);
                                importedCount++;
                            }
                        }
                        
                        if (replaceAll) {
                            importedCount++;
                        }
                    } catch (NumberFormatException e) {
                        // Skip invalid lines
                        System.err.println("Skipping invalid line: " + line);
                    }
                }
            }
        }
          return importedCount;
    }
    
    public void exportIngredientsToCSV(String filePath) throws SQLException, IOException {
        List<MenuItemIngredient> allIngredients = new ArrayList<>();
        
        // Get all menu items first
        List<MenuItem> menuItems = getAllMenuItems();
        
        // Get ingredients for each menu item
        for (MenuItem menuItem : menuItems) {
            List<MenuItemIngredient> ingredients = getMenuItemIngredients(menuItem.getId());
            allIngredients.addAll(ingredients);
        }
        
        try (PrintWriter writer = new PrintWriter(new FileWriter(filePath))) {
            // Write header
            writer.println("Menu_Item_ID,Inventory_Item_ID,Inventory_Item_Name,Quantity,Unit_Of_Measure");
            
            // Write data
            for (MenuItemIngredient ingredient : allIngredients) {
                writer.printf("%d,%d,\"%s\",%d,\"%s\"%n",
                    ingredient.getMenuItemId(),
                    ingredient.getInventoryItemId(),
                    ingredient.getInventoryItemName().replace("\"", "\"\""), // Escape quotes
                    ingredient.getQuantity(),
                    ingredient.getUnitOfMeasure().name()
                );
            }
        }
    }
    
    public int importIngredientsFromCSV(String filePath, boolean replaceAll) throws SQLException, IOException {
        if (replaceAll) {
            // Clear existing ingredient relationships
            try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
                 PreparedStatement pstmt = conn.prepareStatement("DELETE FROM MENU_ITEM_INGREDIENTS")) {
                pstmt.executeUpdate();
            }
        }
        
        int importedCount = 0;
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine(); // Skip header
            
            while ((line = reader.readLine()) != null) {
                String[] parts = parseCSVLine(line);
                if (parts.length >= 5) {
                    try {
                        int menuItemId = Integer.parseInt(parts[0]);
                        int inventoryItemId = Integer.parseInt(parts[1]);
                        // parts[2] is inventory item name - we don't need it for import
                        int quantity = Integer.parseInt(parts[3]);
                        UnitOfMeasure unit = UnitOfMeasure.fromString(parts[4]);
                        
                        // Check if menu item and inventory item exist
                        if (menuItemExists(menuItemId) && inventoryItemExists(inventoryItemId)) {
                            // Check if this relationship already exists (to avoid duplicates when appending)
                            if (!replaceAll && ingredientRelationshipExists(menuItemId, inventoryItemId)) {
                                continue; // Skip existing relationships when appending
                            }
                            
                            addMenuItemIngredient(menuItemId, inventoryItemId, quantity, unit);
                            importedCount++;
                        }
                    } catch (NumberFormatException e) {
                        // Skip invalid lines
                        System.err.println("Skipping invalid ingredient line: " + line);
                    }
                }
            }
        }
        
        return importedCount;
    }
    
    // Database Backup/Restore methods using H2's built-in functionality
    public void backupDatabase(String backupPath) throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement("SCRIPT TO ?")) {
            pstmt.setString(1, backupPath);
            pstmt.execute();
        }
    }
    
    public void restoreDatabase(String backupPath) throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS)) {
            // Drop existing tables
            try (PreparedStatement pstmt = conn.prepareStatement("DROP ALL OBJECTS")) {
                pstmt.execute();
            }
            
            // Restore from backup
            try (PreparedStatement pstmt = conn.prepareStatement("RUNSCRIPT FROM ?")) {
                pstmt.setString(1, backupPath);
                pstmt.execute();
            }
        }
    }
    
    // Helper methods
    private String[] parseCSVLine(String line) {
        List<String> result = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder current = new StringBuilder();
        
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            
            if (c == '"') {
                if (inQuotes && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    // Escaped quote
                    current.append('"');
                    i++; // Skip next quote
                } else {
                    // Toggle quote state
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString());
                current = new StringBuilder();
            } else {
                current.append(c);
            }
        }
        
        result.add(current.toString());
        return result.toArray(new String[0]);
    }
    
    private boolean itemExistsByName(String name) throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM INVENTORY WHERE NAME = ?")) {
            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
      private boolean menuItemExistsByName(String name) throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM MENU_ITEMS WHERE NAME = ?")) {
            pstmt.setString(1, name);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
    
    private boolean menuItemExists(int id) throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM MENU_ITEMS WHERE ID = ?")) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
    
    private boolean inventoryItemExists(int id) throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM INVENTORY WHERE ID = ?")) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
    
    private boolean ingredientRelationshipExists(int menuItemId, int inventoryItemId) throws SQLException {
        try (Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement("SELECT COUNT(*) FROM MENU_ITEM_INGREDIENTS WHERE MENU_ITEM_ID = ? AND INVENTORY_ITEM_ID = ?")) {
            pstmt.setInt(1, menuItemId);
            pstmt.setInt(2, inventoryItemId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
}