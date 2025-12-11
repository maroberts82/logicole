package logicole.common.datamodels.abi.collection;

import static logicole.common.datamodels.abi.collection.EColumnDataType.ObjectIdColumnType;

public class ObjectIdColumn extends ColumnType {
    public ObjectIdColumn(String columnName) {
        super(columnName, ObjectIdColumnType);
    }
}
