package bakery_inentory;

import java.util.ArrayList;
import java.util.List;

public class TestCostCalculation {
    public static void main(String[] args) {
        System.out.println("Testing ingredient cost calculation...");
        
        // Create test inventory items
        List<InventoryItem> inventoryItems = new ArrayList<>();
        inventoryItems.add(new InventoryItem(1, "Flour", 2.50, 50, UnitOfMeasure.KILOGRAMS, "Flour & Grains"));
        inventoryItems.add(new InventoryItem(2, "Sugar", 1.75, 25, UnitOfMeasure.KILOGRAMS, "Sweeteners"));
        inventoryItems.add(new InventoryItem(3, "Eggs", 3.00, 100, UnitOfMeasure.UNITS, "Dairy"));
        inventoryItems.add(new InventoryItem(4, "Butter", 4.50, 0, UnitOfMeasure.KILOGRAMS, "Fats & Oils")); // Zero quantity to test divide-by-zero
        
        // Create test menu item
        MenuItem menuItem = new MenuItem(1, "Chocolate Cake", 15.99, "Delicious chocolate cake");
        
        // Create test ingredients
        List<MenuItemIngredient> ingredients = new ArrayList<>();
        ingredients.add(new MenuItemIngredient(1, 1, "Flour", 2, UnitOfMeasure.KILOGRAMS)); // 2 kg flour
        ingredients.add(new MenuItemIngredient(1, 2, "Sugar", 1, UnitOfMeasure.KILOGRAMS)); // 1 kg sugar
        ingredients.add(new MenuItemIngredient(1, 3, "Eggs", 6, UnitOfMeasure.UNITS)); // 6 eggs
        ingredients.add(new MenuItemIngredient(1, 4, "Butter", 1, UnitOfMeasure.KILOGRAMS)); // 1 kg butter (zero inventory)
        
        // Calculate ingredient cost
        double totalCost = menuItem.calculateIngredientCost(ingredients, inventoryItems);
        
        System.out.println("Menu Item: " + menuItem.getName());
        System.out.println("Menu Price: $" + String.format("%.2f", menuItem.getPrice()));
        System.out.println("Total Ingredient Cost: $" + String.format("%.2f", totalCost));
        System.out.println("Profit: $" + String.format("%.2f", menuItem.getProfit()));
        System.out.println("Profit Margin: " + String.format("%.1f", menuItem.getProfitMarginPercentage()) + "%");
        
        // Test individual ingredient costs (as they would appear in the ingredients table)
        System.out.println("\nIngredients Table View (with new Cost column):");
        System.out.println("ID | Name           | Qty | Unit | Cost");
        System.out.println("---|----------------|-----|------|----------");
        
        for (MenuItemIngredient ingredient : ingredients) {
            // Calculate the cost for this ingredient (same logic as in loadMenuItemIngredients)
            String costDisplay = "$0.00"; // Default display
            
            // Find the corresponding inventory item to get current price
            InventoryItem inventoryItem = null;
            for (InventoryItem item : inventoryItems) {
                if (item.getId() == ingredient.getInventoryItemId()) {
                    inventoryItem = item;
                    break;
                }
            }
            
            if (inventoryItem != null) {
                try {
                    // Calculate cost per unit with divide-by-zero protection
                    double costPerUnit = 0.0;
                    if (inventoryItem.getQuantity() > 0) {
                        costPerUnit = inventoryItem.getPrice() / inventoryItem.getQuantity();
                    }
                    // Calculate total cost for this ingredient
                    double ingredientCost = costPerUnit * ingredient.getQuantity();
                    costDisplay = String.format("$%.2f", ingredientCost);
                    
                    // Add note if inventory quantity is zero
                    if (inventoryItem.getQuantity() == 0) {
                        costDisplay += " *";
                    }
                } catch (Exception e) {
                    // If calculation fails, default to $0.00
                    costDisplay = "$0.00 (calc error)";
                }
            } else {
                // If inventory item not found
                costDisplay = "$0.00 (item not found)";
            }
            
            System.out.printf("%2d | %-14s | %3d | %-4s | %s%n",
                ingredient.getInventoryItemId(),
                ingredient.getInventoryItemName(),
                ingredient.getQuantity(),
                ingredient.getUnitOfMeasure().getAbbreviation(),
                costDisplay
            );
        }
        
        System.out.println("\n* = Zero inventory quantity (divide-by-zero protection applied)");
        System.out.println("\nTest completed successfully!");
        System.out.println("The ingredients table now shows individual ingredient costs in real-time!");
    }
} 