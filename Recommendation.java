/**
 * Recommendation.java
 * Demonstrates: ENCAPSULATION
 * Encapsulates the recommendation analysis result for a product,
 * including match percentage, BUY/WAIT/DON'T BUY decision, reasoning,
 * and potential better-value alternatives with calculated savings.
 */
public class Recommendation {
    private Product product;
    private int matchScore; // 0 to 100
    private String decision; // "BUY", "WAIT", "DON'T BUY"
    private String reason;
    private Product alternativeProduct;
    private double savings;

    public Recommendation(Product product, int matchScore, String decision, String reason,
                          Product alternativeProduct, double savings) {
        this.product = product;
        this.matchScore = Math.max(0, Math.min(100, matchScore));
        this.decision = decision;
        this.reason = reason;
        this.alternativeProduct = alternativeProduct;
        this.savings = Math.max(0.0, savings);
    }

    public Recommendation(Product product, int matchScore, String decision, String reason) {
        this(product, matchScore, decision, reason, null, 0.0);
    }

    // --- Encapsulation: Getters and Setters ---

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getMatchScore() {
        return matchScore;
    }

    public void setMatchScore(int matchScore) {
        this.matchScore = Math.max(0, Math.min(100, matchScore));
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Product getAlternativeProduct() {
        return alternativeProduct;
    }

    public void setAlternativeProduct(Product alternativeProduct) {
        this.alternativeProduct = alternativeProduct;
    }

    public double getSavings() {
        return savings;
    }

    public void setSavings(double savings) {
        this.savings = Math.max(0.0, savings);
    }

    public boolean hasAlternative() {
        return alternativeProduct != null && savings > 0;
    }

    public void print() {
        System.out.println("------------------------------------------------------------");
        System.out.printf("[%d] %s (%s) - ₹%.2f%n",
                product.getId(), product.getName(), product.getCategory(), product.getPrice());
        System.out.printf("   AI Match Score : %d%%%n", matchScore);
        System.out.printf("   AI Decision    : [%s]%n", decision);
        System.out.printf("   Reason         : %s%n", reason);
        if (hasAlternative()) {
            System.out.printf("   💡 Recommended Alternative: %s (₹%.2f) - Save ₹%.2f!%n",
                    alternativeProduct.getName(), alternativeProduct.getPrice(), savings);
        }
    }

    @Override
    public String toString() {
        return String.format("%s: %d%% [%s] - %s", product.getName(), matchScore, decision, reason);
    }
}
