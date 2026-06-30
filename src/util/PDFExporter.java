package util;

import java.util.List;

public final class PDFExporter {
    private PDFExporter() {
    }

    public static void exportReport(String filePath, String title, List<String> lines) {
        StringBuilder builder = new StringBuilder();
        builder.append(title).append(System.lineSeparator());
        builder.append("------------------------------------------------------------").append(System.lineSeparator());
        for (String line : lines) {
            builder.append(line).append(System.lineSeparator());
        }
        FileUtil.writeLines(filePath, List.of(builder.toString().split(System.lineSeparator())));
    }
}