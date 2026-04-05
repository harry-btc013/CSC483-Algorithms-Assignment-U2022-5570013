package com.csc483.assignment1.search;

/**
 * Represents a product in TechMart's inventory.
 * Implements Comparable to support sorting by productId.
 *
 * @author [Student Name]
 * @version 1.0
 */
public class Product implements Comparable<Product> {

    private int productId;
    private String productName;
    private String category;
    private double price;
    private int stockQuantity;

    /**
     * Constructs a Product with all required fields.
     *
     * @param productId     Unique numeric identifier
     * @param productName   Display name of the product
     * @param category      Product category (e.g., "Electronics")
     * @param price         Selling price in USD
     * @param stockQuantity Units currently in stock
     */
    public Product(int productId, String productName, String category,
                   double price, int stockQuantity) {
        if (productId <= 0) throw new IllegalArgumentException("productId must be positive");
        if (productName == null || productName.isBlank())
            throw new IllegalArgumentException("productName must not be blank");
        if (price < 0) throw new IllegalArgumentException("price must be non-negative");
        if (stockQuantity < 0) throw new IllegalArgumentException("stockQuantity must be non-negative");

        this.productId     = productId;
        this.productName   = productName;
        this.category      = category;
        this.price         = price;
        this.stockQuantity = stockQuantity;
    }

    // ── Getters ────────────────────────────────────────────────────────────
    public int    getProductId()     { return productId; }
    public String getProductName()   { return productName; }
    public String getCategory()      { return category; }
    public double getPrice()         { return price; }
    public int    getStockQuantity() { return stockQuantity; }

    // ── Setters ────────────────────────────────────────────────────────────
    public void setProductName(String name)     { this.productName = name; }
    public void setCategory(String category)    { this.category = category; }
    public void setPrice(double price)          { this.price = price; }
    public void setStockQuantity(int qty)       { this.stockQuantity = qty; }

    /**
     * Compares products by productId for natural ordering.
     */
    @Override
    public int compareTo(Product other) {
        return Integer.compare(this.productId, other.productId);
    }

    @Override
    public String toString() {
        return String.format("Product{id=%d, name='%s', category='%s', price=%.2f, stock=%d}",
                productId, productName, category, price, stockQuantity);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Product)) return false;
        Product p = (Product) o;
        return this.productId == p.productId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(productId);
    }
}
