package logicole.common.datamodels.search.request;

public class SortField {

    public String fieldName;
    public String sortOrder;

    public SortField() {}

    public SortField(String fieldName, ESortOrder sortOrder) {
        this.fieldName = fieldName;
        this.sortOrder = sortOrder.toString();
    }
}
