package com.oracle.dev.jdbc.langchain4j;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.jsoup.Jsoup;

public final class OracleDocumentConfig {

  public static final Path DOCUMENTS_DIRECTORY = Path.of("C:\\documents-directory");
  public static final String PDF_FILE_NAME = "Whats-in-OracleDB-23ai-for-Java-Developers.pdf";
  public static final String HTML_FILE_NAME = "langchain4j-oracle-doc-loader.html";

  public static final String TABLE_NAME = "LC4J_ORACLE_DOCUMENTS";
  public static final String DOCUMENT_COLUMN = "DOCUMENT_BLOB";

  private OracleDocumentConfig() {
  }

  public static Path pdfPath() {
    return DOCUMENTS_DIRECTORY.resolve(PDF_FILE_NAME);
  }

  public static Path htmlPath() {
    return DOCUMENTS_DIRECTORY.resolve(HTML_FILE_NAME);
  }

  public static List<Path> sourceDocumentPaths() {
    return List.of(pdfPath(), htmlPath());
  }

  public static void verifyExternalDocumentsExist() throws IOException {
    for (Path documentPath : sourceDocumentPaths()) {
      if (!Files.isRegularFile(documentPath)) {
        throw new IOException("Required sample document does not exist: " + documentPath);
      }
    }
    verifyHtmlContainsText(htmlPath());
  }

  public static String directoryLoaderPreference() {
    Map<String, String> pref = new LinkedHashMap<>();
    pref.put("dir", DOCUMENTS_DIRECTORY.toString());
    return toJsonObject(pref);
  }

  public static String fileLoaderPreference(Path filePath) {
    Map<String, String> pref = new LinkedHashMap<>();
    pref.put("file", filePath.toString());
    return toJsonObject(pref);
  }

  public static String tableLoaderPreference(String owner) {
    Map<String, String> pref = new LinkedHashMap<>();
    pref.put("owner", owner);
    pref.put("tablename", TABLE_NAME);
    pref.put("colname", DOCUMENT_COLUMN);
    return toJsonObject(pref);
  }

  public static String splitterPreference() {
    Map<String, String> pref = new LinkedHashMap<>();
    pref.put("by", "words");
    pref.put("max", "120");
    pref.put("overlap", "20");
    pref.put("split", "sentence");
    pref.put("normalize", "all");
    return toJsonObject(pref);
  }

  public static String toJsonObject(Map<String, String> values) {
    return values.entrySet().stream().filter(entry -> !isBlank(entry.getValue()))
        .map(entry -> quote(entry.getKey()) + ":" + quote(entry.getValue())).collect(Collectors.joining(",", "{", "}"));
  }

  public static String preview(String text) {
    if (text == null) {
      return "";
    }
    String normalized = text.replaceAll("\\s+", " ").trim();
    int maxLength = 180;
    if (normalized.length() <= maxLength) {
      return normalized;
    }
    return normalized.substring(0, maxLength) + "...";
  }

  public static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }

  private static void verifyHtmlContainsText(Path htmlPath) throws IOException {
    String text = Jsoup.parse(htmlPath.toFile(), "UTF-8").body().text();
    if (isBlank(text)) {
      throw new IOException("The sample HTML file must contain visible body text so OracleDocumentLoader can "
          + "create a non-blank LangChain4j Document: " + htmlPath);
    }
  }

  private static String quote(String value) {
    return "\"" + escapeJson(value) + "\"";
  }

  private static String escapeJson(String value) {
    StringBuilder escaped = new StringBuilder();
    for (int i = 0; i < value.length(); i++) {
      char ch = value.charAt(i);
      switch (ch) {
      case '"' -> escaped.append("\\\"");
      case '\\' -> escaped.append("\\\\");
      case '\b' -> escaped.append("\\b");
      case '\f' -> escaped.append("\\f");
      case '\n' -> escaped.append("\\n");
      case '\r' -> escaped.append("\\r");
      case '\t' -> escaped.append("\\t");
      default -> {
        if (ch < 0x20) {
          escaped.append(String.format("\\u%04x", (int) ch));
        } else {
          escaped.append(ch);
        }
      }
      }
    }
    return escaped.toString();
  }
}
