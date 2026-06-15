package com.oracle.dev.jdbc.langchain4j;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.oracle.OracleDocumentLoader;
import java.nio.file.Path;
import java.sql.Connection;
import java.util.List;

public class OracleDocumentLoaderFile {

  public static void main(String[] args) throws Exception {
    OracleDocumentConfig.verifyExternalDocumentsExist();
    try {
      try (Connection connection = OracleDbUtils.getConnectionFromPooledDataSource()) {
        List<Document> pdfDocuments = loadSingleFile(connection, OracleDocumentConfig.pdfPath());
        OracleDocumentPrinter.printDocuments("OracleDocumentLoader single PDF file preference", pdfDocuments);

        List<Document> htmlDocuments = loadSingleFile(connection, OracleDocumentConfig.htmlPath());
        OracleDocumentPrinter.printDocuments("OracleDocumentLoader single HTML file preference", htmlDocuments);
      }
    } finally {
      OracleDbUtils.shutdownForCommandLineExit();
    }
  }

  public static List<Document> loadSingleFile(Connection connection, Path filePath) throws Exception {
    OracleDocumentLoader loader = new OracleDocumentLoader(connection);
    return loader.loadDocuments(OracleDocumentConfig.fileLoaderPreference(filePath));
  }
}
