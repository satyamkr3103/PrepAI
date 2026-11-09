package com.prepai.ai;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.prepai.exception.AiException;
import com.prepai.model.AnswerOption;
import com.prepai.model.Difficulty;
import com.prepai.model.McqQuestion;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;

public final class AiQuestionParser {

    public static final int MAX_QUESTION_LENGTH = 800;
    public static final int MAX_OPTION_LENGTH = 200;
    public static final int MAX_EXPLANATION_LENGTH = 600;
    public static final int MIN_VALID_QUESTIONS = 5;

    private static final Pattern EXPLANATION_LETTER_PATTERN = Pattern.compile(
            "\\b(?:option\\s+[A-Da-d]|choice\\s+[A-Da-d]|\\([A-Da-d]\\)\\s+is\\s+(?:the\\s+)?correct|[A-Da-d]\\s+is\\s+(?:the\\s+)?correct)\\b"
    );

    private record RawParsedItem(
            String question,
            List<String> options,
            int correctIndex,
            String explanation
    ) {
    }

    private AiQuestionParser() {
    }

    public static String stripFences(String raw) {
        if (raw == null) {
            return "";
        }
        String text = raw.trim();
        if (text.startsWith("```")) {
            int firstNewline = text.indexOf('\n');
            if (firstNewline != -1) {
                text = text.substring(firstNewline + 1);
            } else {
                text = text.substring(3);
            }
        }
        if (text.endsWith("```")) {
            text = text.substring(0, text.length() - 3);
        }
        return text.trim();
    }

    public static List<McqQuestion> parse(int subjectId, Difficulty difficulty, String rawResponse, Random random)
            throws AiException {
        Objects.requireNonNull(difficulty, "Difficulty cannot be null");
        Random rnd = (random != null) ? random : new Random();

        String cleanJson = stripFences(rawResponse);
        if (cleanJson.isBlank()) {
            throw new AiException(AiException.Reason.BAD_RESPONSE, "Empty response from Groq");
        }

        JsonElement rootElement;
        try {
            rootElement = JsonParser.parseString(cleanJson);
        } catch (JsonSyntaxException e) {
            throw new AiException(AiException.Reason.BAD_RESPONSE, "Malformed JSON from Groq: " + e.getMessage(), e);
        }

        if (!rootElement.isJsonObject()) {
            throw new AiException(AiException.Reason.BAD_RESPONSE, "Root JSON element is not an object");
        }

        JsonObject root = rootElement.getAsJsonObject();
        if (root.has("error")) {
            String errorMsg = root.get("error").isJsonPrimitive()
                    ? root.get("error").getAsString()
                    : root.get("error").toString();
            throw new AiException(AiException.Reason.OFF_TOPIC, errorMsg);
        }

        if (!root.has("questions") || !root.get("questions").isJsonArray()) {
            throw new AiException(AiException.Reason.BAD_RESPONSE, "Response missing 'questions' array");
        }

        JsonArray questionsArray = root.getAsJsonArray("questions");
        List<RawParsedItem> validItems = new ArrayList<>();
        Set<String> seenQuestions = new HashSet<>();

        for (JsonElement elem : questionsArray) {
            if (!elem.isJsonObject()) {
                continue;
            }
            JsonObject item = elem.getAsJsonObject();
            if (!item.has("question") || !item.has("options") || !item.has("correctIndex") || !item.has("explanation")) {
                continue;
            }

            if (!item.get("question").isJsonPrimitive() || !item.get("options").isJsonArray()
                    || !item.get("correctIndex").isJsonPrimitive() || !item.get("explanation").isJsonPrimitive()) {
                continue;
            }

            String questionText = item.get("question").getAsString().trim();
            if (questionText.isEmpty() || questionText.length() > MAX_QUESTION_LENGTH) {
                continue;
            }

            String normalizedQuestion = questionText.toLowerCase();
            if (seenQuestions.contains(normalizedQuestion)) {
                continue;
            }

            JsonArray optionsArray = item.getAsJsonArray("options");
            if (optionsArray.size() != 4) {
                continue;
            }

            List<String> options = new ArrayList<>(4);
            Set<String> distinctOptions = new HashSet<>();
            boolean optionsValid = true;
            for (JsonElement optElem : optionsArray) {
                if (!optElem.isJsonPrimitive()) {
                    optionsValid = false;
                    break;
                }
                String opt = optElem.getAsString().trim();
                if (opt.isEmpty() || opt.length() > MAX_OPTION_LENGTH) {
                    optionsValid = false;
                    break;
                }
                options.add(opt);
                distinctOptions.add(opt.toLowerCase());
            }

            if (!optionsValid || distinctOptions.size() != 4) {
                continue;
            }

            int correctIndex;
            try {
                correctIndex = item.get("correctIndex").getAsInt();
            } catch (Exception e) {
                continue;
            }
            if (correctIndex < 0 || correctIndex > 3) {
                continue;
            }

            String explanation = item.get("explanation").getAsString().trim();
            if (explanation.isEmpty() || explanation.length() > MAX_EXPLANATION_LENGTH) {
                continue;
            }

            if (EXPLANATION_LETTER_PATTERN.matcher(explanation).find()) {
                continue;
            }

            seenQuestions.add(normalizedQuestion);
            validItems.add(new RawParsedItem(questionText, options, correctIndex, explanation));
        }

        if (validItems.size() < MIN_VALID_QUESTIONS) {
            throw new AiException(
                    AiException.Reason.BAD_RESPONSE,
                    "Fewer than 5 valid questions parsed (found " + validItems.size() + ")"
            );
        }

        List<McqQuestion> result = new ArrayList<>(validItems.size());
        for (RawParsedItem item : validItems) {
            List<String> shuffled = new ArrayList<>(item.options);
            String correctOptionText = item.options.get(item.correctIndex);
            Collections.shuffle(shuffled, rnd);

            int newCorrectIndex = shuffled.indexOf(correctOptionText);
            AnswerOption correctOption = AnswerOption.values()[newCorrectIndex];

            result.add(new McqQuestion(
                    0,
                    subjectId,
                    difficulty,
                    item.question,
                    shuffled.get(0),
                    shuffled.get(1),
                    shuffled.get(2),
                    shuffled.get(3),
                    correctOption,
                    item.explanation
            ));
        }

        return result;
    }
}

