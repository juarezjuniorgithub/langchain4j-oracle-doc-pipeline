package com.oracle.dev.jdbc.langchain4j;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.oracle.OracleDocumentLoader;
import java.sql.Connection;
import java.util.List;

public class OracleDocumentLoaderDirectory {

  public static void main(String[] args) throws Exception {
    OracleDocumentConfig.verifyExternalDocumentsExist();
    try {
      try (Connection connection = OracleDbUtils.getConnectionFromPooledDataSource()) {
        List<Document> documents = loadFromDirectory(connection);
        OracleDocumentPrinter.printDocuments("OracleDocumentLoader directory preference", documents);
      }
    } finally {
      OracleDbUtils.shutdownForCommandLineExit();
    }
  }

  public static List<Document> loadFromDirectory(Connection connection) throws Exception {
    OracleDocumentLoader loader = new OracleDocumentLoader(connection);
    return loader.loadDocuments(OracleDocumentConfig.directoryLoaderPreference());
  }
}
