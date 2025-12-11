package logicole.common.datamodels.maintenance.procedure;

public class CatalogedPart {
    // Fields from Catalog
    public String id;
    public String description;
    // Fields from Catalog.itemRef and parent Item
    public String itemId;
    public String manufacturer;
    public String manufacturerCatalogNumber; // aka "Part Number" or "Number"
}
