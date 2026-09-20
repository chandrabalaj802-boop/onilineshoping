/**
 * UPIPayment.java
 * Demonstrates: INHERITANCE & POLYMORPHISM
 * Inherits from Payment base class, encapsulates private upiId,
 * and overrides processPayment() polymorphically.
 */
public class UPIPayment extends Payment {
    private String upiId;

    public UPIPayment(double amount, String upiId) {
        super(amount);
        this.upiId = upiId != null ? upiId.trim() : "";
    }

    public String getUpiId() {
        return upiId;
    }

    public void setUpiId(String upiId) {
        this.upiId = upiId != null ? upiId.trim() : "";
    }

    @Override
    public boolean processPayment() {
        // Validation: UPI ID must have an '@' sign and length > 4
        if (upiId == null || !upiId.contains("@") || upiId.length() < 4) {
            this.status = "FAILED";
            return false;
        }

        // Simulate instant UPI verification and authorization
        this.transactionId = generateTransactionId("UPI");
        this.status = "SUCCESS";
        return true;
    }

    @Override
    public String getPaymentMethodName() {
        return "UPI (Unified Payments Interface)";
    }

    @Override
    public String getPaymentSummary() {
        return String.format("Method: UPI | VPA/ID: %s | Txn ID: %s | Amount: ₹%.2f | Status: %s",
                upiId, transactionId, amount, status);
    }
}
