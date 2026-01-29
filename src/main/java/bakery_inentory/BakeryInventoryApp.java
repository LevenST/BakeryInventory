package bakery_inentory;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.List;

public class BakeryInventoryApp {
    private JFrame frame;
    private JTable inventoryTable;
    private JTable menuItemsTable;
    private JTable ingredientsTable;
    private DefaultTableModel inventoryModel;
    private DefaultTableModel menuItemsModel;
    private DefaultTableModel ingredientsModel;
    private DatabaseManager dbManager;
    private JTabbedPane tabbedPane;
    private boolean isRefreshingMenuItems = false;

    public BakeryInventoryApp() {
        dbManager = new DatabaseManager();
        dbManager.createTable();

        frame = new JFrame("Bakery Inventory App");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(800, 600);

        // Create and set menu bar
        createMenuBar();

        tabbedPane = new JTabbedPane();

        // Inventory Tab
        JPanel inventoryPanel = createInventoryPanel();
        tabbedPane.addTab("Inventory", inventoryPanel);

        // Menu Items Tab
        JPanel menuItemsPanel = createMenuItemsPanel();
        tabbedPane.addTab("Menu Items", menuItemsPanel);

        frame.getContentPane().add(tabbedPane, BorderLayout.CENTER);
        frame.setVisible(true);

        loadInventoryItems();
        loadMenuItems();
    }

    private JPanel createInventoryPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout(FlowLayout.CENTER));

        JButton addButton = new JButton("Add Item");
        addButton.addActionListener(e -> addInventoryItem());
        addButton.setMnemonic(KeyEvent.VK_A);
        addButton.setToolTipText("Ctrl + A");

        JButton updateButton = new JButton("Update Item");
        updateButton.addActionListener(e -> updateInventoryItem());
        updateButton.setMnemonic(KeyEvent.VK_U);
        updateButton.setToolTipText("Ctrl + U");

        JButton deleteButton = new JButton("Delete Item");
        deleteButton.addActionListener(e -> deleteInventoryItem());
        deleteButton.setMnemonic(KeyEvent.VK_D);
        deleteButton.setToolTipText("Del");

        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);

        panel.add(buttonPanel, BorderLayout.NORTH);

        inventoryModel = new DefaultTableModel();
        inventoryModel.addColumn("ID");
        inventoryModel.addColumn("Name");
        inventoryModel.addColumn("Price");
        inventoryModel.addColumn("Quantity");
        inventoryModel.addColumn("Unit of Measure");
        inventoryModel.addColumn("Category");

        inventoryTable = new JTable(inventoryModel);
        inventoryTable.setAutoCreateRowSorter(true);
        inventoryTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting())
                return;
            int selectedRow = inventoryTable.getSelectedRow();
            deleteButton.setEnabled(selectedRow != -1);
            updateButton.setEnabled(selectedRow != -1);
        });

        inventoryTable.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "delete");
        inventoryTable.getActionMap().put("delete", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                deleteInventoryItem();
            }
        });

        inventoryTable.getModel().addTableModelListener(e -> {
            if (e.getType() == TableModelEvent.UPDATE) {
                int row = e.getFirstRow();
                int column = e.getColumn();
                try {
                    // Get unit of measure from table or use default
                    String unitString = inventoryModel.getValueAt(row, 4).toString();
                    String category = inventoryModel.getValueAt(row, 5).toString();
                    UnitOfMeasure unit = UnitOfMeasure.fromString(unitString);
                    
                    InventoryItem item = new InventoryItem(
                            (int) inventoryModel.getValueAt(row, 0), // ID
                            inventoryModel.getValueAt(row, 1).toString(), // Name
                            Double.parseDouble(inventoryModel.getValueAt(row, 2).toString()), // Price
                            (int) inventoryModel.getValueAt(row, 3), // Quantity
                            unit, // Unit of Measure
                            category // Category
                    );
                    dbManager.updateItem(item);
                    // Recalculate menu item costs when inventory changes
                    updateMenuItemCosts();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(frame,
                            "Invalid input for Price. Please enter a valid number.",
                            "Input Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(inventoryTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createMenuItemsPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BorderLayout());

        // Split pane to show menu items and their ingredients
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.5); // Equal resize weight

        // Top panel for menu items
        JPanel topPanel = new JPanel(new BorderLayout());

        JPanel menuButtonPanel = new JPanel();
        menuButtonPanel.setLayout(new FlowLayout(FlowLayout.CENTER));

        JButton addMenuButton = new JButton("Add Menu Item");
        addMenuButton.addActionListener(e -> addMenuItem());

        JButton updateMenuButton = new JButton("Update Menu Item");
        updateMenuButton.addActionListener(e -> updateMenuItem());

        JButton deleteMenuButton = new JButton("Delete Menu Item");
        deleteMenuButton.addActionListener(e -> deleteMenuItem());

        menuButtonPanel.add(addMenuButton);
        menuButtonPanel.add(updateMenuButton);
        menuButtonPanel.add(deleteMenuButton);

        topPanel.add(menuButtonPanel, BorderLayout.NORTH);

        menuItemsModel = new DefaultTableModel();
        menuItemsModel.addColumn("ID");
        menuItemsModel.addColumn("Name");
        menuItemsModel.addColumn("Price");
        menuItemsModel.addColumn("Description");
        menuItemsModel.addColumn("Ingredient Cost");
        menuItemsModel.addColumn("Profit");
        menuItemsModel.addColumn("Profit %");

        menuItemsTable = new JTable(menuItemsModel);
        menuItemsTable.setAutoCreateRowSorter(true);
        menuItemsTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting())
                return;
            // When we refresh the menu table, Swing may momentarily clear selection and
            // fire selection events; we should not clear the ingredients table in that case.
            if (isRefreshingMenuItems) {
                return;
            }
            int selectedRow = menuItemsTable.getSelectedRow();
            deleteMenuButton.setEnabled(selectedRow != -1);
            updateMenuButton.setEnabled(selectedRow != -1);

            if (selectedRow != -1) {
                int modelRow = menuItemsTable.convertRowIndexToModel(selectedRow);
                int menuItemId = (int) menuItemsModel.getValueAt(modelRow, 0);
                loadMenuItemIngredients(menuItemId);
            } else {
                if (ingredientsModel != null) {
                    ingredientsModel.setRowCount(0);
                }
            }
        });

        JScrollPane menuScrollPane = new JScrollPane(menuItemsTable);
        topPanel.add(menuScrollPane, BorderLayout.CENTER);

        // Bottom panel for ingredients
        JPanel bottomPanel = new JPanel(new BorderLayout());

        JPanel ingredientButtonPanel = new JPanel();
        ingredientButtonPanel.setLayout(new FlowLayout(FlowLayout.CENTER));

        JButton addIngredientButton = new JButton("Add Ingredient");
        addIngredientButton.addActionListener(e -> addIngredient());

        JButton removeIngredientButton = new JButton("Remove Ingredient");
        removeIngredientButton.addActionListener(e -> removeIngredient());

        JButton updateIngredientButton = new JButton("Update Ingredient");
        updateIngredientButton.addActionListener(e -> updateIngredient());
        ingredientButtonPanel.add(updateIngredientButton);

        ingredientButtonPanel.add(addIngredientButton);
        ingredientButtonPanel.add(removeIngredientButton);

        bottomPanel.add(ingredientButtonPanel, BorderLayout.NORTH);

        ingredientsModel = new DefaultTableModel();
        ingredientsModel.addColumn("Inventory ID");
        ingredientsModel.addColumn("Ingredient Name");
        ingredientsModel.addColumn("Quantity");
        ingredientsModel.addColumn("Unit of Measure");
        ingredientsModel.addColumn("Cost");

        ingredientsTable = new JTable(ingredientsModel);

        JScrollPane ingredientsScrollPane = new JScrollPane(ingredientsTable);
        bottomPanel.add(ingredientsScrollPane, BorderLayout.CENTER);

        // Add panels to split pane
        splitPane.setTopComponent(topPanel);
        splitPane.setBottomComponent(bottomPanel);

        panel.add(splitPane, BorderLayout.CENTER);

        return panel;
    }

    private void loadInventoryItems() {
        inventoryModel.setRowCount(0);
        List<InventoryItem> items = dbManager.getAllItems();
        for (InventoryItem item : items) {
            inventoryModel.addRow(new Object[]{item.getId(), item.getName(), item.getPrice(), item.getQuantity(), item.getUnitOfMeasure().toString(), item.getCategory()});
        }
    }

    private void addInventoryItem() {
        // We use a loop to allow the user to correct invalid inputs
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JTextField nameField = new JTextField(20);
        JTextField priceField = new JTextField(20);
        JTextField quantityField = new JTextField(20);
        JComboBox<UnitOfMeasure> unitCombo = new JComboBox<>(UnitOfMeasure.values());
        unitCombo.setSelectedItem(UnitOfMeasure.UNITS); // Default selection
        
        // Add category field with common categories
        String[] commonCategories = {"General", "Flour & Grains", "Dairy", "Sweeteners", "Fats & Oils", 
                                   "Spices & Seasonings", "Fruits", "Nuts", "Chocolate", "Equipment"};
        JComboBox<String> categoryCombo = new JComboBox<>(commonCategories);
        categoryCombo.setEditable(true); // Allow custom categories
        categoryCombo.setSelectedItem("General"); // Default selection

        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Price:"));
        panel.add(priceField);
        panel.add(new JLabel("Quantity:"));
        panel.add(quantityField);
        panel.add(new JLabel("Unit of Measure:"));
        panel.add(unitCombo);
        panel.add(new JLabel("Category:"));
        panel.add(categoryCombo);

        while (true) {
            int result = JOptionPane.showConfirmDialog(frame, panel, "Add Item", JOptionPane.OK_CANCEL_OPTION);
            if (result != JOptionPane.OK_OPTION) {
                // User cancelled; exit without adding
                return;
            }

            String name = nameField.getText().trim();
            String priceText = priceField.getText().trim();
            String qtyText = quantityField.getText().trim();
            String category = categoryCombo.getSelectedItem().toString().trim();

            // Validate name is not empty
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(frame,
                        "Name cannot be empty.",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                continue;
            }

            double price;
            int quantity;

            // Validate price is a non-negative number
            try {
                price = Double.parseDouble(priceText);
                if (price < 0) {
                    throw new NumberFormatException("Negative value");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame,
                        "Please enter a valid non-negative number for Price.",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                continue; // back to dialog
            }

            // Validate quantity is a non-negative integer
            try {
                quantity = Integer.parseInt(qtyText);
                if (quantity < 0) {
                    throw new NumberFormatException("Negative value");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame,
                        "Please enter a valid non-negative integer for Quantity.",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                continue; // back to dialog
            }

            // All inputs valid; attempt to add item
            int newId = dbManager.getMaxItemId() + 1; // Get max ID and increment
            UnitOfMeasure selectedUnit = (UnitOfMeasure) unitCombo.getSelectedItem();
            InventoryItem item = new InventoryItem(newId, name, price, quantity, selectedUnit, category);
            try {
                dbManager.addItem(item);
            } catch (Exception dbEx) {
                // Handle potential database errors
                JOptionPane.showMessageDialog(frame,
                        "Error saving item to the database: " + dbEx.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Refresh table and update menu item costs
            loadInventoryItems();
            updateMenuItemCosts(); // Update costs when new inventory item is added
            break;
        }
    }

    private void updateInventoryItem() {
        int row = inventoryTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(frame, "Please select an item to update.");
            return;
        }

        // Convert view row index to model row index in case sorting is enabled
        int modelRow = inventoryTable.convertRowIndexToModel(row);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JTextField nameField = new JTextField(inventoryModel.getValueAt(modelRow, 1).toString(), 20);
        JTextField priceField = new JTextField(inventoryModel.getValueAt(modelRow, 2).toString(), 20);
        JTextField quantityField = new JTextField(inventoryModel.getValueAt(modelRow, 3).toString(), 20);
        
        // Get current unit of measure and set up combo box
        String currentUnitString = inventoryModel.getValueAt(modelRow, 4).toString();
        UnitOfMeasure currentUnit = UnitOfMeasure.fromString(currentUnitString);
        JComboBox<UnitOfMeasure> unitCombo = new JComboBox<>(UnitOfMeasure.values());
        unitCombo.setSelectedItem(currentUnit);
        
        // Get current category and set up combo box
        String currentCategory = inventoryModel.getValueAt(modelRow, 5).toString();
        String[] commonCategories = {"General", "Flour & Grains", "Dairy", "Sweeteners", "Fats & Oils", 
                                   "Spices & Seasonings", "Fruits", "Nuts", "Chocolate", "Equipment"};
        JComboBox<String> categoryCombo = new JComboBox<>(commonCategories);
        categoryCombo.setEditable(true); // Allow custom categories
        categoryCombo.setSelectedItem(currentCategory);

        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Price:"));
        panel.add(priceField);
        panel.add(new JLabel("Quantity:"));
        panel.add(quantityField);
        panel.add(new JLabel("Unit of Measure:"));
        panel.add(unitCombo);
        panel.add(new JLabel("Category:"));
        panel.add(categoryCombo);

        int result = JOptionPane.showConfirmDialog(frame, panel, "Update Item", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText();
            double price = Double.parseDouble(priceField.getText());
            int quantity = Integer.parseInt(quantityField.getText());
            UnitOfMeasure selectedUnit = (UnitOfMeasure) unitCombo.getSelectedItem();
            String category = categoryCombo.getSelectedItem().toString();

            InventoryItem item = new InventoryItem((int) inventoryModel.getValueAt(modelRow, 0), name, price, quantity, selectedUnit, category);
            dbManager.updateItem(item);
            loadInventoryItems();
            updateMenuItemCosts(); // Update costs when inventory item is modified
        }
    }

    private void deleteInventoryItem() {
        int row = inventoryTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(frame, "Please select an item to delete.");
            return;
        }

        // Convert view row index to model row index in case sorting is enabled
        int modelRow = inventoryTable.convertRowIndexToModel(row);

        int id = (int) inventoryModel.getValueAt(modelRow, 0);
        dbManager.deleteItem(id);
        loadInventoryItems();
    }

    // Menu item methods
    private void loadMenuItems() {
        Integer selectedMenuItemId = getSelectedMenuItemId();

        isRefreshingMenuItems = true;
        try {
            menuItemsModel.setRowCount(0);
            List<MenuItem> items = dbManager.calculateAllMenuItemCosts();
            for (MenuItem item : items) {
                menuItemsModel.addRow(new Object[]{
                    item.getId(),
                    item.getName(),
                    item.getPrice(),
                    item.getDescription(),
                    String.format("$%.2f", item.getTotalIngredientCost()),
                    String.format("$%.2f", item.getProfit()),
                    String.format("%.1f%%", item.getProfitMarginPercentage())
                });
            }
        } finally {
            isRefreshingMenuItems = false;
        }

        // Restore selection (and ingredient list) after refresh so ingredients never "vanish"
        // just because menu item costs/details were updated.
        if (selectedMenuItemId != null) {
            boolean reselected;
            isRefreshingMenuItems = true;
            try {
                reselected = selectMenuItemById(selectedMenuItemId);
            } finally {
                isRefreshingMenuItems = false;
            }

            if (reselected) {
                loadMenuItemIngredients(selectedMenuItemId);
            } else if (ingredientsModel != null) {
                ingredientsModel.setRowCount(0);
            }
        }
    }

    private Integer getSelectedMenuItemId() {
        if (menuItemsTable == null || menuItemsModel == null) {
            return null;
        }
        int viewRow = menuItemsTable.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = menuItemsTable.convertRowIndexToModel(viewRow);
        return (Integer) menuItemsModel.getValueAt(modelRow, 0);
    }

    private boolean selectMenuItemById(int menuItemId) {
        if (menuItemsTable == null || menuItemsModel == null) {
            return false;
        }
        for (int modelRow = 0; modelRow < menuItemsModel.getRowCount(); modelRow++) {
            Object idObj = menuItemsModel.getValueAt(modelRow, 0);
            if (idObj instanceof Integer && ((Integer) idObj) == menuItemId) {
                int viewRow = menuItemsTable.convertRowIndexToView(modelRow);
                if (viewRow >= 0) {
                    menuItemsTable.getSelectionModel().setSelectionInterval(viewRow, viewRow);
                    menuItemsTable.scrollRectToVisible(menuItemsTable.getCellRect(viewRow, 0, true));
                    return true;
                }
                return false;
            }
        }
        return false;
    }
    
    private void loadMenuItemIngredients(int menuItemId) {
        ingredientsModel.setRowCount(0);
        List<MenuItemIngredient> ingredients = dbManager.getMenuItemIngredients(menuItemId);
        List<InventoryItem> inventoryItems = dbManager.getAllItems(); // Get current inventory for cost calculation
        
        for (MenuItemIngredient ingredient : ingredients) {
            // Calculate the cost for this ingredient
            double ingredientCost = 0.0;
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
                    ingredientCost = costPerUnit * ingredient.getQuantity();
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
            
            ingredientsModel.addRow(new Object[]{
                ingredient.getInventoryItemId(), 
                ingredient.getInventoryItemName(), 
                ingredient.getQuantity(),
                ingredient.getUnitOfMeasure(),
                costDisplay // Add the calculated cost
            });
        }
    }

    private void addMenuItem() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JTextField nameField = new JTextField(20);
        JTextField priceField = new JTextField(20);
        JTextArea descriptionArea = new JTextArea(5, 20);
        descriptionArea.setLineWrap(true);
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);

        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Price:"));
        panel.add(priceField);
        panel.add(new JLabel("Description:"));
        panel.add(descScrollPane);

        while (true) {
            int result = JOptionPane.showConfirmDialog(frame, panel, "Add Menu Item", JOptionPane.OK_CANCEL_OPTION);
            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            String name = nameField.getText().trim();
            String priceText = priceField.getText().trim();
            String description = descriptionArea.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(frame,
                        "Name cannot be empty.",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                continue;
            }

            double price;
            try {
                price = Double.parseDouble(priceText);
                if (price < 0) {
                    throw new NumberFormatException("Negative value");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame,
                        "Please enter a valid non-negative number for Price.",
                        "Input Error",
                        JOptionPane.ERROR_MESSAGE);
                continue;
            }

            int newId = dbManager.getMaxMenuItemId() + 1;
            MenuItem item = new MenuItem(newId, name, price, description);
            try {
                dbManager.addMenuItem(item);
            } catch (Exception dbEx) {
                JOptionPane.showMessageDialog(frame,
                        "Error saving menu item to the database: " + dbEx.getMessage(),
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            loadMenuItems();
            break;
        }
    }

    private void updateMenuItem() {
        int row = menuItemsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a menu item to update.");
            return;
        }

        // Convert view row index to model row index in case sorting is enabled
        int modelRow = menuItemsTable.convertRowIndexToModel(row);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JTextField nameField = new JTextField(menuItemsModel.getValueAt(modelRow, 1).toString(), 20);
        JTextField priceField = new JTextField(menuItemsModel.getValueAt(modelRow, 2).toString(), 20);
        JTextArea descriptionArea = new JTextArea(menuItemsModel.getValueAt(modelRow, 3).toString(), 5, 20);
        descriptionArea.setLineWrap(true);
        JScrollPane descScrollPane = new JScrollPane(descriptionArea);

        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Price:"));
        panel.add(priceField);
        panel.add(new JLabel("Description:"));
        panel.add(descScrollPane);

        int result = JOptionPane.showConfirmDialog(frame, panel, "Update Menu Item", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Name cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            double price;
            try {
                price = Double.parseDouble(priceField.getText().trim());
                if (price < 0) {
                    throw new NumberFormatException();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, 
                        "Please enter a valid non-negative number for Price.", 
                        "Input Error", 
                        JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            String description = descriptionArea.getText().trim();

            MenuItem item = new MenuItem(
                    (int) menuItemsModel.getValueAt(modelRow, 0), 
                    name, 
                    price, 
                    description);
            dbManager.updateMenuItem(item);
            loadMenuItems();
        }
    }

    private void deleteMenuItem() {
        int row = menuItemsTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a menu item to delete.");
            return;
        }

        int modelRow = menuItemsTable.convertRowIndexToModel(row);
        int id = (int) menuItemsModel.getValueAt(modelRow, 0);
        int confirm = JOptionPane.showConfirmDialog(
                frame, 
                "Are you sure you want to delete this menu item and all its ingredients?", 
                "Confirm Delete", 
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            dbManager.deleteMenuItem(id);
            loadMenuItems();
            ingredientsModel.setRowCount(0); // Clear ingredients table
        }
    }

    private void addIngredient() {
        int menuRow = menuItemsTable.getSelectedRow();
        if (menuRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a menu item first.");
            return;
        }
        
        int menuModelRow = menuItemsTable.convertRowIndexToModel(menuRow);
        int menuItemId = (int) menuItemsModel.getValueAt(menuModelRow, 0);
        
        // Get all inventory items
        List<InventoryItem> inventoryItems = dbManager.getAllItems();
        if (inventoryItems.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "No inventory items available to add as ingredients.");
            return;
        }
        
        // Create a combo box with inventory items
        JComboBox<String> itemCombo = new JComboBox<>();
        for (InventoryItem item : inventoryItems) {
            itemCombo.addItem(item.getId() + " - " + item.getName());
        }
        
        JTextField quantityField = new JTextField("1", 5);
        JComboBox<UnitOfMeasure> unitCombo = new JComboBox<>(UnitOfMeasure.values());
        unitCombo.setSelectedItem(UnitOfMeasure.UNITS); // Default selection

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.add(new JLabel("Select Ingredient:"));
        panel.add(itemCombo);
        panel.add(new JLabel("Quantity:"));
        panel.add(quantityField);
        panel.add(new JLabel("Unit of Measure:"));
        panel.add(unitCombo);

        int result = JOptionPane.showConfirmDialog(frame, panel, "Add Ingredient", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                int quantity = Integer.parseInt(quantityField.getText().trim());
                if (quantity <= 0) {
                    throw new NumberFormatException();
                }
                
                String selected = (String) itemCombo.getSelectedItem();
                int inventoryItemId = Integer.parseInt(selected.split(" - ")[0]);
                UnitOfMeasure selectedUnit = (UnitOfMeasure) unitCombo.getSelectedItem();
                
                dbManager.addMenuItemIngredient(menuItemId, inventoryItemId, quantity, selectedUnit);
                loadMenuItemIngredients(menuItemId);
                updateMenuItemCosts(); // Recalculate costs when ingredients change
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, 
                        "Please enter a valid positive integer for quantity.", 
                        "Input Error", 
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void removeIngredient() {
        int menuRow = menuItemsTable.getSelectedRow();
        int ingredientRow = ingredientsTable.getSelectedRow();
        
        if (menuRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a menu item first.");
            return;
        }
        
        if (ingredientRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select an ingredient to remove.");
            return;
        }
        
        int menuModelRow = menuItemsTable.convertRowIndexToModel(menuRow);
        int menuItemId = (int) menuItemsModel.getValueAt(menuModelRow, 0);
        int inventoryItemId = (int) ingredientsModel.getValueAt(ingredientRow, 0);
        
        int confirm = JOptionPane.showConfirmDialog(
                frame, 
                "Are you sure you want to remove this ingredient from the menu item?", 
                "Confirm Remove", 
                JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            dbManager.removeMenuItemIngredient(menuItemId, inventoryItemId);
            loadMenuItemIngredients(menuItemId);
            updateMenuItemCosts(); // Recalculate costs when ingredients are removed
        }
    }

    private void updateIngredient() {
        int menuRow = menuItemsTable.getSelectedRow();
        int ingredientRow = ingredientsTable.getSelectedRow();

        if (menuRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select a menu item first.");
            return;
        }

        if (ingredientRow == -1) {
            JOptionPane.showMessageDialog(frame, "Please select an ingredient to update.");
            return;
        }

        int menuModelRow = menuItemsTable.convertRowIndexToModel(menuRow);
        int menuItemId = (int) menuItemsModel.getValueAt(menuModelRow, 0);
        int inventoryItemId = (int) ingredientsModel.getValueAt(ingredientRow, 0);
        Object currentUnitObj = ingredientsModel.getValueAt(ingredientRow, 3);
        int currentQuantity = (int) ingredientsModel.getValueAt(ingredientRow, 2);

        // Handle both UnitOfMeasure objects and strings for backward compatibility
        UnitOfMeasure currentUnit;
        if (currentUnitObj instanceof UnitOfMeasure) {
            currentUnit = (UnitOfMeasure) currentUnitObj;
        } else {
            currentUnit = UnitOfMeasure.fromString(currentUnitObj.toString());
        }
        
        JTextField quantityField = new JTextField(String.valueOf(currentQuantity), 5);
        JComboBox<UnitOfMeasure> unitCombo = new JComboBox<>(UnitOfMeasure.values());
        unitCombo.setSelectedItem(currentUnit);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        
        // Add the quantity field first
        panel.add(new JLabel("Quantity:"));
        panel.add(quantityField);
        
        // Then add the unit of measure field
        panel.add(new JLabel("Unit of Measure:"));
        panel.add(unitCombo);

        int result = JOptionPane.showConfirmDialog(frame, panel, "Update Ingredient", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try {
                int quantity = Integer.parseInt(quantityField.getText().trim());
                if (quantity <= 0) {
                    throw new NumberFormatException();
                }

                UnitOfMeasure selectedUnit = (UnitOfMeasure) unitCombo.getSelectedItem();

                dbManager.updateMenuItemIngredient(menuItemId, inventoryItemId, quantity, selectedUnit);
                loadMenuItemIngredients(menuItemId);
                updateMenuItemCosts(); // Recalculate costs when ingredient quantities change

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(frame, 
                        "Please enter a valid positive integer for quantity.", 
                        "Input Error", 
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File Menu
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic(KeyEvent.VK_F);

        // Import/Export submenu
        JMenu importExportMenu = new JMenu("Import/Export");

        JMenuItem exportInventoryCSV = new JMenuItem("Export Inventory to CSV");
        exportInventoryCSV.addActionListener(e -> exportInventoryToCSV());

        JMenuItem importInventoryCSV = new JMenuItem("Import Inventory from CSV");
        importInventoryCSV.addActionListener(e -> importInventoryFromCSV());

        JMenuItem exportMenuItemsCSV = new JMenuItem("Export Menu Items to CSV");
        exportMenuItemsCSV.addActionListener(e -> exportMenuItemsToCSV());

        JMenuItem importMenuItemsCSV = new JMenuItem("Import Menu Items from CSV");
        importMenuItemsCSV.addActionListener(e -> importMenuItemsFromCSV());

        JMenuItem exportIngredientsCSV = new JMenuItem("Export Menu Item Ingredients to CSV");
        exportIngredientsCSV.addActionListener(e -> exportIngredientsToCSV());

        JMenuItem importIngredientsCSV = new JMenuItem("Import Menu Item Ingredients from CSV");
        importIngredientsCSV.addActionListener(e -> importIngredientsFromCSV());

        importExportMenu.add(exportInventoryCSV);
        importExportMenu.add(importInventoryCSV);
        importExportMenu.addSeparator();
        importExportMenu.add(exportMenuItemsCSV);
        importExportMenu.add(importMenuItemsCSV);
        importExportMenu.addSeparator();
        importExportMenu.add(exportIngredientsCSV);
        importExportMenu.add(importIngredientsCSV);

        // Database backup/restore submenu
        JMenu databaseMenu = new JMenu("Database");

        JMenuItem backupDatabase = new JMenuItem("Backup Database");
        backupDatabase.addActionListener(e -> backupDatabase());

        JMenuItem restoreDatabase = new JMenuItem("Restore Database");
        restoreDatabase.addActionListener(e -> restoreDatabase());

        databaseMenu.add(backupDatabase);
        databaseMenu.add(restoreDatabase);

        fileMenu.add(importExportMenu);
        fileMenu.addSeparator();
        fileMenu.add(databaseMenu);
        fileMenu.addSeparator();

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> System.exit(0));
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);
        frame.setJMenuBar(menuBar);
    }

    private void exportInventoryToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));
        fileChooser.setSelectedFile(new File("inventory.csv"));

        int result = fileChooser.showSaveDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }

            try {
                dbManager.exportInventoryToCSV(file.getAbsolutePath());
                JOptionPane.showMessageDialog(frame, 
                        "Inventory exported successfully to " + file.getName(), 
                        "Export Successful", 
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(frame, 
                        "Error exporting inventory: " + e.getMessage(), 
                        "Export Error", 
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void importInventoryFromCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));

        int result = fileChooser.showOpenDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();

            int choice = JOptionPane.showOptionDialog(frame,
                    "How would you like to import the data?",
                    "Import Options",
                    JOptionPane.YES_NO_CANCEL_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    new String[]{"Append", "Replace All", "Cancel"},
                    "Append");

            if (choice == JOptionPane.CANCEL_OPTION || choice == JOptionPane.CLOSED_OPTION) {
                return;
            }

            boolean replaceAll = (choice == 1);

            try {
                int imported = dbManager.importInventoryFromCSV(file.getAbsolutePath(), replaceAll);
                loadInventoryItems();
                JOptionPane.showMessageDialog(frame, 
                        "Successfully imported " + imported + " inventory items from " + file.getName(), 
                        "Import Successful", 
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(frame, 
                        "Error importing inventory: " + e.getMessage(), 
                        "Import Error", 
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportMenuItemsToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));
        fileChooser.setSelectedFile(new File("menu_items.csv"));

        int result = fileChooser.showSaveDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }

            try {
                dbManager.exportMenuItemsToCSV(file.getAbsolutePath());
                JOptionPane.showMessageDialog(frame, 
                        "Menu items exported successfully to " + file.getName(), 
                        "Export Successful", 
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(frame, 
                        "Error exporting menu items: " + e.getMessage(), 
                        "Export Error", 
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void importMenuItemsFromCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));

        int result = fileChooser.showOpenDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();

            int choice = JOptionPane.showOptionDialog(frame,
                    "How would you like to import the data?",
                    "Import Options",
                    JOptionPane.YES_NO_CANCEL_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    new String[]{"Append", "Replace All", "Cancel"},
                    "Append");

            if (choice == JOptionPane.CANCEL_OPTION || choice == JOptionPane.CLOSED_OPTION) {
                return;
            }

            boolean replaceAll = (choice == 1);

            try {
                int imported = dbManager.importMenuItemsFromCSV(file.getAbsolutePath(), replaceAll);
                loadMenuItems();
                JOptionPane.showMessageDialog(frame, 
                        "Successfully imported " + imported + " menu items from " + file.getName(), 
                        "Import Successful", 
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(frame, 
                        "Error importing menu items: " + e.getMessage(), 
                        "Import Error", 
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void backupDatabase() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("ZIP Files", "zip"));
        fileChooser.setSelectedFile(new File("bakery_backup.zip"));

        int result = fileChooser.showSaveDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".zip")) {
                file = new File(file.getAbsolutePath() + ".zip");
            }

            try {
                dbManager.backupDatabase(file.getAbsolutePath());
                JOptionPane.showMessageDialog(frame, 
                        "Database backed up successfully to " + file.getName(), 
                        "Backup Successful", 
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(frame, 
                        "Error backing up database: " + e.getMessage(), 
                        "Backup Error", 
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void restoreDatabase() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("ZIP Files", "zip"));

        int result = fileChooser.showOpenDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();

            int choice = JOptionPane.showConfirmDialog(frame,
                    "Are you sure you want to restore the database from " + file.getName() + "?\n" +
                    "This will replace all current data!",
                    "Confirm Database Restore",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);

            if (choice == JOptionPane.YES_OPTION) {
                try {
                    dbManager.restoreDatabase(file.getAbsolutePath());
                    loadInventoryItems();
                    loadMenuItems();
                    JOptionPane.showMessageDialog(frame, 
                            "Database restored successfully from " + file.getName(), 
                            "Restore Successful", 
                            JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(frame, 
                            "Error restoring database: " + e.getMessage(), 
                            "Restore Error", 
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void exportIngredientsToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));
        fileChooser.setSelectedFile(new File("menu_item_ingredients.csv"));

        int result = fileChooser.showSaveDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".csv")) {
                file = new File(file.getAbsolutePath() + ".csv");
            }

            try {
                dbManager.exportIngredientsToCSV(file.getAbsolutePath());
                JOptionPane.showMessageDialog(frame, 
                        "Menu item ingredients exported successfully to " + file.getName(), 
                        "Export Successful", 
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(frame, 
                        "Error exporting ingredients: " + e.getMessage(), 
                        "Export Error", 
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void importIngredientsFromCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files", "csv"));

        int result = fileChooser.showOpenDialog(frame);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = fileChooser.getSelectedFile();

            int choice = JOptionPane.showOptionDialog(frame,
                    "How would you like to import the ingredient data?",
                    "Import Options",
                    JOptionPane.YES_NO_CANCEL_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    new String[]{"Append", "Replace All", "Cancel"},
                    "Append");

            if (choice == JOptionPane.CANCEL_OPTION || choice == JOptionPane.CLOSED_OPTION) {
                return;
            }

            boolean replaceAll = (choice == 1);

            try {
                int imported = dbManager.importIngredientsFromCSV(file.getAbsolutePath(), replaceAll);
                // Refresh ingredients view if currently viewing menu items
                if (menuItemsTable.getSelectedRow() != -1) {
                    int selectedViewRow = menuItemsTable.getSelectedRow();
                    int selectedModelRow = menuItemsTable.convertRowIndexToModel(selectedViewRow);
                    int selectedMenuItemId = (int) menuItemsModel.getValueAt(selectedModelRow, 0);
                    loadMenuItemIngredients(selectedMenuItemId);
                }
                JOptionPane.showMessageDialog(frame, 
                        "Successfully imported " + imported + " ingredient relationships from " + file.getName(), 
                        "Import Successful", 
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(frame, 
                        "Error importing ingredients: " + e.getMessage(), 
                        "Import Error", 
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * Update menu item costs when inventory changes.
     * This ensures real-time cost calculation updates.
     */
    private void updateMenuItemCosts() {
        // Reload menu items with recalculated costs
        loadMenuItems();
    }

    public static void main(String[] args) {
        new BakeryInventoryApp();
    }
}