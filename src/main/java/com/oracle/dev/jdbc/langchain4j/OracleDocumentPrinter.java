package com.oracle.dev.jdbc.langchain4j;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.segment.TextSegment;
import java.util.List;
import java.util.Map;

public final class OracleDocumentPrinter {

  private OracleDocumentPrinter() {
  }

  public static void printDocuments(String heading, List<Document> documents) {
    System.out.println();
    System.out.println("== " + heading + " ==");
    System.out.println("Documents loaded: " + documents.size());
    for (int i = 0; i < documents.size(); i++) {
      Document document = documents.get(i);
      System.out.printf("Document %d%n", i + 1);
      System.out.println("Metadata: " + document.metadata().toMap());
      System.out.println("Text preview: " + OracleDocumentConfig.preview(document.text()));
    }
  }

  public static void printStoredMetadata(String heading, Map<String, String> metadata) {
    System.out.println();
    System.out.println("== " + heading + " ==");
    if (metadata.isEmpty()) {
      System.out.println("No stored metadata found for this document row.");
      return;
    }
    metadata.forEach((key, value) -> System.out.println(key + ": " + value));
  }

  public static void printSegments(String heading, List<TextSegment> segments) {
    System.out.println();
    System.out.println("== " + heading + " ==");
    System.out.println("Segments created: " + segments.size());
    int limit = Math.min(3, segments.size());
    for (int i = 0; i < limit; i++) {
      TextSegment segment = segments.get(i);
      System.out.printf("Segment %d metadata: %s%n", i + 1, segment.metadata().toMap());
      System.out.println("Segment preview: " + OracleDocumentConfig.preview(segment.text()));
    }
  }

  public static void printRawChunks(String heading, String[] chunks) {
    System.out.println();
    System.out.println("== " + heading + " ==");
    System.out.println("Raw chunks created: " + chunks.length);
    int limit = Math.min(3, chunks.length);
    for (int i = 0; i < limit; i++) {
      System.out.printf("Chunk %d: %s%n", i + 1, OracleDocumentConfig.preview(chunks[i]));
    }
  }
}
