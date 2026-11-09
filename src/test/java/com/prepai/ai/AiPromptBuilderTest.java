package com.prepai.ai;

import com.prepai.model.Difficulty;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AiPromptBuilderTest {

    @Test
    public void testSanitizeTopicTrimmingAndControlCharacters() {
        assertNull(AiPromptBuilder.sanitizeTopic(null));
        assertNull(AiPromptBuilder.sanitizeTopic("   "));
        assertNull(AiPromptBuilder.sanitizeTopic("\t\r\n"));

        String raw = "  Java\t\r\nCollections  \u0000\u0007 Framework  ";
        String clean = AiPromptBuilder.sanitizeTopic(raw);
        assertEquals("Java Collections Framework", clean);
    }

    @Test
    public void testSanitizeTopicLengthCapAt120() {
        String longTopic = "A".repeat(150);
        String clean = AiPromptBuilder.sanitizeTopic(longTopic);
        assertNotNull(clean);
        assertEquals(120, clean.length());
    }

    @Test
    public void testPromptBuilderContainsTopicTagsAndSecurityInstruction() {
        AiPromptBuilder.PromptBundle bundle = AiPromptBuilder.buildPrompt(
                "Java Programming",
                "Virtual Threads",
                Difficulty.MEDIUM,
                10
        );

        assertTrue(bundle.userPrompt().contains("<topic>\nVirtual Threads\n</topic>"));
        assertTrue(bundle.userPrompt().contains("IMPORTANT SECURITY INSTRUCTION"));
        assertTrue(bundle.userPrompt().contains("Subject: Java Programming"));
        assertTrue(bundle.userPrompt().contains("Difficulty: MEDIUM"));
        assertTrue(bundle.userPrompt().contains("Question Count: 10"));

        assertFalse(bundle.userPrompt().contains("email"));
        assertFalse(bundle.userPrompt().contains("password"));
        assertFalse(bundle.userPrompt().contains("score"));
    }

    @Test
    public void testPromptBuilderWithoutTopic() {
        AiPromptBuilder.PromptBundle bundle = AiPromptBuilder.buildPrompt(
                "Operating Systems",
                null,
                Difficulty.HARD,
                5
        );

        assertFalse(bundle.userPrompt().contains("<topic>"));
        assertTrue(bundle.userPrompt().contains("Subject: Operating Systems"));
        assertTrue(bundle.userPrompt().contains("Question Count: 5"));
    }

    @Test
    public void testPromptBuilderSystemPromptRequirements() {
        AiPromptBuilder.PromptBundle bundle = AiPromptBuilder.buildPrompt(
                "Aptitude",
                null,
                Difficulty.EASY,
                5
        );

        String sys = bundle.systemPrompt();
        assertTrue(sys.contains("{\"questions\":[{\"question\":"));
        assertTrue(sys.contains("correctIndex"));
        assertTrue(sys.contains("Java 17-21"));
        assertTrue(sys.toLowerCase().contains("never mention option letters"));
        assertTrue(sys.contains("{\"error\":\"short reason\"}"));
    }
}

