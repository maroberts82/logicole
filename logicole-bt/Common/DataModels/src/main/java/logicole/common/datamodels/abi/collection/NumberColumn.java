package logicole.common.datamodels.abi.collection;

import static logicole.common.datamodels.abi.collection.EColumnDataType.NumberColumnType;

public class NumberColumn extends ColumnType {
    public Long minimumValue;
    public Long maximumValue;

    public NumberColumn(String columnName) {
        super(columnName, NumberColumnType);
        minimumValue = null;
        maximumValue = null;
    }

    public NumberColumn() {
    }
}
