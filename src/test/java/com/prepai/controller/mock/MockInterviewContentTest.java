package com.prepai.controller.mock;

import com.prepai.util.Messages;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class MockInterviewContentTest {

    @Test
    void testAllTenCapabilitiesPresentAndNonBlank() {
        List<String> capabilities = List.of(
                Messages.MOCK_CAP_1,
                Messages.MOCK_CAP_2,
                Messages.MOCK_CAP_3,
                Messages.MOCK_CAP_4,
                Messages.MOCK_CAP_5,
                Messages.MOCK_CAP_6,
                Messages.MOCK_CAP_7,
                Messages.MOCK_CAP_8,
                Messages.MOCK_CAP_9,
                Messages.MOCK_CAP_10
        );

        assertEquals(10, capabilities.size());
        for (String cap : capabilities) {
            assertNotNull(cap);
            assertFalse(cap.isBlank());
        }

        Set<String> unique = Set.copyOf(capabilities);
        assertEquals(10, unique.size());
    }

    @Test
    void testMockInterviewEditorialHeadersAndTags() {
        assertEquals("Mock Interview", Messages.MOCK_TITLE);
        assertEquals("PLANNED — NEXT PHASE", Messages.MOCK_BADGE);
        assertEquals("PLANNED", Messages.MOCK_CARD_TAG);
        assertEquals("Start interview", Messages.MOCK_START_BUTTON);
        assertEquals("Not available yet", Messages.MOCK_BUTTON_TOOLTIP);
        assertEquals("A future feature for rehearsing a full interview, with follow-up questions based on your answers.", Messages.MOCK_PARAGRAPH);
    }

    @Test
    void testNoForbiddenJargonInMockInterviewStrings() {
        List<String> strings = List.of(
                Messages.MOCK_TITLE,
                Messages.MOCK_BADGE,
                Messages.MOCK_CARD_TAG,
                Messages.MOCK_CAP_1,
                Messages.MOCK_CAP_2,
                Messages.MOCK_CAP_3,
                Messages.MOCK_CAP_4,
                Messages.MOCK_CAP_5,
                Messages.MOCK_CAP_6,
                Messages.MOCK_CAP_7,
                Messages.MOCK_CAP_8,
                Messages.MOCK_CAP_9,
                Messages.MOCK_CAP_10,
                Messages.MOCK_START_BUTTON,
                Messages.MOCK_BUTTON_TOOLTIP
        );

        List<String> forbidden = List.of(
                "terminal", "gateway", "benchmark", "cohort", "percentile",
                "telemetry", "proctor", "integrity", "workbench", "kernel",
                "latency", "coming soon", "preset"
        );

        for (String s : strings) {
            String lower = s.toLowerCase();
            for (String word : forbidden) {
                assertFalse(lower.contains(word), "Found forbidden word: " + word + " in: " + s);
            }
        }
    }
}

