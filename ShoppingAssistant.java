import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * ShoppingAssistant.java
 * Demonstrates: BUSINESS LOGIC, ENCAPSULATION & AI RULE-BASED SCORING
 * Implements a personal shopping assistant that evaluates products based on:
 * 1. Budget match (up to 30 points)
 * 2. Category match (up to 25 points)
 * 3. Purpose match (up to 25 points)
 * 4. Preference match (up to 20 points)
 * Generates Match Score (0% - 100%), BUY / WAIT / DON'T BUY decisions,
 * and detects Better Value Alternatives with savings amounts.
 */
public class ShoppingAssistant {

    public List<Recommendation> recommend(
            List<Product> catalog,
            double budget,
            String productQuery,
            String purpose,
            String preference
    ) {
        List<Recommendation> recommendations = new ArrayList<>();
        if (catalog == null || catalog.isEmpty()) {
            return recommendations;
        }

        String query = productQuery != null ? productQuery.trim() : "";
        Set<String> queryTokens = searchTokens(query);
        boolean searchAll = queryTokens.isEmpty() || query.equalsIgnoreCase("all");
        String targetPurpose = purpose != null ? purpose.trim().toLowerCase() : "";
        String targetPref = preference != null ? preference.trim().toLowerCase() : "";

        List<Product> matchingProducts = new ArrayList<>();
        for (Product product : catalog) {
            if (searchAll || matchesProductQuery(product, queryTokens)) {
                matchingProducts.add(product);
            }
        }

        String targetCat = "";
        if (!searchAll) {
            for (Product product : catalog) {
                if (searchTokens(product.getCategory()).equals(queryTokens)) {
                    targetCat = product.getCategory().trim().toLowerCase();
                    break;
                }
            }
        }

        for (Product product : matchingProducts) {
            int score = calculateMatchScore(product, budget, targetCat, targetPurpose, targetPref);
            String decision;
            String reason;

            // 5. BUY / WAIT / DON'T BUY Decision Logic
            if (score >= 80) {
                decision = "BUY";
                if (budget > 0 && product.getPrice() <= budget) {
                    reason = String.format("High match (%d%%)! Within your ₹%.0f budget and matches your %s needs.",
                            score, budget, !targetPurpose.isEmpty() ? targetPurpose : "shopping");
                } else {
                    reason = String.format("Strong match (%d%%)! Highly recommended for your %s preferences.",
                            score, !targetPurpose.isEmpty() ? targetPurpose : "selected");
                }
            } else if (score >= 50) {
                decision = "WAIT";
                if (budget > 0 && product.getPrice() > budget) {
                    double over = product.getPrice() - budget;
                    reason = String.format("Priced ₹%.0f over your budget. Consider waiting for a promotional deal or festival discount.", over);
                } else {
                    reason = "Decent match, but only partially satisfies your specific purpose and preferences.";
                }
            } else {
                decision = "DON'T BUY";
                if (budget > 0 && product.getPrice() > budget * 1.3) {
                    reason = String.format("Significantly exceeds your budget of ₹%.0f (Cost: ₹%.0f). Not recommended.",
                            budget, product.getPrice());
                } else {
                    reason = "Low match with your requested category, purpose, or preferences.";
                }
            }

            // 6. Better Value Alternative Search
            Product alternative = findBetterValueAlternative(matchingProducts, product, budget, targetPurpose);
            double savings = 0.0;
            if (alternative != null && alternative.getPrice() < product.getPrice()) {
                savings = product.getPrice() - alternative.getPrice();
            } else {
                alternative = null;
            }

            recommendations.add(new Recommendation(product, score, decision, reason, alternative, savings));
        }

        // Sort recommendations by match score in descending order
        recommendations.sort(new Comparator<Recommendation>() {
            @Override
            public int compare(Recommendation r1, Recommendation r2) {
                return Integer.compare(r2.getMatchScore(), r1.getMatchScore());
            }
        });

        return recommendations;
    }

    private boolean matchesProductQuery(Product product, Set<String> queryTokens) {
        Set<String> productTokens = new HashSet<>();
        addSearchTokens(productTokens, product.getName());
        addSearchTokens(productTokens, product.getCategory());
        addSearchTokens(productTokens, product.getPurposeTags());
        addSearchTokens(productTokens, product.getPreferenceTags());
        return productTokens.containsAll(queryTokens);
    }

    private Set<String> searchTokens(String text) {
        Set<String> tokens = new HashSet<>();
        addSearchTokens(tokens, text);
        return tokens;
    }

    private void addSearchTokens(Set<String> tokens, String text) {
        if (text == null) {
            return;
        }
        for (String token : text.toLowerCase(Locale.ROOT).split("[^a-z0-9]+")) {
            if (!token.isEmpty()) {
                tokens.add(normalizeSearchToken(token));
            }
        }
    }

    private String normalizeSearchToken(String token) {
        if (token.length() > 4 && token.endsWith("ies")) {
            return token.substring(0, token.length() - 3) + "y";
        }
        if (token.length() > 4 && token.matches(".*(ches|shes|xes|zes|sses)$")) {
            return token.substring(0, token.length() - 2);
        }
        if (token.length() > 3 && token.endsWith("s") && !token.endsWith("ss")) {
            return token.substring(0, token.length() - 1);
        }
        return token;
    }

    /**
     * Rule-Based AI Match Scoring Engine (0 to 100 points)
     */
    public int calculateMatchScore(Product product, double budget, String targetCat, String targetPurpose, String targetPref) {
        int score = 0;

        // 1. Budget Match (up to 30 points)
        if (budget <= 0) {
            score += 25; // No budget constraint specified
        } else if (product.getPrice() <= budget) {
            score += 30; // Perfect budget fit
        } else if (product.getPrice() <= budget * 1.15) {
            score += 15; // Slightly over budget (<= 15%)
        } else if (product.getPrice() <= budget * 1.35) {
            score += 8;  // Moderately over budget (<= 35%)
        } else {
            score += 0;  // Substantially over budget
        }

        // 2. Category Match (up to 25 points)
        if (targetCat.isEmpty() || targetCat.equalsIgnoreCase("all")) {
            score += 20; // General exploration across all categories
        } else if (product.getCategory().equalsIgnoreCase(targetCat)) {
            score += 25; // Exact category match
        } else {
            score += 0;  // Mismatched category
        }

        // 3. Purpose Match (up to 25 points)
        if (targetPurpose.isEmpty()) {
            score += 15; // Neutral if unspecified
        } else {
            String[] keywords = targetPurpose.split("[,\\s/]+");
            int matches = 0;
            for (String kw : keywords) {
                if (kw.length() > 2 && (product.getPurposeTags().contains(kw) ||
                                         product.getDescription().toLowerCase().contains(kw) ||
                                         product.getName().toLowerCase().contains(kw))) {
                    matches++;
                }
            }
            if (matches >= 2) {
                score += 25;
            } else if (matches == 1) {
                score += 18;
            } else {
                score += 5;
            }
        }

        // 4. Preference Match (up to 20 points)
        if (targetPref.isEmpty()) {
            score += 10; // Neutral if unspecified
        } else {
            String[] keywords = targetPref.split("[,\\s/]+");
            int matches = 0;
            for (String kw : keywords) {
                if (kw.length() > 2 && (product.getPreferenceTags().contains(kw) ||
                                         product.getDescription().toLowerCase().contains(kw))) {
                    matches++;
                }
            }
            if (matches >= 2) {
                score += 20;
            } else if (matches == 1) {
                score += 15;
            } else {
                score += 5;
            }
        }

        // Out-of-stock penalty
        if (product.getStock() <= 0) {
            score = Math.max(10, score - 30);
        }

        return Math.max(0, Math.min(100, score));
    }

    /**
     * Better Value Alternative:
     * Finds another product in the same category (or compatible purpose) that provides
     * great functionality at a lower price, allowing the user to save money.
     */
    private Product findBetterValueAlternative(List<Product> catalog, Product current, double budget, String purpose) {
        Product bestAlternative = null;
        double lowestPrice = current.getPrice();

        for (Product p : catalog) {
            if (p.getId() == current.getId()) {
                continue;
            }
            // Must be same category and currently in stock
            if (p.getCategory().equalsIgnoreCase(current.getCategory()) && p.getStock() > 0) {
                // Must cost less to represent a real monetary savings
                if (p.getPrice() < current.getPrice() && p.getPrice() < lowestPrice) {
                    // Check if compatible or high rating
                    if (budget <= 0 || p.getPrice() <= budget || p.getPrice() <= current.getPrice() * 0.85) {
                        bestAlternative = p;
                        lowestPrice = p.getPrice();
                    }
                }
            }
        }

        return bestAlternative;
    }
}
