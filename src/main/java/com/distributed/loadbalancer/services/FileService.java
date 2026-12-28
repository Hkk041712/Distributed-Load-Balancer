
package com.distributed.loadbalancer.services;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class FileService {

    public Map<String, Object> analyzeFile(MultipartFile file)
            throws IOException {

        if (file == null) {
            throw new IllegalArgumentException("No file was provided.");
        }

        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty.");
        }

        // Read file content
        byte[] fileBytes = file.getBytes();

        String content = new String(
                fileBytes,
                StandardCharsets.UTF_8
        );

        String fileName = file.getOriginalFilename();

        if (fileName == null || fileName.isBlank()) {
            fileName = "unknown";
        }

        String trimmedContent = content.trim();

        // Extract words
        List<String> words = extractWords(content);

        // Basic statistics
        int wordCount = words.size();

        int characterCount = content.codePointCount(
                0, content.length()
        );

        int charactersWithoutSpaces = content
                .replaceAll("\\s", "")
                .codePointCount(0, content.replaceAll("\\s", "").length());

        int lineCount = content.isEmpty()
                ? 0
                : content.split("\\R", -1).length;

        int paragraphCount = countParagraphs(content);

        int sentenceCount = countSentences(content);

        int vowelCount = countVowels(content);

        int consonantCount = countConsonants(content);

        int digitCount = countDigits(content);

        int whitespaceCount = countWhitespaces(content);

        int uppercaseCount = countUppercase(content);

        int lowercaseCount = countLowercase(content);

        int specialCharacterCount = countSpecialCharacters(content);

        int uniqueWordCount = countUniqueWords(words);

        double averageWordLength = calculateAverageWordLength(words);

        String longestWord = findLongestWord(words);

        String shortestWord = findShortestWord(words);

        String mostFrequentWord = findMostFrequentWord(words);

        Map<String, Integer> wordFrequency = getWordFrequency(words);

        Map<Character, Integer> characterFrequency =
                getCharacterFrequency(content);

        // File information
        String extension = getFileExtension(fileName);

        // Store all results
        Map<String, Object> result = new LinkedHashMap<>();

        // File information
        result.put("fileName", fileName);
        result.put("fileExtension", extension);
        result.put("fileSizeBytes", file.getSize());
        result.put("fileSizeKB", file.getSize() / 1024.0);

        // Text statistics
        result.put("lineCount", lineCount);
        result.put("paragraphCount", paragraphCount);
        result.put("wordCount", wordCount);
        result.put("uniqueWordCount", uniqueWordCount);
        result.put("characterCount", characterCount);
        result.put("charactersWithoutSpaces", charactersWithoutSpaces);
        result.put("whitespaceCount", whitespaceCount);

        // Character analysis
        result.put("vowelCount", vowelCount);
        result.put("consonantCount", consonantCount);
        result.put("digitCount", digitCount);
        result.put("uppercaseCount", uppercaseCount);
        result.put("lowercaseCount", lowercaseCount);
        result.put("specialCharacterCount", specialCharacterCount);

        // Advanced text analysis
        result.put("sentenceCount", sentenceCount);
        result.put("averageWordLength", averageWordLength);
        result.put("longestWord", longestWord);
        result.put("shortestWord", shortestWord);
        result.put("mostFrequentWord", mostFrequentWord);
        result.put("wordFrequency", wordFrequency);
        result.put("characterFrequency", characterFrequency);

        return result;
    }

    // Extract words from text
    private List<String> extractWords(String content) {

        List<String> words = new ArrayList<>();

        Pattern pattern = Pattern.compile("[\\p{L}\\p{N}]+");
        Matcher matcher = pattern.matcher(content);

        while (matcher.find()) {
            words.add(matcher.group().toLowerCase(Locale.ROOT));
        }

        return words;
    }

    // Count paragraphs
    private int countParagraphs(String content) {

        String trimmed = content.trim();

        if (trimmed.isEmpty()) {
            return 0;
        }

        String[] paragraphs = trimmed.split("\\R\\s*\\R");

        return paragraphs.length;
    }

    // Count sentences
    private int countSentences(String content) {

        String trimmed = content.trim();

        if (trimmed.isEmpty()) {
            return 0;
        }

        String[] sentences = trimmed.split("[.!?]+");

        int count = 0;

        for (String sentence : sentences) {
            if (!sentence.isBlank()) {
                count++;
            }
        }

        return count;
    }

    // Count vowels
    private int countVowels(String content) {

        int count = 0;

        for (char c : content.toLowerCase(Locale.ROOT).toCharArray()) {
            if ("aeiou".indexOf(c) != -1) {
                count++;
            }
        }

        return count;
    }

    // Count consonants
    private int countConsonants(String content) {

        int count = 0;

        for (char c : content.toLowerCase(Locale.ROOT).toCharArray()) {
            if (c >= 'a' && c <= 'z' && "aeiou".indexOf(c) == -1) {
                count++;
            }
        }

        return count;
    }

    // Count digits
    private int countDigits(String content) {

        int count = 0;

        for (char c : content.toCharArray()) {
            if (Character.isDigit(c)) {
                count++;
            }
        }

        return count;
    }

    // Count whitespaces
    private int countWhitespaces(String content) {

        int count = 0;

        for (char c : content.toCharArray()) {
            if (Character.isWhitespace(c)) {
                count++;
            }
        }

        return count;
    }

    // Count uppercase letters
    private int countUppercase(String content) {

        int count = 0;

        for (char c : content.toCharArray()) {
            if (Character.isUpperCase(c)) {
                count++;
            }
        }

        return count;
    }

    // Count lowercase letters
    private int countLowercase(String content) {

        int count = 0;

        for (char c : content.toCharArray()) {
            if (Character.isLowerCase(c)) {
                count++;
            }
        }

        return count;
    }

    // Count special characters
    private int countSpecialCharacters(String content) {

        int count = 0;

        for (char c : content.toCharArray()) {
            if (!Character.isLetterOrDigit(c)
                    && !Character.isWhitespace(c)) {
                count++;
            }
        }

        return count;
    }

    // Count unique words
    private int countUniqueWords(List<String> words) {

        return new HashSet<>(words).size();
    }

    // Calculate average word length
    private double calculateAverageWordLength(List<String> words) {

        if (words.isEmpty()) {
            return 0.0;
        }

        int totalLength = 0;

        for (String word : words) {
            totalLength += word.codePointCount(0, word.length());
        }

        return (double) totalLength / words.size();
    }

    // Find longest word
    private String findLongestWord(List<String> words) {

        String longest = "";

        for (String word : words) {
            if (word.length() > longest.length()) {
                longest = word;
            }
        }

        return longest;
    }

    // Find shortest word
    private String findShortestWord(List<String> words) {

        if (words.isEmpty()) {
            return "";
        }

        String shortest = words.get(0);

        for (String word : words) {
            if (word.length() < shortest.length()) {
                shortest = word;
            }
        }

        return shortest;
    }

    // Find most frequent word
    private String findMostFrequentWord(List<String> words) {

        Map<String, Integer> frequency = getWordFrequency(words);

        String mostFrequent = "";

        int maxCount = 0;

        for (Map.Entry<String, Integer> entry : frequency.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                mostFrequent = entry.getKey();
            }
        }

        return mostFrequent;
    }

    // Get word frequency
    private Map<String, Integer> getWordFrequency(List<String> words) {

        Map<String, Integer> frequency = new LinkedHashMap<>();

        for (String word : words) {
            frequency.put(
                    word,
                    frequency.getOrDefault(word, 0) + 1
            );
        }

        return frequency;
    }

    // Get character frequency
    private Map<Character, Integer> getCharacterFrequency(String content) {

        Map<Character, Integer> frequency = new LinkedHashMap<>();

        for (char c : content.toCharArray()) {

            if (!Character.isWhitespace(c)) {
                frequency.put(
                        c,
                        frequency.getOrDefault(c, 0) + 1
                );
            }
        }

        return frequency;
    }

    // Get file extension
    private String getFileExtension(String fileName) {

        int dotIndex = fileName.lastIndexOf('.');

        if (dotIndex == -1 || dotIndex == fileName.length() - 1) {
            return "No extension";
        }

        return fileName.substring(dotIndex + 1).toLowerCase(Locale.ROOT);
    }
}
