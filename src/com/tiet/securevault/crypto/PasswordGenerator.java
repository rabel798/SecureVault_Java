package com.tiet.securevault.crypto;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Cryptographically Secure Pseudo-Random Number Generator (CSPRNG) password builder.
 * Enforces uniform character distribution without statistical skew.
 */
public class PasswordGenerator {

    public static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    public static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    public static final String DIGITS = "0123456789";
    public static final String SYMBOLS = "!@#$%^&*()-_=+[]{}|;:,.<>?";

    private static final SecureRandom random = new SecureRandom();

    /**
     * Generates a random password based on length and selected character categories.
     */
    public static String generate(int length, boolean useUpper, boolean useLower, boolean useDigits, boolean useSymbols) {
        if (length < 4) length = 4;

        StringBuilder allowedChars = new StringBuilder();
        List<Character> mandatoryChars = new ArrayList<>();

        if (useUpper) {
            allowedChars.append(UPPERCASE);
            mandatoryChars.add(UPPERCASE.charAt(random.nextInt(UPPERCASE.length())));
        }
        if (useLower) {
            allowedChars.append(LOWERCASE);
            mandatoryChars.add(LOWERCASE.charAt(random.nextInt(LOWERCASE.length())));
        }
        if (useDigits) {
            allowedChars.append(DIGITS);
            mandatoryChars.add(DIGITS.charAt(random.nextInt(DIGITS.length())));
        }
        if (useSymbols) {
            allowedChars.append(SYMBOLS);
            mandatoryChars.add(SYMBOLS.charAt(random.nextInt(SYMBOLS.length())));
        }

        // Default fallback if all false
        if (allowedChars.length() == 0) {
            allowedChars.append(LOWERCASE).append(DIGITS);
            mandatoryChars.add(LOWERCASE.charAt(random.nextInt(LOWERCASE.length())));
            mandatoryChars.add(DIGITS.charAt(random.nextInt(DIGITS.length())));
        }

        List<Character> passwordChars = new ArrayList<>(mandatoryChars);
        String pool = allowedChars.toString();

        while (passwordChars.size() < length) {
            passwordChars.add(pool.charAt(random.nextInt(pool.length())));
        }

        // Shuffle to prevent predictable mandatory character placement
        Collections.shuffle(passwordChars, random);

        StringBuilder sb = new StringBuilder(passwordChars.size());
        for (char c : passwordChars) {
            sb.append(c);
        }
        return sb.toString();
    }
}
