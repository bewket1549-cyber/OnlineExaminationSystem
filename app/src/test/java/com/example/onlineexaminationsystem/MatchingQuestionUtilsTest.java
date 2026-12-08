package com.example.onlineexaminationsystem;

import com.example.onlineexaminationsystem.utils.MatchingQuestionUtils;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class MatchingQuestionUtilsTest {
    @Test
    public void parsesNewlineAndLegacyNumberedLists() {
        assertEquals(Arrays.asList("CPU", "RAM"),
                MatchingQuestionUtils.parseItems("CPU\nRAM"));
        assertEquals(Arrays.asList("CPU", "RAM"),
                MatchingQuestionUtils.parseItems("1. CPU, 2. RAM"));
    }

    @Test
    public void evaluatesAndFormatsMatchingPairs() {
        List<String> left = Arrays.asList("CPU", "RAM");
        List<String> right = Arrays.asList("Processor", "Memory");
        String key = "1=1;2=2";

        assertTrue(MatchingQuestionUtils.isAnswerCorrect(key, key, right));
        assertFalse(MatchingQuestionUtils.isAnswerCorrect("1=2;2=1", key, right));
        assertEquals(1, MatchingQuestionUtils.getCorrectPairCount("1=1;2=1", key, right));
        assertEquals("1. CPU  →  A. Processor\n2. RAM  →  B. Memory",
                MatchingQuestionUtils.formatPairs(key, left, right));
    }

    @Test
    public void supportsUnequalAndMultipleLetteredMatches() {
        List<String> choices = Arrays.asList("Alpha", "Beta", "Gamma");
        String key = "1=1+3;2=2";

        assertTrue(MatchingQuestionUtils.isAnswerCorrect("1=A, C;2=B", key, choices));
        assertEquals(2, MatchingQuestionUtils.getCorrectPairCount("1=A+C;2=B", key, choices));
        assertEquals(Arrays.asList("A, C", "B"),
                MatchingQuestionUtils.getSelectedChoiceLabels("1=1+3;2=2", choices, 2));
    }

    @Test
    public void acceptsLegacyLetterBasedAnswerKeys() {
        List<String> right = Arrays.asList("Memory", "Processor");
        assertTrue(MatchingQuestionUtils.isAnswerCorrect("1-B;2-A", "1-B;2-A", right));
        assertEquals(Arrays.asList(1, 0),
                MatchingQuestionUtils.getSelectedChoiceIndices("1-B;2-A", right, 2));
    }

    @Test
    public void ignoresMalformedLegacyPairs() {
        assertFalse(MatchingQuestionUtils.isAnswerCorrect("bad", "1=1", Collections.singletonList("One")));
    }
}
