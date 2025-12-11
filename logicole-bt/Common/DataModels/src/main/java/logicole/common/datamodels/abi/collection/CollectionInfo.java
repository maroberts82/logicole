package logicole.common.datamodels.abi.collection;


import java.util.ArrayList;
import java.util.List;

public class CollectionInfo {
    public String collectionName;
    public List<ColumnType> columns;

    public CollectionInfo() {
        columns = new ArrayList<>();
    }
}


