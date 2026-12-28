
package com.distributed.loadbalancer.services;

import java.util.HashMap;
import java.util.Map;

public class TextService {

    public String processText(String operation, String text) {

        if (operation == null || text == null) {
            return "Error: Operation and text cannot be null";
        }

        switch (operation.toUpperCase()) {

            // 1. Convert text to uppercase
            case "UPPERCASE":
                return text.toUpperCase();

            // 2. Convert text to lowercase
            case "LOWERCASE":
                return text.toLowerCase();

            // 3. Reverse the text
            case "REVERSE":
                return new StringBuilder(text).reverse().toString();

            // 4. Count words
            case "WORD_COUNT":
                return String.valueOf(countWords(text));

            // 5. Count characters (excluding spaces)
            case "CHAR_COUNT":
                return String.valueOf(
                    text.replaceAll("\\s", "").length()
                );

            // 6. Count all characters (including spaces)
            case "TOTAL_CHAR_COUNT":
                return String.valueOf(text.length());

            // 7. Count vowels
            case "VOWEL_COUNT":
                return String.valueOf(countVowels(text));

            // 8. Count consonants
            case "CONSONANT_COUNT":
                return String.valueOf(countConsonants(text));

            // 9. Check if text is a palindrome
            case "PALINDROME":
                return String.valueOf(isPalindrome(text));

            // 10. Remove extra spaces
            case "TRIM":
                return text.trim().replaceAll("\\s+", " ");

            // 11. Replace spaces with underscores
            case "REPLACE_SPACES":
                return text.trim().replaceAll("\\s+", "_");

            // 12. Count sentences
            case "SENTENCE_COUNT":
                return String.valueOf(countSentences(text));

            // 13. Find the longest word
            case "LONGEST_WORD":
                return longestWord(text);

            // 14. Capitalize every word
            case "TITLE_CASE":
                return toTitleCase(text);

            // 15. Count character frequency
            case "CHAR_FREQUENCY":
                return characterFrequency(text);

            default:
                return "Error: Unknown operation: " + operation;
        }
    }

    private int countWords(String text) {

        if (text.trim().isEmpty()) {
            return 0;
        }

        return text.trim().split("\\s+").length;
    }

    private int countVowels(String text) {

        int count = 0;

        for (char c : text.toLowerCase().toCharArray()) {
            if ("aeiou".indexOf(c) != -1) {
                count++;
            }
        }

        return count;
    }

    private int countConsonants(String text) {

        int count = 0;

        for (char c : text.toLowerCase().toCharArray()) {
            if (c >= 'a' && c <= 'z'
                    && "aeiou".indexOf(c) == -1) {
                count++;
            }
        }

        return count;
    }

    private boolean isPalindrome(String text) {

        String cleaned = text.toLowerCase()
                .replaceAll("[^a-z0-9]", "");

        String reversed = new StringBuilder(cleaned)
                .reverse().toString();

        return cleaned.equals(reversed);
    }

    private int countSentences(String text) {

        String cleaned = text.trim();

        if (cleaned.isEmpty()) {
            return 0;
        }

        String[] sentences = cleaned.split("[.!?]+\\s*");

        return sentences.length;
    }

    private String longestWord(String text) {

        if (text.trim().isEmpty()) {
            return "No words found";
        }

        String[] words = text.trim().split("\\s+");

        String longest = "";

        for (String word : words) {
            if (word.length() > longest.length()) {
                longest = word;
            }
        }

        return longest;
    }

    private String toTitleCase(String text) {

        String[] words = text.toLowerCase().split("\\s+");

        StringBuilder result = new StringBuilder();

        for (String word : words) {

            if (!word.isEmpty()) {
                result.append(
                    Character.toUpperCase(word.charAt(0))
                );

                result.append(word.substring(1));
                result.append(" ");
            }
        }

        return result.toString().trim();
    }

    private String characterFrequency(String text) {

        Map<Character, Integer> frequency = new HashMap<>();

        for (char c : text.toCharArray()) {
            if (!Character.isWhitespace(c)) {
                frequency.put(c, frequency.getOrDefault(c, 0) + 1);
            }
        }

        return frequency.toString();
    }
}
