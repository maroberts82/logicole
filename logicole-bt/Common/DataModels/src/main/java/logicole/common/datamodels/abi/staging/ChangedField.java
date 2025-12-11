package logicole.common.datamodels.abi.staging;

public class ChangedField {
    public String fieldName;
    public String previousValue;
    public String newValue;

    public ChangedField() {

    }

    public ChangedField(String fieldName, String previousValue, String newValue) {
        this.fieldName = fieldName;
        this.previousValue = previousValue;
        this.newValue = newValue;
    }
}
