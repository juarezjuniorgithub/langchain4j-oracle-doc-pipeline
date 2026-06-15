package com.oracle.dev.jdbc.langchain4j;

import java.util.LinkedHashMap;
import java.util.Map;

public record HtmlPageMetadata(String title, String description, String keywords, String author, String openGraphTitle,
    String openGraphDescription) {

  public Map<String, String> toMap() {
    Map<String, String> values = new LinkedHashMap<>();
    values.put("title", title);
    values.put("description", description);
    values.put("keywords", keywords);
    values.put("author", author);
    values.put("open_graph_title", openGraphTitle);
    values.put("open_graph_description", openGraphDescription);
    return values;
  }
}
