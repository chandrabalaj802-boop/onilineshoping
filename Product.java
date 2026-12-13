public class Product {
    private int id;
    private String name;
    private String category;
    private double price;
    private int stock;
    private String useCases;
    private String features;
    private String description;
    private double rating;
    private String imageUrl;

    public Product(int id, String name, String category, double price, int stock,
                   String useCases, String features, String description,
                   double rating, String imageUrl) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
        this.useCases = useCases;
        this.features = features;
        this.description = description;
        this.rating = rating;
        this.imageUrl = imageUrl;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public String getUseCases() {
        return useCases;
    }

    public String getFeatures() {
        return features;
    }

    public String getDescription() {
        return description;
    }

    public double getRating() {
        return rating;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setStock(int stock) {
        this.stock = Math.max(0, stock);
    }

    public void reduceStock(int quantity) {
        if (quantity > 0 && quantity <= stock) {
            stock -= quantity;
        }
    }

    public boolean isInStock() {
        return stock > 0;
    }

    public String getPurposeTags() {
        return useCases != null ? useCases : "";
    }

    public String getPreferenceTags() {
        return features != null ? features : "";
    }

    public String getShortInfo() {
        return String.format("[%d] %s - Rs.%.2f | Rating: %.1f | Stock: %d",
                id, name, price, rating, stock);
    }

    public String getDetails() {
        return String.format("%s\nCategory: %s\nPrice: Rs.%.2f\nRating: %.1f\nStock: %d\nUses: %s\nFeatures: %s\nDescription: %s",
                name, category, price, rating, stock,
                getPurposeTags(), getPreferenceTags(), description);
    }

    @Override
    public String toString() {
        return name + " (" + category + ") - Rs." + String.format("%.2f", price);
    }
}
