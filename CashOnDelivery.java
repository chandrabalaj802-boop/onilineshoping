import java.util.Random;

/**
 * CashOnDelivery.java
 * Demonstrates: INHERITANCE & POLYMORPHISM
 * Inherits from Payment base class, manages Cash On Delivery specifics,
 * and overrides processPayment() polymorphically.
 */
public class CashOnDelivery extends Payment {
    private String verificationPin;

    public CashOnDelivery(double amount) {
        super(amount);
        this.verificationPin = String.valueOf(1000 + new Random().nextInt(9000));
    }

    public String getVerificationPin() {
        return verificationPin;
    }

    @Override
    public boolean processPayment() {
        // Cash on delivery is confirmed upon checkout with payment collected at doorstep
        this.transactionId = generateTransactionId("COD");
        this.status = "CONFIRMED (Pay ₹" + String.format("%.2f", amount) + " on Delivery)";
        return true;
    }

    @Override
    public String getPaymentMethodName() {
        return "Cash on Delivery (COD)";
    }

    @Override
    public String getPaymentSummary() {
        return String.format("Method: Cash on Delivery | Order Txn: %s | Payable at Doorstep: ₹%.2f | Verification PIN: %s",
                transactionId, amount, verificationPin);
    }
}
