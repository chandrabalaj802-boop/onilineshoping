/**
 * Product.java
 * Demonstrates: ENCAPSULATION
 * Encapsulates all product details including price, stock, categories,
 * purpose tags, and preference tags with controlled getter and setter access.
 */
public class Product {
    private int id;
    private String name;
    private String category;
    private double price;
    private int stock;
    private String purposeTags;
    private String preferenceTags;
    private String description;
    private double rating;
    private String imageUrl;

    public Product(int id, String name, String category, double price, int stock,
                   String purposeTags, String preferenceTags, String description,
                   double rating, String imageUrl) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.purposeTags = purposeTags != null ? purposeTags.toLowerCase() : "";
        this.preferenceTags = preferenceTags != null ? preferenceTags.toLowerCase() : "";
        this.description = description;
        this.rating = rating;
        this.imageUrl = imageUrl;
    }

    public Product(int id, String name, String category, double price, int stock,
                   String purposeTags, String preferenceTags, String description) {
        this(id, name, category, price, stock, purposeTags, preferenceTags, description, 4.5, "");
    }

    // --- Encapsulation: Getters and Setters ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price >= 0) {
            this.price = price;
        }
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock >= 0) {
            this.stock = stock;
        }
    }

    public String getPurposeTags() {
        return purposeTags;
    }

    public void setPurposeTags(String purposeTags) {
        this.purposeTags = purposeTags != null ? purposeTags.toLowerCase() : "";
    }

    public String getPreferenceTags() {
        return preferenceTags;
    }

    public void setPreferenceTags(String preferenceTags) {
        this.preferenceTags = preferenceTags != null ? preferenceTags.toLowerCase() : "";
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getRating() {
        return rating;
    }

    public void setRating(double rating) {
        this.rating = rating;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    // --- Business Methods ---

    public boolean hasStock(int quantity) {
        return quantity > 0 && quantity <= stock;
    }

    public boolean reduceStock(int quantity) {
        if (hasStock(quantity)) {
            stock -= quantity;
            return true;
        }
        return false;
    }

    public void restock(int quantity) {
        if (quantity > 0) {
            stock += quantity;
        }
    }

    public String getShortInfo() {
        return String.format("[%d] %-24s | %-12s | ₹%-9.2f | Stock: %d",
                id, name, category, price, stock);
    }

    public String getDetails() {
        return String.format("Product ID  : %d%n" +
                             "Name        : %s%n" +
                             "Category    : %s%n" +
                             "Price       : ₹%.2f%n" +
                             "Stock Left  : %d units%n" +
                             "Purpose     : %s%n" +
                             "Features    : %s%n" +
                             "Rating      : %.1f / 5.0%n" +
                             "Description : %s",
                id, name, category, price, stock, purposeTags, preferenceTags, rating, description);
    }

    @Override
    public String toString() {
        return name + " (₹" + price + ")";
    }
}
