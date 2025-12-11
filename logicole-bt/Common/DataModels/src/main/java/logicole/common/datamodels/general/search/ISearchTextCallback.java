package logicole.common.datamodels.general.search;

import java.util.List;

public interface ISearchTextCallback {
    List<FieldNameValue> onBuildingTextSearchForWord(String searchWord);
}
