package logicole.servers.abi.business;

import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class SearchTextValuesManager {

    public void updateSearchTextValues(AbiCatalogBase record) {
        record.searchTextValues = new ArrayList<>();

        if (Objects.nonNull(record.manufacturerCatalogNumber)) {
            String result = StringUtil.stripLeadingZerosAndNonAlphaNumerics(record.manufacturerCatalogNumber);
            updateSearchTextValuesIfDifferent(record.manufacturerCatalogNumber, result, record.searchTextValues);
        }

        if ((Objects.nonNull(record.secondaryProductIdentifiers)) && (record.secondaryProductIdentifiers.size() > 0)) {
            record.secondaryProductIdentifiers.forEach((secondaryProductIdentifier) -> {
                String result = StringUtil.stripLeadingZerosAndNonAlphaNumerics(secondaryProductIdentifier.identifier);
                updateSearchTextValuesIfDifferent(secondaryProductIdentifier.identifier, result, record.searchTextValues);
            });
        }
    }

    private void updateSearchTextValuesIfDifferent(String originalStr, String editedStr, List<String> searchTextValues) {
        if ((!StringUtil.isEmptyOrNull(originalStr)) &&
                (!StringUtil.isEmptyOrNull(editedStr)) &&
                (!originalStr.equals(editedStr))) {
            if (!searchTextValues.contains(editedStr)) {
                searchTextValues.add(editedStr);
            }
        }
    }
}
