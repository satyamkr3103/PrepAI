package com.prepai.component;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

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
                getChildren().add(buildProseNode(seg.content()));
            }
        }
    }

    private Node buildProseNode(String prose) {
        if (!prose.contains("`")) {
            Label proseLabel = new Label(prose);
            proseLabel.getStyleClass().add("quiz-question-prose");
            proseLabel.setWrapText(true);
            return proseLabel;
        }

        TextFlow flow = new TextFlow();
        flow.getStyleClass().add("quiz-prose-flow");
        int idx = 0;
        while (idx < prose.length()) {
            int backtick = prose.indexOf('`', idx);
            if (backtick == -1) {
                Text text = new Text(prose.substring(idx));
                text.getStyleClass().add("quiz-prose-text");
                flow.getChildren().add(text);
                break;
            }
            if (backtick > idx) {
                Text text = new Text(prose.substring(idx, backtick));
                text.getStyleClass().add("quiz-prose-text");
                flow.getChildren().add(text);
            }
            int nextBacktick = prose.indexOf('`', backtick + 1);
            if (nextBacktick == -1) {
                Text text = new Text(prose.substring(backtick));
                text.getStyleClass().add("quiz-prose-text");
                flow.getChildren().add(text);
                break;
            }
            String inlineCode = prose.substring(backtick + 1, nextBacktick);
            Text codeText = new Text(inlineCode);
            codeText.getStyleClass().add("quiz-inline-code-text");
            flow.getChildren().add(codeText);
            idx = nextBacktick + 1;
        }
        return flow;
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

