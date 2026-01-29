package bakery_inentory;

public class InventoryItem {
    private int id;
    private String name;
    private double price;
    private int quantity;
    private UnitOfMeasure unitOfMeasure;
    private String category;

    public InventoryItem(int id, String name, double price, int quantity, UnitOfMeasure unitOfMeasure, String category) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
        this.unitOfMeasure = unitOfMeasure != null ? unitOfMeasure : UnitOfMeasure.UNITS;
        this.category = category != null ? category : "General";
    }

    // Constructor for backward compatibility (uses default unit and category)
    public InventoryItem(int id, String name, double price, int quantity, UnitOfMeasure unitOfMeasure) {
        this(id, name, price, quantity, unitOfMeasure, "General");
    }

    // Constructor for backward compatibility (uses default unit and category)
    public InventoryItem(int id, String name, double price, int quantity) {
        this(id, name, price, quantity, UnitOfMeasure.UNITS, "General");
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public UnitOfMeasure getUnitOfMeasure() { return unitOfMeasure; }
    public void setUnitOfMeasure(UnitOfMeasure unitOfMeasure) { 
        this.unitOfMeasure = unitOfMeasure != null ? unitOfMeasure : UnitOfMeasure.UNITS; 
    }
    public String getCategory() { return category; }
    public void setCategory(String category) { 
        this.category = category != null ? category : "General"; 
    }
    
    /**
     * Get a formatted string showing quantity with unit
     */
    public String getQuantityWithUnit() {
        return quantity + " " + unitOfMeasure.getAbbreviation();
    }
    
    @Override
    public String toString() {
        return name + " (" + getQuantityWithUnit() + ")";
    }
}