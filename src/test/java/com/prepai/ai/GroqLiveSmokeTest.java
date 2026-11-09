package com.prepai.ai;

import com.prepai.config.GroqConfig;
import com.prepai.model.Difficulty;
import com.prepai.model.McqQuestion;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class GroqLiveSmokeTest {

    @Test
    public void testLiveGroqSmoke() throws Exception {
        Assumptions.assumeTrue("true".equalsIgnoreCase(System.getProperty("prepai.live")));

        GroqConfig config = GroqConfig.load();
        Assumptions.assumeTrue(config.isConfigured(), "GroqConfig is not configured with a valid API key");

        GroqClient client = new GroqClient(config);
        AiPromptBuilder.PromptBundle prompt = AiPromptBuilder.buildPrompt(
                "Java Programming",
                "Records & Sealed Classes",
                Difficulty.MEDIUM,
                5
        );

        String rawResponse = client.complete(prompt, 5);
        assertNotNull(rawResponse);

        List<McqQuestion> questions = AiQuestionParser.parse(1, Difficulty.MEDIUM, rawResponse, new Random());
        assertFalse(questions.isEmpty());

        System.out.println("Questions received: " + questions.size());
        System.out.println("First question: " + questions.get(0).getText());
    }
}
