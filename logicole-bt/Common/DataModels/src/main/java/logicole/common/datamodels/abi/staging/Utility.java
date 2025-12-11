package logicole.common.datamodels.abi.staging;

import logicole.common.datamodels.PersistedEntity;


public class Utility extends PersistedEntity {

    public String rowType;
    public String key;
    public String value;
    public String defaultValue;
    public String notes;

    public Utility() {
        super();
    }

    public Utility(String key, String value) {
        this.rowType = "configuration";
        this.key = key;
        this.value = value;
        this.defaultValue = null;
        this.notes = null;
    }

    public Utility(String rowType, String key, String value) {
        this.rowType = rowType;
        this.key = key;
        this.value = value;
        this.defaultValue = null;
        this.notes = null;
    }

    public Utility(String key, String value, String defaultValue, String notes) {
        this.rowType = "configuration";
        this.key = key;
        this.value = value;
        this.defaultValue = defaultValue;
        this.notes = notes;
    }


}
