/**
 * CartItem.java
 * Demonstrates: ENCAPSULATION
 * Represents an item inside the shopping cart, binding a Product with a quantity
 * and providing encapsulated line-total calculations.
 */
public class CartItem {
    private Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = Math.max(1, quantity);
    }

    // --- Encapsulation: Getters and Setters ---

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        if (quantity > 0) {
            this.quantity = quantity;
        }
    }

    // --- Business Logic ---

    public void incrementQuantity() {
        this.quantity++;
    }

    public boolean decrementQuantity() {
        if (this.quantity > 1) {
            this.quantity--;
            return true;
        }
        return false;
    }

    public double getItemTotal() {
        return product != null ? product.getPrice() * quantity : 0.0;
    }

    public boolean isValidStock() {
        return product != null && quantity <= product.getStock();
    }

    @Override
    public String toString() {
        return String.format("%-24s x %-2d = ₹%.2f (Available Stock: %d)",
                product.getName(), quantity, getItemTotal(), product.getStock());
    }
}
