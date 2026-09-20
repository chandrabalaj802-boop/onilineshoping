import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ShoppingCart.java
 * Demonstrates: ENCAPSULATION & DATA VALIDATION
 * Manages the user's shopping cart items, performs stock validations,
 * and computes financial breakdowns (subtotal, delivery fee, grand total).
 */
public class ShoppingCart {
    private List<CartItem> items;
    private static final double FREE_SHIPPING_THRESHOLD = 1000.0;
    private static final double STANDARD_SHIPPING_FEE = 50.0;

    public ShoppingCart() {
        this.items = new ArrayList<>();
    }

    // --- Encapsulation: Access to Items ---

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public boolean isEmpty() {
        return items.isEmpty();
    }

    public int getItemCount() {
        int count = 0;
        for (CartItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }

    public CartItem findItemByProductId(int productId) {
        for (CartItem item : items) {
            if (item.getProduct().getId() == productId) {
                return item;
            }
        }
        return null;
    }

    // --- Cart Management ---

    public String addProduct(Product product, int quantity) {
        if (product == null) {
            return "Invalid product.";
        }
        if (product.getStock() <= 0) {
            return "Sorry, " + product.getName() + " is currently Out of Stock!";
        }
        if (quantity <= 0) {
            return "Please select a quantity of at least 1.";
        }

        CartItem existing = findItemByProductId(product.getId());
        if (existing != null) {
            int newTotalQty = existing.getQuantity() + quantity;
            if (newTotalQty > product.getStock()) {
                return String.format("Cannot add %d more. You have %d in cart, and only %d available in stock.",
                        quantity, existing.getQuantity(), product.getStock());
            }
            existing.setQuantity(newTotalQty);
            return String.format("Updated %s quantity to %d in cart.", product.getName(), newTotalQty);
        } else {
            if (quantity > product.getStock()) {
                return String.format("Cannot add %d units. Only %d units available in stock.",
                        quantity, product.getStock());
            }
            items.add(new CartItem(product, quantity));
            return String.format("Added %d x %s to your cart.", quantity, product.getName());
        }
    }

    public String increaseQuantity(int productId) {
        CartItem item = findItemByProductId(productId);
        if (item == null) {
            return "Item not found in cart.";
        }
        if (item.getQuantity() + 1 > item.getProduct().getStock()) {
            return "Cannot increase quantity. Maximum available stock reached (" +
                   item.getProduct().getStock() + ").";
        }
        item.incrementQuantity();
        return "Quantity increased to " + item.getQuantity() + " for " + item.getProduct().getName();
    }

    public String decreaseQuantity(int productId) {
        CartItem item = findItemByProductId(productId);
        if (item == null) {
            return "Item not found in cart.";
        }
        if (item.getQuantity() > 1) {
            item.decrementQuantity();
            return "Quantity decreased to " + item.getQuantity() + " for " + item.getProduct().getName();
        } else {
            items.remove(item);
            return "Removed " + item.getProduct().getName() + " from cart.";
        }
    }

    public String removeProduct(int productId) {
        CartItem item = findItemByProductId(productId);
        if (item != null) {
            items.remove(item);
            return "Removed " + item.getProduct().getName() + " from cart.";
        }
        return "Product was not found in cart.";
    }

    public String updateQuantity(int productId, int newQuantity) {
        CartItem item = findItemByProductId(productId);
        if (item == null) {
            return "Product not found in cart.";
        }
        if (newQuantity <= 0) {
            items.remove(item);
            return "Removed " + item.getProduct().getName() + " from cart.";
        }
        if (newQuantity > item.getProduct().getStock()) {
            return String.format("Requested quantity (%d) exceeds available stock (%d) for %s.",
                    newQuantity, item.getProduct().getStock(), item.getProduct().getName());
        }
        item.setQuantity(newQuantity);
        return String.format("Updated %s quantity to %d.", item.getProduct().getName(), newQuantity);
    }

    public void clear() {
        items.clear();
    }

    // --- Price Calculations ---

    public double getSubtotal() {
        double subtotal = 0.0;
        for (CartItem item : items) {
            subtotal += item.getItemTotal();
        }
        return subtotal;
    }

    public double getDeliveryFee() {
        if (isEmpty() || getSubtotal() >= FREE_SHIPPING_THRESHOLD) {
            return 0.0;
        }
        return STANDARD_SHIPPING_FEE;
    }

    public double getTotal() {
        return getSubtotal() + getDeliveryFee();
    }

    // --- Validation Prior to Checkout ---

    public List<String> validateForCheckout() {
        List<String> errors = new ArrayList<>();
        if (items.isEmpty()) {
            errors.add("Your cart is empty. Please add products before checking out.");
            return errors;
        }
        for (CartItem item : items) {
            Product p = item.getProduct();
            if (p.getStock() <= 0) {
                errors.add(String.format("'%s' is out of stock. Please remove it from your cart.", p.getName()));
            } else if (item.getQuantity() > p.getStock()) {
                errors.add(String.format("Requested quantity (%d) for '%s' exceeds available stock (%d). Please reduce quantity.",
                        item.getQuantity(), p.getName(), p.getStock()));
            }
        }
        return errors;
    }
}
