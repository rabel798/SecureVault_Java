package com.tiet.securevault.crypto;

/**
 * Information-Theoretic Shannon Entropy Evaluator.
 * Formula: H = L * log2(R) where L is length and R is pool size.
 */
public class EntropyCalculator {

    public static class StrengthResult {
        public final double entropyBits;
        public final String rating;
        public final String colorHex;
        public final int scorePercent;

        public StrengthResult(double entropyBits, String rating, String colorHex, int scorePercent) {
            this.entropyBits = entropyBits;
            this.rating = rating;
            this.colorHex = colorHex;
            this.scorePercent = scorePercent;
        }
    }

    /**
     * Calculates Shannon entropy in bits for a given password string.
     */
    public static double calculateEntropy(String password) {
        if (password == null || password.isEmpty()) return 0.0;

        int poolSize = 0;
        boolean hasUpper = false;
        boolean hasLower = false;
        boolean hasDigit = false;
        boolean hasSymbol = false;

        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
            else hasSymbol = true;
        }

        if (hasLower) poolSize += 26;
        if (hasUpper) poolSize += 26;
        if (hasDigit) poolSize += 10;
        if (hasSymbol) poolSize += 32;

        if (poolSize == 0) return 0.0;

        double entropyPerChar = Math.log(poolSize) / Math.log(2);
        return Math.round(password.length() * entropyPerChar * 10.0) / 10.0;
    }

    /**
     * Evaluates password strength and returns a structured result.
     */
    public static StrengthResult evaluate(String password) {
        double bits = calculateEntropy(password);

        if (bits < 40) {
            return new StrengthResult(bits, "Very Weak", "#EF4444", 20);
        } else if (bits < 60) {
            return new StrengthResult(bits, "Weak", "#F97316", 40);
        } else if (bits < 80) {
            return new StrengthResult(bits, "Moderate", "#F59E0B", 65);
        } else if (bits < 100) {
            return new StrengthResult(bits, "Strong", "#10B981", 85);
        } else {
            return new StrengthResult(bits, "Very Strong", "#059669", 100);
        }
    }
}
