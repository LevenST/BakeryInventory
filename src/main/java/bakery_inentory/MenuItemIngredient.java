// src/main/java/bakery_inventory/MenuItemIngredient.java
package bakery_inentory;

public class MenuItemIngredient {
    private int menuItemId;
    private int inventoryItemId;
    private String inventoryItemName;
    private int quantity;
    private UnitOfMeasure unitOfMeasure;

    public MenuItemIngredient(int menuItemId, int inventoryItemId, String inventoryItemName, int quantity, UnitOfMeasure unitOfMeasure) {
        this.menuItemId = menuItemId;
        this.inventoryItemId = inventoryItemId;
        this.inventoryItemName = inventoryItemName;
        this.quantity = quantity;
        this.unitOfMeasure = unitOfMeasure != null ? unitOfMeasure : UnitOfMeasure.UNITS;
    }

    // Constructor for backward compatibility with string unit
    public MenuItemIngredient(int menuItemId, int inventoryItemId, String inventoryItemName, int quantity, String unitOfMeasure) {
        this(menuItemId, inventoryItemId, inventoryItemName, quantity, UnitOfMeasure.fromString(unitOfMeasure));
    }

    // Getters and Setters
    public int getMenuItemId() { return menuItemId; }
    public void setMenuItemId(int menuItemId) { this.menuItemId = menuItemId; }
    public int getInventoryItemId() { return inventoryItemId; }
    public void setInventoryItemId(int inventoryItemId) { this.inventoryItemId = inventoryItemId; }
    public String getInventoryItemName() { return inventoryItemName; }
    public void setInventoryItemName(String inventoryItemName) { this.inventoryItemName = inventoryItemName; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public UnitOfMeasure getUnitOfMeasure() { return unitOfMeasure; }
    public void setUnitOfMeasure(UnitOfMeasure unitOfMeasure) { 
        this.unitOfMeasure = unitOfMeasure != null ? unitOfMeasure : UnitOfMeasure.UNITS; 
    }
    
    // Backward compatibility method
    public String getUnitOfMeasureString() {
        return unitOfMeasure.getDisplayName();
    }
    
    /**
     * Get a formatted string showing quantity with unit
     */
    public String getQuantityWithUnit() {
        return quantity + " " + unitOfMeasure.getAbbreviation();
    }
}