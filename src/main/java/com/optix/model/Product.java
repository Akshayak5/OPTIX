package com.optix.model;

import java.io.Serializable;
import java.sql.Timestamp;

/** A catalogue item (frame, sunglasses, lens, accessory). Maps to the `products` table. */
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String[] CATEGORIES = {"eyeglasses", "sunglasses", "contact-lenses", "accessories"};
    public static final String[] GENDERS = {"men", "women", "unisex"};
    public static final String[] FLAGS = {"", "NEW", "BESTSELLER", "SALE"};

    private int id;
    private String brand;
    private String name;
    private String category = "eyeglasses";
    private int price;
    private Integer originalPrice;
    private double rating = 4.0;
    private String flag = "NEW";
    private String shape = "round";
    private String gender = "unisex";
    private String color = "#1D1633";
    private int stock;
    private String description;
    private String imageUrl;
    private boolean hasImageData;
    private boolean featured;
    private boolean active = true;
    private Timestamp updatedAt;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public int getPrice() { return price; }
    public void setPrice(int price) { this.price = price; }
    public Integer getOriginalPrice() { return originalPrice; }
    public void setOriginalPrice(Integer originalPrice) { this.originalPrice = originalPrice; }
    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public String getFlag() { return flag; }
    public void setFlag(String flag) { this.flag = flag; }
    public String getShape() { return shape; }
    public void setShape(String shape) { this.shape = shape; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public boolean isHasImageData() { return hasImageData; }
    public void setHasImageData(boolean hasImageData) { this.hasImageData = hasImageData; }
    public boolean isFeatured() { return featured; }
    public void setFeatured(boolean featured) { this.featured = featured; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    private static boolean in(String v, String[] allowed) {
        for (String a : allowed) if (a.equals(v)) return true;
        return false;
    }

    /** Returns an error message, or null when the product is valid. */
    public String validate() {
        if (brand == null || brand.trim().isEmpty()) return "Brand is required.";
        if (name == null || name.trim().isEmpty()) return "Product name is required.";
        if (brand.length() > 80 || name.length() > 120) return "Brand or name is too long.";
        if (!in(category, CATEGORIES)) return "Invalid category.";
        // The list of allowed shapes/colours is managed by the admin (frame_shapes / frame_colors tables),
        // so only the format is checked here; AdminApiServlet confirms the value exists in the list.
        if (shape == null || !shape.matches("^[a-z0-9]{1,20}$")) return "Invalid frame shape.";
        if (!in(gender, GENDERS)) return "Invalid gender.";
        if (!in(flag, FLAGS)) return "Invalid label.";
        if (price <= 0) return "Price must be greater than zero.";
        if (originalPrice != null && originalPrice < price) return "Original price must be at least the selling price.";
        if (rating < 0 || rating > 5) return "Rating must be between 0 and 5.";
        if (stock < 0) return "Stock cannot be negative.";
        if (color == null || !color.matches("^#[0-9A-Fa-f]{6}$")) return "Colour must be a hex value like #1D1633.";
        if (imageUrl != null && !imageUrl.isEmpty() && !imageUrl.matches("^https?://.+")) return "Image URL must start with http:// or https://.";
        return null;
    }
}