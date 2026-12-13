public class CardPayment extends Payment {
    private String cardNumber;
    private String cardHolderName;
    private String expiryDate;
    private String cvv;

    public CardPayment(double amount, String cardNumber, String cardHolderName,
                       String expiryDate, String cvv) {
        super(amount);
        this.cardNumber = cardNumber != null ? cardNumber.trim() : "";
        this.cardHolderName = cardHolderName != null ? cardHolderName.trim() : "";
        this.expiryDate = expiryDate != null ? expiryDate.trim() : "";
        this.cvv = cvv != null ? cvv.trim() : "";
    }

    @Override
    public boolean processPayment() {
        String digitsOnly = cardNumber.replaceAll("\\s", "");
        if (digitsOnly.length() != 16 || !digitsOnly.matches("\\d+")) {
            status = "FAILED";
            System.out.println("Invalid card number. Payment failed.");
            return false;
        }
        if (cvv.length() != 3 || !cvv.matches("\\d{3}")) {
            status = "FAILED";
            System.out.println("Invalid CVV. Payment failed.");
            return false;
        }
        if (!expiryDate.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            status = "FAILED";
            System.out.println("Invalid expiry date. Payment failed.");
            return false;
        }

        transactionId = generateTransactionId("CARD");
        status = "SUCCESS";
        String masked = "**** **** **** " + digitsOnly.substring(12);
        System.out.println("Processing card payment of Rs." + String.format("%.2f", amount)
                + " on card " + masked + " ...");
        System.out.println("Payment successful!");
        return true;
    }

    @Override
    public String getPaymentMethodName() {
        String digitsOnly = cardNumber.replaceAll("\\s", "");
        String last4 = digitsOnly.length() >= 4
                ? digitsOnly.substring(digitsOnly.length() - 4)
                : digitsOnly;
        return "Card ending " + last4;
    }

    @Override
    public String getPaymentSummary() {
        String digitsOnly = cardNumber.replaceAll("\\s", "");
        String last4 = digitsOnly.length() >= 4
                ? digitsOnly.substring(digitsOnly.length() - 4)
                : digitsOnly;
        return String.format("Method: Card | Holder: %s | Card: **** **** **** %s | Expiry: %s | Txn ID: %s | Amount: Rs.%.2f | Status: %s",
                cardHolderName, last4, expiryDate, transactionId, amount, status);
    }
}
