# Bakery Inventory App - New Features Summary

## Overview
This document summarizes the new features added to the Bakery Inventory Application for ingredient cost calculation and inventory categorization.

## New Features Implemented

### 1. Inventory Item Categories
- **Added category field** to `InventoryItem` class
- **Database schema updated** to include `CATEGORY` column in `INVENTORY` table
- **UI enhanced** with category selection in add/update dialogs
- **Common categories provided**: General, Flour & Grains, Dairy, Sweeteners, Fats & Oils, Spices & Seasonings, Fruits, Nuts, Chocolate, Equipment
- **Custom categories supported** through editable combo boxes
- **Backward compatibility** maintained with default "General" category

### 2. Menu Item Ingredient Cost Calculation
- **Added cost calculation methods** to `MenuItem` class
- **Real-time cost updates** when inventory prices or ingredient quantities change
- **Divide-by-zero protection** implemented for zero inventory quantities
- **Comprehensive error handling** with fallback to zero cost

#### Cost Calculation Formula
```
For each ingredient:
Cost per unit = Inventory Item Price / Inventory Item Quantity
Ingredient cost = Cost per unit × Required quantity for menu item
Total ingredient cost = Sum of all ingredient costs
```

#### Profit Calculations
- **Profit = Menu Price - Total Ingredient Cost**
- **Profit Margin % = (Profit / Menu Price) × 100**

### 3. Enhanced User Interface
- **Inventory table** now includes Category column
- **Menu items table** now includes:
  - Ingredient Cost column (formatted as currency)
  - Profit column (formatted as currency)  
  - Profit % column (formatted as percentage)
- **Ingredients table** now includes:
  - Cost column showing individual ingredient costs (formatted as currency)
  - Real-time cost calculation for each ingredient
  - Visual indicators for zero inventory quantities (marked with *)
- **Real-time updates** when data changes
- **Automatic recalculation** triggered by:
  - Inventory price changes
  - Inventory quantity changes
  - Adding/removing ingredients
  - Updating ingredient quantities

### 4. Database Enhancements
- **Schema migration** automatically adds CATEGORY column to existing databases
- **New methods** in `DatabaseManager`:
  - `calculateAllMenuItemCosts()` - Calculates costs for all menu items
  - `calculateMenuItemCost(int menuItemId)` - Calculates cost for specific menu item
- **Updated CSV export/import** to include category data

## Technical Implementation Details

### Divide-by-Zero Handling
The system handles divide-by-zero situations gracefully:
- When inventory quantity is 0, cost per unit defaults to $0.00
- Error messages logged for debugging
- Application continues to function without crashes

### Error Handling
- **Try-catch blocks** around all calculations
- **Graceful degradation** to zero cost if calculations fail
- **User-friendly error messages** for invalid inputs
- **Logging** of calculation errors for debugging

### Real-time Updates
Cost calculations are automatically triggered when:
1. Inventory item prices are modified (via table editing or update dialog)
2. Inventory item quantities are modified
3. Menu item ingredients are added, removed, or updated
4. New inventory items are added

## Usage Examples

### Adding Inventory Items with Categories
1. Click "Add Item" in the Inventory tab
2. Fill in Name, Price, Quantity, Unit of Measure
3. Select or enter a Category
4. Click OK - costs will automatically recalculate

### Viewing Menu Item Costs
1. Navigate to Menu Items tab
2. View the Ingredient Cost, Profit, and Profit % columns
3. Select a menu item to see its ingredients in the bottom panel
4. **NEW**: Each ingredient now shows its individual cost in the Cost column
5. Costs update automatically when ingredients or inventory change
6. Zero inventory quantities are marked with an asterisk (*) for easy identification

### Cost Calculation Example
For a Chocolate Cake menu item ($15.99) with ingredients:
- 2 kg Flour (from inventory: $2.50 for 50 kg) = $0.10
- 1 kg Sugar (from inventory: $1.75 for 25 kg) = $0.07  
- 6 Eggs (from inventory: $3.00 for 100 units) = $0.18
- 1 kg Butter (from inventory: $4.50 for 0 kg) = $0.00 * (divide-by-zero protection)

**Individual Ingredient Costs** (as shown in ingredients table):
```
ID | Name           | Qty | Unit | Cost
---|----------------|-----|------|----------
 1 | Flour          |   2 | kg   | $0.10
 2 | Sugar          |   1 | kg   | $0.07
 3 | Eggs           |   6 | units| $0.18
 4 | Butter         |   1 | kg   | $0.00 *
```

**Total Ingredient Cost: $0.35**
**Profit: $15.64**
**Profit Margin: 97.8%**

## Files Modified
- `InventoryItem.java` - Added category field and constructors
- `MenuItem.java` - Added cost calculation methods and profit calculations
- `DatabaseManager.java` - Updated schema, queries, and added cost calculation methods
- `BakeryInventoryApp.java` - Enhanced UI with new columns (including ingredient cost column) and real-time updates
- `sample_inventory.csv` - Updated with category examples

## Testing
A test class `TestCostCalculation.java` demonstrates:
- Correct cost calculations
- Divide-by-zero protection
- Profit margin calculations
- Error handling
- **NEW**: Individual ingredient cost display in table format

The implementation ensures robust, real-time cost tracking for bakery operations with comprehensive error handling and user-friendly interfaces. **The ingredients table now provides immediate visibility into the cost breakdown of each ingredient, making it easier to identify cost drivers and optimize recipes.** 