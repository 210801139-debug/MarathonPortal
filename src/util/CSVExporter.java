package util;

import java.util.List;

public final class CSVExporter {
    private CSVExporter() {
    }

    public static void export(String filePath, List<String> headers, List<List<String>> rows) {
        StringBuilder builder = new StringBuilder();
        builder.append(String.join(",", headers)).append(System.lineSeparator());
        for (List<String> row : rows) {
            builder.append(String.join(",", row)).append(System.lineSeparator());
        }
        FileUtil.writeLines(filePath, List.of(builder.toString().split(System.lineSeparator())));
    }
}