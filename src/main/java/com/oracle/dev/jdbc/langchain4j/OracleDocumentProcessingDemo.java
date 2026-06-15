package com.oracle.dev.jdbc.langchain4j;

import dev.langchain4j.data.document.Document;
import java.sql.Connection;
import java.util.List;

public class OracleDocumentProcessingDemo {

  public static void main(String[] args) throws Exception {
    OracleDocumentConfig.verifyExternalDocumentsExist();

    try {
      try (Connection connection = OracleDbUtils.getConnectionFromPooledDataSource()) {
        OracleDocumentTableRepository.ensureTableExists(connection);
        int storedDocuments = OracleDocumentTableRepository.loadExternalDocumentsIntoTable(connection);
        System.out.println("Stored or refreshed documents in Oracle table: " + storedDocuments);

        List<Document> directoryDocuments = OracleDocumentLoaderDirectory.loadFromDirectory(connection);
        OracleDocumentPrinter.printDocuments("End-to-end directory load", directoryDocuments);

        List<Document> tableDocuments = OracleDocumentLoaderTable.loadFromTable(connection);
        OracleDocumentPrinter.printDocuments("End-to-end table load", tableDocuments);
        OracleDocumentLoaderTable.printTableMetadataColumns(connection, tableDocuments);

        OracleDocumentSplitter.demonstrate(connection, tableDocuments);
      }
    } finally {
      OracleDbUtils.shutdownForCommandLineExit();
    }
  }
}
