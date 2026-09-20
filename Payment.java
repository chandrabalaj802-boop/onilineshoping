import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;

/**
 * Payment.java
 * Demonstrates: ABSTRACTION
 * An abstract base class that encapsulates common payment attributes
 * (amount, transaction ID, date, status) and defines abstract methods
 * that subclasses MUST implement polymorphically.
 */
public abstract class Payment {
    protected double amount;
    protected String transactionId;
    protected String paymentDate;
    protected String status; // "PENDING", "SUCCESS", "FAILED"

    public Payment(double amount) {
        this.amount = amount;
        this.status = "PENDING";
        this.paymentDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
    }

    // --- Abstraction: Abstract Methods to be implemented polymorphically ---

    /**
     * Polymorphically processes the payment based on the specific payment gateway or method.
     * @return true if successful, false otherwise.
     */
    public abstract boolean processPayment();

    /**
     * Returns the human-readable payment method name (e.g., "UPI", "Credit/Debit Card", "Cash on Delivery").
     */
    public abstract String getPaymentMethodName();

    /**
     * Returns detailed receipt information specific to this payment method.
     */
    public abstract String getPaymentSummary();

    // --- Concrete Methods Shared Across All Payment Types ---

    public double getAmount() {
        return amount;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public String getStatus() {
        return status;
    }

    protected String generateTransactionId(String prefix) {
        int randomNum = 100000 + new Random().nextInt(900000);
        return prefix + "-" + System.currentTimeMillis() % 1000000 + "-" + randomNum;
    }

    @Override
    public String toString() {
        return String.format("%s: ₹%.2f | Status: %s | Txn: %s",
                getPaymentMethodName(), amount, status, transactionId != null ? transactionId : "N/A");
    }
}
