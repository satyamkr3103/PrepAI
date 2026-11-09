package com.prepai.ai;

import com.prepai.exception.AiException;
import com.prepai.model.AnswerOption;
import com.prepai.model.Difficulty;
import com.prepai.model.McqQuestion;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AiQuestionParserTest {

  private String createValidQuestionsJson(int count) {
    StringBuilder sb = new StringBuilder("{\"questions\":[");
    for (int i = 0; i < count; i++) {
      if (i > 0)
        sb.append(",");
      sb.append(String.format(
          "{\"question\":\"What is question %d?\",\"options\":[\"First %d\",\"Second %d\",\"Third %d\",\"Fourth %d\"],\"correctIndex\":1,\"explanation\":\"This is the conceptual explanation for item %d.\"}",
          i, i, i, i, i, i));
    }
    sb.append("]}");
    return sb.toString();
  }

  @Test
  public void testParseValidJsonWithFences() throws Exception {
    String json = createValidQuestionsJson(5);
    String fenced = "```json\n" + json + "\n```";

    List<McqQuestion> questions = AiQuestionParser.parse(1, Difficulty.EASY, fenced, new Random(42));
    assertEquals(5, questions.size());
    assertEquals("What is question 0?", questions.get(0).getText());
  }

  @Test
  public void testMalformedJsonThrowsBadResponse() {
    String malformed = "{ this is not json }";
    AiException ex = assertThrows(AiException.class,
        () -> AiQuestionParser.parse(1, Difficulty.EASY, malformed, new Random()));
    assertEquals(AiException.Reason.BAD_RESPONSE, ex.getReason());
  }

  @Test
  public void testOffTopicErrorThrowsOffTopicReason() {
    String errorJson = "{\"error\":\"The topic 'Cooking recipes' does not belong to Java Programming.\"}";
    AiException ex = assertThrows(AiException.class,
        () -> AiQuestionParser.parse(1, Difficulty.EASY, errorJson, new Random()));
    assertEquals(AiException.Reason.OFF_TOPIC, ex.getReason());
    assertTrue(ex.getMessage().contains("Cooking recipes"));
  }

  @Test
  public void testDropInvalidItemsAndEnforceMinimumCount() {
    String mixedJson = """
        {
          "questions": [
            {
              "question": "Valid Q1?",
              "options": ["A1", "B1", "C1", "D1"],
              "correctIndex": 0,
              "explanation": "Valid explanation."
            },
            {
              "question": "Bad options count?",
              "options": ["A", "B", "C"],
              "correctIndex": 0,
              "explanation": "Valid."
            },
            {
              "question": "Duplicate options?",
              "options": ["Same", "Same", "C", "D"],
              "correctIndex": 0,
              "explanation": "Valid."
            },
            {
              "question": "Bad correctIndex?",
              "options": ["A", "B", "C", "D"],
              "correctIndex": 5,
              "explanation": "Valid."
            },
            {
              "question": "Explanation with letter?",
              "options": ["A", "B", "C", "D"],
              "correctIndex": 1,
              "explanation": "Option B is correct because of syntax."
            }
          ]
        }
        """;

    AiException ex = assertThrows(AiException.class,
        () -> AiQuestionParser.parse(1, Difficulty.MEDIUM, mixedJson, new Random()));
    assertEquals(AiException.Reason.BAD_RESPONSE, ex.getReason());
  }

  @Test
  public void testDuplicateQuestionsDropped() throws Exception {
    String json = """
        {
          "questions": [
            {"question": "Repeat Question?", "options": ["A1", "B1", "C1", "D1"], "correctIndex": 0, "explanation": "Exp 1"},
            {"question": "repeat question?", "options": ["A2", "B2", "C2", "D2"], "correctIndex": 1, "explanation": "Exp 2"},
            {"question": "Distinct 1?", "options": ["A3", "B3", "C3", "D3"], "correctIndex": 2, "explanation": "Exp 3"},
            {"question": "Distinct 2?", "options": ["A4", "B4", "C4", "D4"], "correctIndex": 3, "explanation": "Exp 4"},
            {"question": "Distinct 3?", "options": ["A5", "B5", "C5", "D5"], "correctIndex": 0, "explanation": "Exp 5"},
            {"question": "Distinct 4?", "options": ["A6", "B6", "C6", "D6"], "correctIndex": 1, "explanation": "Exp 6"}
          ]
        }
        """;

    List<McqQuestion> result = AiQuestionParser.parse(1, Difficulty.HARD, json, new Random(10));
    assertEquals(5, result.size());
  }

  @Test
  public void testOptionShuffleRemapping() throws Exception {
    String json = """
        {
          "questions": [
            {"question": "Q1?", "options": ["Alpha", "Beta", "Gamma", "Delta"], "correctIndex": 2, "explanation": "Explanation 1"},
            {"question": "Q2?", "options": ["A2", "B2", "C2", "D2"], "correctIndex": 0, "explanation": "Explanation 2"},
            {"question": "Q3?", "options": ["A3", "B3", "C3", "D3"], "correctIndex": 1, "explanation": "Explanation 3"},
            {"question": "Q4?", "options": ["A4", "B4", "C4", "D4"], "correctIndex": 3, "explanation": "Explanation 4"},
            {"question": "Q5?", "options": ["A5", "B5", "C5", "D5"], "correctIndex": 0, "explanation": "Explanation 5"}
          ]
        }
        """;

    Random fixedRandom = new Random(12345);
    List<McqQuestion> questions = AiQuestionParser.parse(1, Difficulty.EASY, json, fixedRandom);

    McqQuestion q1 = questions.get(0);
    String correctOptionText = switch (q1.getCorrectOption()) {
      case A -> q1.getOptionA();
      case B -> q1.getOptionB();
      case C -> q1.getOptionC();
      case D -> q1.getOptionD();
    };

    assertEquals("Gamma", correctOptionText);
  }
}
