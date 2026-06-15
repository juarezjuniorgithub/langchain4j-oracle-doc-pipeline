package com.oracle.dev.jdbc.langchain4j;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.oracle.OracleDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import java.sql.Connection;
import java.util.List;

public class OracleDocumentSplitter {

  public static void main(String[] args) throws Exception {
    OracleDocumentConfig.verifyExternalDocumentsExist();
    try {
      try (Connection connection = OracleDbUtils.getConnectionFromPooledDataSource()) {
        OracleDocumentTableRepository.ensureTableExists(connection);
        OracleDocumentTableRepository.loadExternalDocumentsIntoTable(connection);

        OracleDocumentLoader loader = new OracleDocumentLoader(connection);
        List<Document> documents = loader.loadDocuments(
            OracleDocumentConfig.tableLoaderPreference(OracleDocumentTableRepository.currentSchema(connection)));

        demonstrate(connection, documents);
      }
    } finally {
      OracleDbUtils.shutdownForCommandLineExit();
    }
  }

  public static void demonstrate(Connection connection, List<Document> documents) throws Exception {
    dev.langchain4j.data.document.splitter.oracle.OracleDocumentSplitter splitter = new dev.langchain4j.data.document.splitter.oracle.OracleDocumentSplitter(
        connection, OracleDocumentConfig.splitterPreference());

    if (!documents.isEmpty()) {
      List<TextSegment> segmentsFromOneDocument = splitter.split(documents.getFirst());
      OracleDocumentPrinter.printSegments("OracleDocumentSplitter.split(Document)", segmentsFromOneDocument);

      String[] rawChunks = splitter.split(documents.getFirst().text());
      OracleDocumentPrinter.printRawChunks("OracleDocumentSplitter.split(String)", rawChunks);
    }

    List<TextSegment> allSegments = splitter.splitAll(documents);
    OracleDocumentPrinter.printSegments("OracleDocumentSplitter.splitAll(List<Document>)", allSegments);
  }
}
