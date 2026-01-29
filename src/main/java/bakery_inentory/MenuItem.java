// src/main/java/bakery_inventory/MenuItem.java
package bakery_inentory;

import java.util.List;

public class MenuItem {
    private int id;
    private String name;
    private double price;
    private String description;
    private double totalIngredientCost; // Calculated field for ingredient cost

    public MenuItem(int id, String name, double price, String description) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.description = description;
        this.totalIngredientCost = 0.0; // Initialize to zero
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getTotalIngredientCost() { return totalIngredientCost; }
    public void setTotalIngredientCost(double totalIngredientCost) { 
        this.totalIngredientCost = totalIngredientCost; 
    }
    
    /**
     * Calculate the total ingredient cost for this menu item.
     * 
     * Cost calculation formula:
     * For each ingredient: (ingredient_price / inventory_quantity) * required_quantity
     * 
     * This calculates the per-unit cost of each ingredient based on its inventory price
     * and quantity, then multiplies by the required quantity for this menu item.
     * 
     * @param ingredients List of MenuItemIngredient objects for this menu item
     * @param inventoryItems List of all InventoryItem objects to get current prices
     * @return Total calculated ingredient cost (defaults to 0.0 if calculation fails)
     */
    public double calculateIngredientCost(List<MenuItemIngredient> ingredients, List<InventoryItem> inventoryItems) {
        double totalCost = 0.0;
        
        try {
            for (MenuItemIngredient ingredient : ingredients) {
                // Find the corresponding inventory item
                InventoryItem inventoryItem = null;
                for (InventoryItem item : inventoryItems) {
                    if (item.getId() == ingredient.getInventoryItemId()) {
                        inventoryItem = item;
                        break;
                    }
                }
                
                if (inventoryItem != null) {
                    // Calculate cost per unit: price / inventory_quantity
                    // Handle divide-by-zero: if inventory quantity is 0, default to 0 cost
                    double costPerUnit = 0.0;
                    if (inventoryItem.getQuantity() > 0) {
                        costPerUnit = inventoryItem.getPrice() / inventoryItem.getQuantity();
                    }
                    // If inventory quantity is 0, we default to 0 cost per unit
                    // This prevents divide-by-zero errors
                    
                    // Calculate total cost for this ingredient: cost_per_unit * required_quantity
                    double ingredientCost = costPerUnit * ingredient.getQuantity();
                    totalCost += ingredientCost;
                }
                // If inventory item not found, we skip this ingredient (contributes 0 to total cost)
            }
        } catch (Exception e) {
            // If any calculation fails, default to 0 cost
            // This ensures the application doesn't crash due to calculation errors
            System.err.println("Error calculating ingredient cost for menu item " + this.name + ": " + e.getMessage());
            return 0.0;
        }
        
        // Update the stored total cost
        this.totalIngredientCost = totalCost;
        return totalCost;
    }
    
    /**
     * Get the profit margin for this menu item.
     * Profit = Menu Price - Total Ingredient Cost
     * 
     * @return The profit margin (can be negative if ingredient cost exceeds menu price)
     */
    public double getProfit() {
        return this.price - this.totalIngredientCost;
    }
    
    /**
     * Get the profit margin as a percentage of the menu price.
     * Profit Margin % = (Profit / Menu Price) * 100
     * 
     * @return Profit margin percentage (defaults to 0 if menu price is 0 to avoid divide-by-zero)
     */
    public double getProfitMarginPercentage() {
        if (this.price == 0) {
            // Avoid divide-by-zero: if menu price is 0, return 0% profit margin
            return 0.0;
        }
        return (getProfit() / this.price) * 100.0;
    }
}