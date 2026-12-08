package com.example.onlineexaminationsystem.utils;

import com.example.onlineexaminationsystem.model.Question;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.text.DecimalFormat;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MatchingQuestionUtils {
    private static final Pattern LEGACY_ITEM_SEPARATOR = Pattern.compile(
            "\\s*,\\s*(?=(?:\\d+|[A-Za-z])\\s*[.)])");

    private MatchingQuestionUtils() {}

    public static List<String> parseItems(String value) {
        List<String> items = new ArrayList<>();
        if (value == null || value.trim().isEmpty()) return items;

        String[] lines = value.trim().split("\\r?\\n");
        if (lines.length == 1) lines = LEGACY_ITEM_SEPARATOR.split(value.trim());
        for (String line : lines) {
            String item = line.trim().replaceFirst("^(?:\\d+|[A-Za-z])\\s*[.)]\\s*", "");
            if (!item.isEmpty()) items.add(item);
        }
        return items;
    }

    public static String formatItems(List<String> items) {
        return join(items, "\n");
    }

    public static String formatPairs(String answer, List<String> leftItems, List<String> rightItems) {
        Map<Integer, List<Integer>> pairs = parsePairs(answer, rightItems);
        List<String> formatted = new ArrayList<>();
        for (Map.Entry<Integer, List<Integer>> pair : pairs.entrySet()) {
            int left = pair.getKey();
            if (left >= 1 && left <= leftItems.size()) {
                List<String> matches = new ArrayList<>();
                for (int right : pair.getValue()) {
                    if (right >= 1 && right <= rightItems.size()) {
                        matches.add((char) ('A' + right - 1) + ". " + rightItems.get(right - 1));
                    }
                }
                if (!matches.isEmpty()) {
                    formatted.add(left + ". " + leftItems.get(left - 1) + "  →  " + join(matches, ", "));
                }
            }
        }
        return formatted.isEmpty() ? "No matches selected" : join(formatted, "\n");
    }

    public static boolean isAnswerCorrect(String userAnswer, String correctAnswer, List<String> rightItems) {
        Map<Integer, List<Integer>> userPairs = parsePairs(userAnswer, rightItems);
        Map<Integer, List<Integer>> correctPairs = parsePairs(correctAnswer, rightItems);
        return !correctPairs.isEmpty() && userPairs.size() == correctPairs.size()
                && userPairs.equals(correctPairs);
    }

    public static int getCorrectPairCount(String userAnswer, String correctAnswer, List<String> rightItems) {
        Map<Integer, List<Integer>> userPairs = parsePairs(userAnswer, rightItems);
        Map<Integer, List<Integer>> correctPairs = parsePairs(correctAnswer, rightItems);
        int correctCount = 0;
        for (Map.Entry<Integer, List<Integer>> pair : correctPairs.entrySet()) {
            if (pair.getValue().equals(userPairs.get(pair.getKey()))) correctCount++;
        }
        return correctCount;
    }

    public static double getTotalPoints(Question question) {
        if (question == null) return 0;
        if (!question.isMatching()) return question.getPoints();
        int itemCount = parseItems(question.getOptionA()).size();
        return question.getPoints() * itemCount;
    }

    public static String formatPoints(double points) {
        return new DecimalFormat("0.##").format(points);
    }

    public static List<Integer> getSelectedChoiceIndices(String value, List<String> rightItems, int itemCount) {
        Map<Integer, List<Integer>> pairs = parsePairs(value, rightItems);
        List<Integer> choices = new ArrayList<>();
        for (int i = 1; i <= itemCount; i++) {
            choices.add(pairs.containsKey(i) && !pairs.get(i).isEmpty()
                    ? pairs.get(i).get(0) - 1 : -1);
        }
        return choices;
    }

    public static List<String> getSelectedChoiceLabels(String value, List<String> rightItems, int itemCount) {
        Map<Integer, List<Integer>> pairs = parsePairs(value, rightItems);
        List<String> labels = new ArrayList<>();
        for (int i = 1; i <= itemCount; i++) {
            List<String> choices = new ArrayList<>();
            for (int index : pairs.containsKey(i) ? pairs.get(i) : Collections.<Integer>emptyList()) {
                if (index > 0 && index <= rightItems.size()) {
                    choices.add(String.valueOf((char) ('A' + index - 1)));
                }
            }
            labels.add(join(choices, ", "));
        }
        return labels;
    }

    public static List<Integer> parseChoiceIndices(String value, List<String> rightItems) {
        List<Integer> indices = new ArrayList<>();
        if (value == null || value.trim().isEmpty()) return indices;
        for (String token : value.trim().split("[,+\\s]+")) {
            int choice = parseRightIndex(token, rightItems);
            if (choice > 0 && !indices.contains(choice)) indices.add(choice);
        }
        Collections.sort(indices);
        return indices;
    }

    private static Map<Integer, List<Integer>> parsePairs(String value, List<String> rightItems) {
        Map<Integer, List<Integer>> pairs = new TreeMap<>();
        if (value == null || value.trim().isEmpty()) return pairs;

        String[] entries = value.split(";|\\n|,(?=\\s*\\d+\\s*[-=:>])");
        for (String entry : entries) {
            Matcher matcher = Pattern.compile("^\\s*(\\d+)\\s*[-=:>.]\\s*(.+?)\\s*$").matcher(entry);
            if (!matcher.matches()) continue;
            try {
                int left = Integer.parseInt(matcher.group(1));
                String rightValue = matcher.group(2).trim();
                List<Integer> rights = parseChoiceIndices(rightValue, rightItems);
                if (left > 0 && !rights.isEmpty()) pairs.put(left, rights);
            } catch (NumberFormatException ignored) {
                // Skip malformed legacy answer-key entries.
            }
        }
        return pairs;
    }

    private static int parseRightIndex(String value, List<String> rightItems) {
        String normalized = value.trim().replaceAll("^[\\[({]+|[\\])},.]+$", "");
        if (normalized.isEmpty()) return 0;

        try {
            int numeric = Integer.parseInt(normalized);
            if (numeric > 0 && numeric <= rightItems.size()) return numeric;
        } catch (NumberFormatException ignored) {
            // Legacy keys may identify choices by their letter label.
        }

        for (int i = 0; i < rightItems.size(); i++) {
            String letter = String.format(Locale.ROOT, "%c", 'A' + i);
            if (letter.equalsIgnoreCase(normalized)) return i + 1;
        }
        for (int i = 0; i < rightItems.size(); i++) {
            if (rightItems.get(i).equalsIgnoreCase(normalized)) return i + 1;
        }
        return 0;
    }

    private static String join(List<String> values, String separator) {
        StringBuilder result = new StringBuilder();
        for (String value : values) {
            if (result.length() > 0) result.append(separator);
            result.append(value);
        }
        return result.toString();
    }
}
