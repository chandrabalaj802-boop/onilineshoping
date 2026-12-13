import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Random;

/**
 * Order.java
 * Demonstrates: ENCAPSULATION & POLYMORPHISM
 * Encapsulates the entire completed order, holding a polymorphic reference to
 * the Payment base class (can hold UPIPayment, CardPayment, or CashOnDelivery).
 */
public class Order {
    private String orderId;
    private List<CartItem> items;
    private Address deliveryAddress;
    private Payment payment; // Polymorphic reference!
    private double totalAmount;
    private String orderDate;
    private String orderStatus;

    public Order(List<CartItem> items, Address deliveryAddress, Payment payment, double totalAmount) {
        this.orderId = "SW-" + new SimpleDateFormat("yyyyMMdd").format(new Date()) + "-" + (1000 + new Random().nextInt(9000));
        // Deep copy of items
        this.items = new ArrayList<>();
        if (items != null) {
            for (CartItem it : items) {
                this.items.add(new CartItem(it.getProduct(), it.getQuantity()));
            }
        }
        this.deliveryAddress = deliveryAddress;
        this.payment = payment;
        this.totalAmount = totalAmount;
        this.orderDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        this.orderStatus = "Order Confirmed Successfully";
    }

    // --- Encapsulation: Getters and Setters ---

    public String getOrderId() {
        return orderId;
    }

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public Address getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(Address deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    // Demonstrating Polymorphism: Accessing Payment via base class reference
    public Payment getPayment() {
        return payment;
    }

    public void setPayment(Payment payment) {
        this.payment = payment;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(String orderStatus) {
        this.orderStatus = orderStatus;
    }

    public void printConfirmation() {
        System.out.println("\n========================================================");
        System.out.println("            🎉 ORDER CONFIRMED SUCCESSFULLY 🎉           ");
        System.out.println("========================================================");
        System.out.printf("Order ID        : %s%n", orderId);
        System.out.printf("Order Date      : %s%n", orderDate);
        System.out.printf("Order Status    : %s%n", orderStatus);
        System.out.println("--------------------------------------------------------");
        System.out.println("ITEMS PURCHASED:");
        System.out.printf("%-3s %-26s %-6s %-10s %-10s%n", "#", "Product Name", "Qty", "Price", "Subtotal");
        int index = 1;
        for (CartItem it : items) {
            System.out.printf("%-3d %-26s %-6d ₹%-9.2f ₹%-9.2f%n",
                    index++,
                    it.getProduct().getName(),
                    it.getQuantity(),
                    it.getProduct().getPrice(),
                    it.getItemTotal());
        }
        System.out.println("--------------------------------------------------------");
        System.out.printf("Total Amount    : ₹%.2f%n", totalAmount);
        System.out.println("--------------------------------------------------------");
        System.out.println("DELIVERY ADDRESS:");
        if (deliveryAddress != null) {
            System.out.println("   " + deliveryAddress.getFullName());
            System.out.printf("   %s, %s%n", deliveryAddress.getDoorNumber(), deliveryAddress.getStreet());
            System.out.printf("   %s, %s - %s%n", deliveryAddress.getCity(), deliveryAddress.getState(), deliveryAddress.getPincode());
            System.out.println("   Phone: " + deliveryAddress.getPhone());
        } else {
            System.out.println("   N/A");
        }
        System.out.println("--------------------------------------------------------");
        System.out.println("PAYMENT DETAILS (Polymorphic Dispatch):");
        if (payment != null) {
            System.out.printf("   Payment Method : %s%n", payment.getPaymentMethodName());
            System.out.printf("   Details        : %s%n", payment.getPaymentSummary());
        } else {
            System.out.println("   No payment record found.");
        }
        System.out.println("========================================================\n");
    }
}
