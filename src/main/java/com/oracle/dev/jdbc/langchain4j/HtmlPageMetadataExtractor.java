package com.oracle.dev.jdbc.langchain4j;

import java.io.IOException;
import java.nio.file.Path;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

public final class HtmlPageMetadataExtractor {

  private HtmlPageMetadataExtractor() {
  }

  public static HtmlPageMetadata extract(Path htmlPath) throws IOException {
    Document html = Jsoup.parse(htmlPath.toFile(), "UTF-8");
    return new HtmlPageMetadata(trimToNull(html.title()), firstMetaContent(html, "meta[name=description]"),
        firstMetaContent(html, "meta[name=keywords]"), firstMetaContent(html, "meta[name=author]"),
        firstMetaContent(html, "meta[property=og:title]"), firstMetaContent(html, "meta[property=og:description]"));
  }

  private static String firstMetaContent(Document html, String selector) {
    return trimToNull(html.select(selector).attr("content"));
  }

  private static String trimToNull(String value) {
    if (value == null) {
      return null;
    }
    String trimmed = value.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }
}
