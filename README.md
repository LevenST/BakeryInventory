# Bakery Inventory App

## Overview
The Bakery Inventory App is a comprehensive Java application for managing bakery inventory and menu items with **real-time ingredient cost calculation**. The application provides detailed cost analysis, profit calculations, and inventory categorization to help bakery operators optimize their operations.

## ✨ Key Features

### Inventory Management
- ✅ **Add, update, and delete inventory items**
- ✅ **Categorization system** with predefined categories (Flour & Grains, Dairy, Sweeteners, etc.)
- ✅ **Unit of measure support** (kg, liters, units, etc.)
- ✅ **Real-time cost tracking** with automatic updates
- ✅ **CSV import/export** functionality

### Menu Item Management
- ✅ **Create and manage menu items** with descriptions and pricing
- ✅ **Ingredient management** - link inventory items to menu items
- ✅ **Real-time cost calculation** for each menu item
- ✅ **Profit analysis** with margin calculations
- ✅ **Automatic cost updates** when inventory prices change

### Advanced Cost Analysis
- 📊 **Ingredient cost breakdown** - see individual ingredient costs
- 💰 **Profit margin calculations** with percentage display
- 🔄 **Real-time updates** when data changes
- ⚠️ **Divide-by-zero protection** for zero inventory quantities
- 📈 **Visual cost indicators** in ingredient tables

### Data Management
- 💾 **H2 embedded database** with automatic schema migration
- 📄 **CSV export/import** for inventory, menu items, and ingredients
- 🔄 **Database backup and restore** functionality
- 🛡️ **Error handling** with graceful degradation

## Prerequisites
- **Java Development Kit (JDK) 17** or higher
- **Maven 3.6+** for dependency management
- **Any modern IDE** (VS Code, IntelliJ IDEA, Eclipse)

## Quick Start

### 1. Clone and Build
```bash
git clone <repository-url>
cd bakery-inventory-app
mvn clean compile
```

### 2. Run the Application
```bash
mvn exec:java -Dexec.mainClass="bakery_inentory.BakeryInventoryApp"
```

### 3. Load Sample Data (Optional)
The application includes sample CSV files you can import:
- `sample_inventory.csv` - Sample inventory items with categories
- `sample_menu_items.csv` - Sample menu items
- `sample_ingredients.csv` - Sample ingredient relationships

## 📋 User Guide

### Managing Inventory
1. **Navigate to the Inventory tab**
2. **Add items** with name, price, quantity, unit of measure, and category
3. **Edit items** by double-clicking table cells or using the Update button
4. **Categories help organize** your inventory (Dairy, Flour & Grains, etc.)

### Creating Menu Items
1. **Go to the Menu Items tab**
2. **Add menu items** with name, price, and description
3. **View cost analysis** in real-time:
   - Ingredient Cost column shows total ingredient cost
   - Profit column shows profit margin
   - Profit % column shows percentage margin

### Managing Ingredients
1. **Select a menu item** to see its ingredients in the bottom panel
2. **Add ingredients** by linking inventory items with required quantities
3. **View individual costs** in the Cost column
4. **Update quantities** and see costs change in real-time

### Cost Calculation Example
For a "Chocolate Cake" ($15.99):
```
Ingredients Table:
ID | Name     | Qty | Unit  | Cost
---|----------|-----|-------|-------
1  | Flour    | 2   | kg    | $0.10
2  | Sugar    | 1   | kg    | $0.07
3  | Eggs     | 6   | units | $0.18
4  | Butter   | 1   | kg    | $0.00 *

Total Ingredient Cost: $0.35
Profit: $15.64
Profit Margin: 97.8%
```
*Zero inventory quantity - divide-by-zero protection applied*

## 🔧 Technical Details

### Cost Calculation Formula
```
For each ingredient:
Cost per unit = Inventory Price ÷ Inventory Quantity
Ingredient cost = Cost per unit × Required quantity
Total cost = Sum of all ingredient costs
```

### Database Schema
- **INVENTORY** - Items with ID, name, price, quantity, unit, category
- **MENU_ITEMS** - Menu items with ID, name, price, description
- **MENU_ITEM_INGREDIENTS** - Relationships between menu items and inventory

### Error Handling
- ✅ **Divide-by-zero protection** for zero inventory quantities
- ✅ **Input validation** with user-friendly error messages
- ✅ **Graceful degradation** if calculations fail
- ✅ **Database transaction safety**

## 🧪 Testing
Run the test suite to verify functionality:
```bash
mvn test-compile
java -cp "target/classes;target/test-classes" bakery_inentory.TestCostCalculation
```

## 📁 Project Structure
```
src/
├── main/java/bakery_inentory/
│   ├── BakeryInventoryApp.java      # Main application UI
│   ├── DatabaseManager.java         # Database operations
│   ├── InventoryItem.java           # Inventory item model
│   ├── MenuItem.java                # Menu item model with cost calculations
│   ├── MenuItemIngredient.java      # Ingredient relationship model
│   └── UnitOfMeasure.java          # Units enum
├── test/java/bakery_inentory/
│   └── TestCostCalculation.java     # Cost calculation tests
└── sample data files (*.csv)
```

## 🚀 Recent Updates
- ✅ **Added ingredient cost calculation** with real-time updates
- ✅ **Implemented inventory categories** for better organization
- ✅ **Enhanced UI** with cost columns and profit analysis
- ✅ **Added individual ingredient cost display** in ingredients table
- ✅ **Improved error handling** with divide-by-zero protection
- ✅ **Updated database schema** with automatic migration

## 🤝 Contributing
1. Fork the repository
2. Create a feature branch
3. Make your changes with tests
4. Submit a pull request

## 📄 License
This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

*For detailed feature documentation, see [FEATURE_SUMMARY.md](FEATURE_SUMMARY.md)*
