package model;

import java.util.ArrayList;
import java.util.List;

public class Analytics {
    private final List<String> summaryLines = new ArrayList<>();

    public void addLine(String line) {
        summaryLines.add(line);
    }

    public List<String> getSummaryLines() {
        return summaryLines;
    }
}