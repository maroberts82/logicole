package logicole.servers.abi.business.item;

import logicole.common.datamodels.general.search.FieldNameValue;
import logicole.common.datamodels.general.search.ISearchTextCallback;
import logicole.common.general.util.string.StringUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ItemAggregationCallback implements ISearchTextCallback {
    @Override
    public List<FieldNameValue> onBuildingTextSearchForWord(String searchWord) {
        List<FieldNameValue> additionalFields = null;
        if (Objects.nonNull(searchWord)) {
            String modifiedSearchText = StringUtil.stripLeadingZerosAndNonAlphaNumerics(searchWord);
            if (!searchWord.equals(modifiedSearchText)) {
                additionalFields = new ArrayList<>();
                for (String fieldName : new String[] {
                        "searchTextValues",
                        "manufacturerCatalogNumber",
                        "secondaryProductIdentifiers.identifier",
                        "secondaryProductIdentifiers.identifierType",
                }) {
                    FieldNameValue fnv = new FieldNameValue();
                    fnv.fieldName = fieldName;
                    fnv.value = modifiedSearchText;
                    additionalFields.add(fnv);
                }
            }
        }
        return additionalFields;
    }
}
