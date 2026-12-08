package com.example.onlineexaminationsystem;

import com.example.onlineexaminationsystem.utils.MatchingQuestionUtils;
import com.example.onlineexaminationsystem.model.Question;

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
    public void gradesMatchingRowsIndependentlyAndIgnoresAnswerOrder() {
        List<String> choices = Arrays.asList("Alpha", "Beta", "Gamma");
        String key = "1=1+3;2=2";

        assertTrue(MatchingQuestionUtils.isAnswerCorrect("2=B;1=C+A", key, choices));
        assertEquals(1, MatchingQuestionUtils.getCorrectPairCount("1=A+C;2=A", key, choices));
        assertEquals(1.5, MatchingQuestionUtils.getCorrectPairCount("1=A+C;2=A", key, choices) * 1.5, 0.0001);
    }

    @Test
    public void acceptsEquivalentLetteredAndNumberedMatchingFormats() {
        List<String> choices = Arrays.asList("Alpha", "Beta");

        assertTrue(MatchingQuestionUtils.isAnswerCorrect("1 = A.; 2 = (B)", "1=1;2=2", choices));
        assertEquals(2, MatchingQuestionUtils.getCorrectPairCount("1=A, 2=B", "1=1;2=2", choices));
        assertEquals(1, MatchingQuestionUtils.getCorrectPairCount("1=A;2=A", "1=1;2=2", choices));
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

    @Test
    public void matchingQuestionPointsArePerItemAndSupportFractions() {
        Question question = new Question(1, Question.TYPE_MATCHING, "",
                "CPU\nRAM\nGPU", "Processor\nMemory\nGraphics", "", "", "", 0,
                "1=1;2=2;3=3", 1.5, "");

        assertEquals(1.5, question.getPoints(), 0.0001);
        assertEquals(4.5, MatchingQuestionUtils.getTotalPoints(question), 0.0001);
        assertEquals("4.5", MatchingQuestionUtils.formatPoints(
                MatchingQuestionUtils.getTotalPoints(question)));
    }
}
