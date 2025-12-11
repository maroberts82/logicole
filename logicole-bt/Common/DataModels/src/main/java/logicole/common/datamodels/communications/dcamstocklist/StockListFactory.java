package logicole.common.datamodels.communications.dcamstocklist;

import javax.xml.bind.annotation.XmlRegistry;

@XmlRegistry
public class StockListFactory {
    public StockListDocument createStockListDocument() {
        return new StockListDocument();
    }

    public StockListDocument.DocumentHeader createDocumentHeader() {
        return new StockListDocument.DocumentHeader();
    }

    public StockListDocument.DocumentHeader.ContentVersion createContentVersion() {
        return new StockListDocument.DocumentHeader.ContentVersion();
    }

    public StockListDocument.DocumentContent createDocumentContent() {
        return new StockListDocument.DocumentContent();
    }

    public StockListDocument.DocumentContent.CatalogEntries createCatalogEntries() {
        return new StockListDocument.DocumentContent.CatalogEntries();
    }

    public StockListDocument.DocumentContent.CatalogEntries.CatalogEntry createCatalogEntry() {
        return new StockListDocument.DocumentContent.CatalogEntries.CatalogEntry();
    }
}