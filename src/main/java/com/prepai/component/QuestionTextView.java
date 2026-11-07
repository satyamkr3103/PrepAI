package com.prepai.component;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class QuestionTextView extends VBox {

    public QuestionTextView() {
        setSpacing(12.0);
        setFillWidth(true);
    }

    public QuestionTextView(String text) {
        this();
        setText(text);
    }

    public void setText(String rawText) {
        getChildren().clear();
        if (rawText == null || rawText.isBlank()) {
            return;
        }

        List<ParsedSegment> segments = parseText(rawText);
        for (ParsedSegment seg : segments) {
            if (seg.isCode()) {
                VBox codeBox = new VBox();
                codeBox.getStyleClass().add("code-snippet-box");
                codeBox.setPadding(new Insets(12.0, 16.0, 12.0, 16.0));

                Label codeLabel = new Label(seg.content());
                codeLabel.getStyleClass().add("code-snippet-text");
                codeLabel.setWrapText(false);

                codeBox.getChildren().add(codeLabel);
                getChildren().add(codeBox);
            } else {
                Label proseLabel = new Label(seg.content());
                proseLabel.getStyleClass().add("quiz-question-prose");
                proseLabel.setWrapText(true);
                getChildren().add(proseLabel);
            }
        }
    }

    private record ParsedSegment(String content, boolean isCode) {
    }

    private List<ParsedSegment> parseText(String text) {
        List<ParsedSegment> result = new ArrayList<>();
        if (!text.contains("```")) {
            result.add(new ParsedSegment(text.trim(), false));
            return result;
        }

        int index = 0;
        while (index < text.length()) {
            int fenceStart = text.indexOf("```", index);
            if (fenceStart == -1) {
                String remaining = text.substring(index).trim();
                if (!remaining.isEmpty()) {
                    result.add(new ParsedSegment(remaining, false));
                }
                break;
            }

            if (fenceStart > index) {
                String prose = text.substring(index, fenceStart).trim();
                if (!prose.isEmpty()) {
                    result.add(new ParsedSegment(prose, false));
                }
            }

            int codeStart = fenceStart + 3;
            int endOfLang = text.indexOf('\n', codeStart);
            int codeBodyStart = codeStart;
            if (endOfLang != -1 && endOfLang < text.indexOf("```", codeStart)) {
                codeBodyStart = endOfLang + 1;
            }

            int fenceEnd = text.indexOf("```", codeBodyStart);
            if (fenceEnd == -1) {
                String code = text.substring(codeBodyStart).trim();
                result.add(new ParsedSegment(code, true));
                break;
            } else {
                String code = text.substring(codeBodyStart, fenceEnd).trim();
                result.add(new ParsedSegment(code, true));
                index = fenceEnd + 3;
            }
        }

        return result;
    }
}
