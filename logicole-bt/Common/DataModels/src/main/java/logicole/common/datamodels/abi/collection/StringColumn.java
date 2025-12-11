package logicole.common.datamodels.abi.collection;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static logicole.common.datamodels.abi.collection.EColumnDataType.StringColumnType;

public class StringColumn extends ColumnType {
    public List<String> possibleValues;

    public StringColumn(String columnName) {
        super(columnName, StringColumnType);
        possibleValues = null;
    }

    public StringColumn(String columnName, String[] possibleValues) {
        this(columnName);
        this.possibleValues = new ArrayList<>(Arrays.asList(possibleValues));
    }

    public StringColumn() {
    }
}
