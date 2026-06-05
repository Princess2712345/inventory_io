package com.example.myinventory;

public class InventoryItem {
    private final int id;
    private final String sku;
    private final String itemName;
    private final String itemQuantity;
    private final String itemCategory;
    private final String unit;
    private final int reorderLevel;
    private final String storageLocation;

    public InventoryItem(int id, String sku, String itemName, String itemQuantity, String itemCategory,
                         String unit, int reorderLevel, String storageLocation) {
        this.id = id;
        this.sku = sku;
        this.itemName = itemName;
        this.itemQuantity = itemQuantity;
        this.itemCategory = itemCategory;
        this.unit = unit;
        this.reorderLevel = reorderLevel;
        this.storageLocation = storageLocation;
    }

    public int getId() { return id; }
    public String getSku() { return sku; }
    public String getItemName() { return itemName; }
    public String getItemCategory() { return itemCategory; }
    public String getItemQuantity() { return itemQuantity; }
    public String getUnit() { return unit; }
    public int getReorderLevel() { return reorderLevel; }
    public String getStorageLocation() { return storageLocation; }

    public String getStockStatus() {
        try {
            int qty = Integer.parseInt(itemQuantity);
            if (qty <= 0) return "Out of Stock";
            if (qty <= reorderLevel) return "Low Stock";
            return "In Stock";
        } catch (NumberFormatException e) {
            return "Unknown";
        }
    }

    public String getQuantityLabel() {
        return itemQuantity + " " + unit;
    }

    public String getDetailsText() {
        return "SKU: " + sku
                + "\nCategory: " + itemCategory
                + "\nQuantity: " + getQuantityLabel()
                + "\nReorder level: " + reorderLevel
                + "\nLocation: " + (storageLocation == null || storageLocation.isEmpty() ? "—" : storageLocation)
                + "\nStatus: " + getStockStatus();
    }
}
