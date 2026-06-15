package com.oracle.dev.jdbc.langchain4j;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.oracle.OracleDocumentLoader;
import java.sql.Connection;
import java.util.List;
import java.util.Map;

public class OracleDocumentLoaderTable {

  public static void main(String[] args) throws Exception {
    OracleDocumentConfig.verifyExternalDocumentsExist();
    try {
      try (Connection connection = OracleDbUtils.getConnectionFromPooledDataSource()) {
        OracleDocumentTableRepository.ensureTableExists(connection);
        OracleDocumentTableRepository.loadExternalDocumentsIntoTable(connection);

        List<Document> documents = loadFromTable(connection);
        OracleDocumentPrinter.printDocuments("OracleDocumentLoader table preference", documents);
        printTableMetadataColumns(connection, documents);
      }
    } finally {
      OracleDbUtils.shutdownForCommandLineExit();
    }
  }

  public static List<Document> loadFromTable(Connection connection) throws Exception {
    String owner = OracleDocumentTableRepository.currentSchema(connection);
    OracleDocumentLoader loader = new OracleDocumentLoader(connection);
    return loader.loadDocuments(OracleDocumentConfig.tableLoaderPreference(owner));
  }

  public static void printTableMetadataColumns(Connection connection, List<Document> documents) throws Exception {
    for (Document document : documents) {
      String rowId = document.metadata().getString("rowid");
      Map<String, String> storedMetadata = OracleDocumentTableRepository.findStoredMetadataByRowId(connection, rowId);
      OracleDocumentPrinter.printStoredMetadata("Metadata columns for rowid " + rowId, storedMetadata);
    }
  }
}
