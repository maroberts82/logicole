package logicole.common.datamodels.abi.collection;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import static logicole.common.datamodels.abi.collection.EColumnDataType.UnspecifiedColumnType;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
        @JsonSubTypes.Type(value = StringColumn.class, name = "StringColumn"),
        @JsonSubTypes.Type(value = NumberColumn.class, name = "NumberColumn"),
        @JsonSubTypes.Type(value = ObjectIdColumn.class, name = "ObjectIdColumn"),
})
public abstract class ColumnType {
    public String columnName;
    public EColumnDataType dataType;

    public ColumnType() {
        this.columnName = null;
        this.dataType = UnspecifiedColumnType;
    }

    protected ColumnType(String columnName, EColumnDataType dataType) {
        this.columnName = columnName;
        this.dataType = dataType;
    }
}
