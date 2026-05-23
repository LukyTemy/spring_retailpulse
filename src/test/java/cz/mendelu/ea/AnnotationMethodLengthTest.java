package cz.mendelu.ea;

import static org.junit.jupiter.api.Assertions.fail;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

public class AnnotationMethodLengthTest {

  @Test
  void methodsDoNotExceed20Lines() throws Exception {
    Path src = Paths.get("src/main/java");
    if (!Files.exists(src)) return;

    List<String> violations = new ArrayList<>();

    Files.walk(src)
        .filter(p -> p.toString().endsWith(".java"))
        .forEach(
            p -> {
              try {
                String content = Files.readString(p);
                // strip block comments and line comments
                content = content.replaceAll("(?s)/\\*.*?\\*/", "");
                content = content.replaceAll("//.*", "");

                // remove annotation blocks starting with '@' (skip their parameters)
                StringBuilder sb = new StringBuilder();
                int len = content.length();
                for (int i = 0; i < len; i++) {
                  char c = content.charAt(i);
                  if (c == '@') {
                    int j = i + 1;
                    while (j < len
                        && (Character.isJavaIdentifierPart(content.charAt(j))
                            || content.charAt(j) == '.'
                            || Character.isWhitespace(content.charAt(j)))) j++;
                    if (j < len && content.charAt(j) == '(') {
                      int depth = 1;
                      j++;
                      while (j < len && depth > 0) {
                        char d = content.charAt(j);
                        if (d == '(') depth++;
                        else if (d == ')') depth--;
                        j++;
                      }
                      i = j - 1;
                      continue;
                    } else {
                      while (j < len && content.charAt(j) != '\n') j++;
                      i = j - 1;
                      continue;
                    }
                  }
                  sb.append(c);
                }

                List<String> lines = java.util.Arrays.asList(sb.toString().split("\\r?\\n"));
                int n = lines.size();

                for (int i = 0; i < n; i++) {
                  String line = lines.get(i);
                  if (!line.contains("(")) continue;
                  String trimmed = line.trim();
                  if (!(trimmed.startsWith("public")
                      || trimmed.startsWith("private")
                      || trimmed.startsWith("protected"))) continue;

                  // skip declarations
                  String headerPreview = line + (i + 1 < n ? " " + lines.get(i + 1) : "");
                  if (headerPreview.contains(" class ")
                      || headerPreview.contains(" interface ")
                      || headerPreview.contains(" enum ")
                      || headerPreview.contains(" record ")) continue;

                  int braceLine = -1;
                  if (line.contains("{")) braceLine = i;
                  else {
                    for (int j = i + 1; j < Math.min(n, i + 8); j++) {
                      if (lines.get(j).contains("{")) {
                        braceLine = j;
                        break;
                      }
                    }
                  }
                  if (braceLine == -1) continue;

                  StringBuilder header = new StringBuilder();
                  for (int k = i; k <= braceLine; k++) header.append(lines.get(k)).append(' ');
                  if (!header.toString().contains(")")) continue;

                  String headerText = header.toString().trim();
                  if (headerText.contains("=") || headerText.startsWith("return")) continue;

                  int depth = 0;
                  int endLine = -1;
                  for (int k = braceLine; k < n; k++) {
                    String l = lines.get(k);
                    for (char ch : l.toCharArray()) {
                      if (ch == '{') depth++;
                      else if (ch == '}') {
                        depth--;
                        if (depth == 0) {
                          endLine = k;
                          break;
                        }
                      }
                    }
                    if (endLine != -1) break;
                  }
                  if (endLine == -1) continue;
                  int bodyLines = Math.max(0, endLine - braceLine - 1);
                  if (bodyLines > 20) {
                    String methodName = "(unknown)";
                    int idx = headerText.indexOf('(');
                    if (idx > 0) {
                      String before = headerText.substring(0, idx).trim();
                      String[] parts = before.split("\\s+");
                      methodName = parts[parts.length - 1];
                    }
                    violations.add(
                        p.toString()
                            + "["
                            + (braceLine + 1)
                            + "-"
                            + (endLine + 1)
                            + "] "
                            + methodName
                            + " -> "
                            + bodyLines
                            + " lines");
                  }
                }
              } catch (Exception e) {
                throw new RuntimeException(e);
              }
            });

    if (!violations.isEmpty()) {
      StringBuilder sb = new StringBuilder("Methods exceeding 20 lines:\n");
      for (String v : violations) sb.append(v).append('\n');
      fail(sb.toString());
    }
  }
}
